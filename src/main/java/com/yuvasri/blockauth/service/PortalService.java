package com.yuvasri.blockauth.service;

import com.yuvasri.blockauth.model.AccessRequestRecord;
import com.yuvasri.blockauth.model.BlockchainBlock;
import com.yuvasri.blockauth.model.RemoteFileRecord;
import com.yuvasri.blockauth.model.UserAccount;
import com.yuvasri.blockauth.repository.AccessRequestRepository;
import com.yuvasri.blockauth.repository.BlockchainBlockRepository;
import com.yuvasri.blockauth.repository.RemoteFileRepository;
import com.yuvasri.blockauth.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PortalService {

    private final UserAccountRepository userRepo;
    private final RemoteFileRepository fileRepo;
    private final AccessRequestRepository requestRepo;
    private final BlockchainBlockRepository blockRepo;
    private final CryptoBlockchainService cryptoService;

    @Value("${app.upload.profile-dir:uploads/profiles}")
    private String profileDir;

    public PortalService(UserAccountRepository userRepo,
                         RemoteFileRepository fileRepo,
                         AccessRequestRepository requestRepo,
                         BlockchainBlockRepository blockRepo,
                         CryptoBlockchainService cryptoService) {
        this.userRepo = userRepo;
        this.fileRepo = fileRepo;
        this.requestRepo = requestRepo;
        this.blockRepo = blockRepo;
        this.cryptoService = cryptoService;
    }

    public UserAccount registerUser(String username, String password, String role,
                                    String mobile, String email, String dob,
                                    String gender, MultipartFile profilePic) {
        if (userRepo.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists!");
        }

        String savedPic = null;
        if (profilePic != null && !profilePic.isEmpty()) {
            try {
                Path dir = Paths.get(profileDir);
                Files.createDirectories(dir);
                String cleanName = UUID.randomUUID() + "_" +
                        Optional.ofNullable(profilePic.getOriginalFilename())
                                .orElse("avatar.png")
                                .replaceAll("[^a-zA-Z0-9._-]", "_");
                Files.write(dir.resolve(cleanName), profilePic.getBytes());
                savedPic = cleanName;
            } catch (Exception e) {
                throw new IllegalStateException("Could not save profile picture", e);
            }
        }

        UserAccount user = new UserAccount();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setRole(role);
        user.setMobile(mobile);
        user.setEmail(email);
        user.setDob(dob);
        user.setGender(gender);
        user.setProfilePic(savedPic);
        user.setAuthorizedStatus("PENDING");
        user.setKeyStatus("WAITING");

        return userRepo.save(user);
    }

    public Optional<UserAccount> loginUser(String username, String password, String expectedRole) {
        Optional<UserAccount> found = userRepo.findByUsername(username.trim());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        UserAccount u = found.get();
        if (!u.getRole().equalsIgnoreCase(expectedRole) || !u.getPassword().equals(password)) {
            return Optional.empty();
        }
        return Optional.of(u);
    }

    public Optional<UserAccount> findUser(String username) {
        return userRepo.findByUsername(username);
    }

    public List<UserAccount> getUsersByRole(String role) {
        return userRepo.findByRole(role);
    }

    public void authorizeUser(Long userId) {
        userRepo.findById(userId).ifPresent(u -> {
            u.setAuthorizedStatus("APPROVED");
            userRepo.save(u);
        });
    }

    public void requestKeysForOwner(String username) {
        userRepo.findByUsername(username).ifPresent(u -> {
            if (u.getEncryptionKey() == null || u.getEncryptionKey().isBlank()) {
                u.setEncryptionKey(cryptoService.sha256Hex(username + "-" + System.nanoTime()).substring(0, 16));
            }
            if (u.getSecretKey() == null || u.getSecretKey().isBlank()) {
                u.setSecretKey(cryptoService.generateShortKey(5));
            }
            u.setKeyStatus("WAITING");
            userRepo.save(u);
        });
    }

    public void generateKeysForOwner(Long userId) {
        userRepo.findById(userId).ifPresent(u -> {
            u.setEncryptionKey(cryptoService.sha256Hex(u.getUsername() + "-ENC-" + System.nanoTime()).substring(0, 16));
            u.setSecretKey(cryptoService.generateShortKey(5));
            u.setAuthorizedStatus("APPROVED");
            u.setKeyStatus("SENT");
            userRepo.save(u);
        });
    }

    public RemoteFileRecord uploadRemoteFile(String ownerName, String ipAddress, String fileName,
                                             String secretKey, String hashKey, String fileKey,
                                             String networkName, String nodeName, String categoryTag,
                                             MultipartFile file) {
        try {
            String resolvedSecret = (secretKey == null || secretKey.isBlank())
                    ? cryptoService.generateShortKey(5) : secretKey.trim();
            String resolvedFileKey = (fileKey == null || fileKey.isBlank())
                    ? cryptoService.generateShortKey(4) : fileKey.trim();

            byte[] bytes = file.getBytes();
            String computedDigest = cryptoService.sha256Bytes(bytes);
            String resolvedHash = (hashKey == null || hashKey.isBlank())
                    ? computedDigest.substring(0, 16) : hashKey.trim();

            String origName = Optional.ofNullable(file.getOriginalFilename()).orElse("remote_image.png");
            String keySeed = resolvedFileKey + ":" + resolvedSecret + ":" + resolvedHash;
            String storedEnc = cryptoService.encryptAndSaveFile(bytes, origName, keySeed);

            BlockchainBlock block = cryptoService.appendBlock(
                    networkName,
                    nodeName,
                    ownerName,
                    (fileName == null || fileName.isBlank()) ? origName : fileName.trim(),
                    resolvedHash
            );

            RemoteFileRecord record = new RemoteFileRecord();
            record.setOwnerName(ownerName);
            record.setIpAddress((ipAddress == null || ipAddress.isBlank()) ? "127.0.0.1" : ipAddress.trim());
            record.setFileName((fileName == null || fileName.isBlank()) ? origName : fileName.trim());
            record.setOriginalFileName(origName);
            record.setStoredEncryptedFile(storedEnc);
            // Match encryption seed by storing resolvedHash (same hash used during encryptAndSaveFile)
            record.setBlockHashKey(resolvedHash);
            record.setSecretKey(resolvedSecret);
            record.setFileKey(resolvedFileKey);
            record.setNetworkName(networkName);
            record.setNodeName(nodeName);
            record.setCategoryTag((categoryTag == null || categoryTag.isBlank()) ? "Remote Sensing" : categoryTag.trim());
            record.setUploadedAt(LocalDateTime.now());

            return fileRepo.save(record);
        } catch (Exception e) {
            throw new IllegalStateException("File upload and blockchain block creation failed", e);
        }
    }

    public List<RemoteFileRecord> getAllFiles() {
        return fileRepo.findAllByOrderByIdDesc();
    }

    public List<RemoteFileRecord> getFilesByOwner(String ownerName, String networkFilter) {
        if (networkFilter != null && !networkFilter.isBlank() && !"ALL".equalsIgnoreCase(networkFilter)) {
            return fileRepo.findByOwnerNameAndNetworkNameOrderByIdDesc(ownerName, networkFilter);
        }
        return fileRepo.findByOwnerNameOrderByIdDesc(ownerName);
    }

    public List<RemoteFileRecord> getFilesByNetwork(String networkName) {
        return fileRepo.findByNetworkNameOrderByIdDesc(networkName);
    }

    public void createAccessRequest(Long fileId, String requesterUsername) {
        fileRepo.findById(fileId).ifPresent(f -> {
            AccessRequestRecord req = new AccessRequestRecord();
            req.setFileId(f.getId());
            req.setRequesterUsername(requesterUsername);
            req.setOwnerName(f.getOwnerName());
            req.setFileName(f.getFileName());
            req.setFileKey(f.getFileKey());
            req.setStatus("WAITING");
            req.setRequestedAt(LocalDateTime.now());
            requestRepo.save(req);
        });
    }

    public List<AccessRequestRecord> getRequestsForUser(String username) {
        return requestRepo.findByRequesterUsernameOrderByIdDesc(username);
    }

    public List<AccessRequestRecord> getAllRequests() {
        return requestRepo.findAllByOrderByIdDesc();
    }

    public void sendDecryptionKey(Long requestId) {
        requestRepo.findById(requestId).ifPresent(req -> {
            req.setStatus("KEY_SENT");
            requestRepo.save(req);
        });
    }

    public byte[] downloadDecryptedFile(Long fileId, String enteredFileKey) {
        RemoteFileRecord record = fileRepo.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("File not found"));
        if (enteredFileKey == null || !record.getFileKey().equals(enteredFileKey.trim())) {
            throw new IllegalArgumentException("Invalid File Key! Decryption denied.");
        }
        String keySeed = record.getFileKey() + ":" + record.getSecretKey() + ":" + record.getBlockHashKey();
        return cryptoService.decryptFile(record.getStoredEncryptedFile(), keySeed);
    }

    public Optional<RemoteFileRecord> getFileById(Long id) {
        return fileRepo.findById(id);
    }

    public List<BlockchainBlock> getBlocksForNetwork(String networkName) {
        return blockRepo.findByNetworkNameOrderByBlockIndexAsc(networkName);
    }

    public long countBlocks(String networkName) {
        return blockRepo.countByNetworkName(networkName);
    }
}
