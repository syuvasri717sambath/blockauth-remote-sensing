package com.yuvasri.blockauth.service;

import com.yuvasri.blockauth.model.BlockchainBlock;
import com.yuvasri.blockauth.repository.BlockchainBlockRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class CryptoBlockchainService {

    private final BlockchainBlockRepository blockRepository;

    @Value("${app.upload.encrypted-dir:uploads/encrypted-files}")
    private String encryptedDir;

    public CryptoBlockchainService(BlockchainBlockRepository blockRepository) {
        this.blockRepository = blockRepository;
    }

    public String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString().toUpperCase(Locale.ROOT);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute SHA-256 hash", e);
        }
    }

    public String sha256Bytes(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString().toUpperCase(Locale.ROOT);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute file SHA-256 hash", e);
        }
    }

    public String generateShortKey(int digits) {
        int max = (int) Math.pow(10, digits);
        int min = (int) Math.pow(10, digits - 1);
        int num = min + Math.abs(UUID.randomUUID().hashCode() % (max - min));
        return String.valueOf(num);
    }

    private SecretKeySpec buildAesKey(String keySeed) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = Arrays.copyOf(sha.digest(keySeed.getBytes(StandardCharsets.UTF_8)), 16);
        return new SecretKeySpec(keyBytes, "AES");
    }

    public String encryptAndSaveFile(byte[] plainBytes, String originalFileName, String keySeed) {
        try {
            Path dirPath = Paths.get(encryptedDir);
            Files.createDirectories(dirPath);

            SecretKeySpec secretKey = buildAesKey(keySeed);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(plainBytes);

            String safeName = UUID.randomUUID() + "_" + originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_") + ".enc";
            Path targetPath = dirPath.resolve(safeName);
            Files.write(targetPath, encryptedBytes);
            return safeName;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encrypt and save remote sensing file", e);
        }
    }

    public byte[] decryptFile(String storedEncryptedFile, String keySeed) {
        try {
            Path filePath = Paths.get(encryptedDir).resolve(storedEncryptedFile);
            byte[] encryptedBytes = Files.readAllBytes(filePath);

            SecretKeySpec secretKey = buildAesKey(keySeed);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return cipher.doFinal(encryptedBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to decrypt file with provided key", e);
        }
    }

    public BlockchainBlock appendBlock(String networkName, String nodeName, String ownerName, String fileName, String fileHash) {
        Optional<BlockchainBlock> latest = blockRepository.findTopByNetworkNameOrderByBlockIndexDesc(networkName);
        int nextIndex = latest.map(b -> b.getBlockIndex() + 1).orElse(1);
        String prevHash = latest.map(BlockchainBlock::getBlockHash)
                .orElse(sha256Hex("GENESIS-" + networkName));

        LocalDateTime now = LocalDateTime.now();
        String payload = nextIndex + "|" + networkName + "|" + nodeName + "|" + ownerName + "|" + fileName + "|" + fileHash + "|" + prevHash + "|" + now;
        String blockHash = sha256Hex(payload);

        BlockchainBlock block = new BlockchainBlock();
        block.setBlockIndex(nextIndex);
        block.setNetworkName(networkName);
        block.setNodeName(nodeName);
        block.setOwnerName(ownerName);
        block.setFileName(fileName);
        block.setPreviousHash(prevHash);
        block.setBlockHash(blockHash);
        block.setCreatedAt(now);

        return blockRepository.save(block);
    }
}