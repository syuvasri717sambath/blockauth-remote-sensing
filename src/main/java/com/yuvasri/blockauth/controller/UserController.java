package com.yuvasri.blockauth.controller;

import com.yuvasri.blockauth.model.RemoteFileRecord;
import com.yuvasri.blockauth.model.UserAccount;
import com.yuvasri.blockauth.service.PortalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/user")
public class UserController {

    private final PortalService portalService;

    public UserController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "user-register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam(required = false) String mobile,
                                 @RequestParam(required = false) String email,
                                 @RequestParam(required = false) String dob,
                                 @RequestParam(required = false) String gender,
                                 @RequestParam(required = false) MultipartFile profilePic,
                                 RedirectAttributes ra) {
        try {
            portalService.registerUser(username, password, "USER", mobile, email, dob, gender, profilePic);
            ra.addFlashAttribute("msg", "Data User registered! Please wait for Cloud authorization before login.");
            return "redirect:/user/login";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/user/register";
        }
    }

    @GetMapping("/login")
    public String loginForm() {
        return "user-login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              RedirectAttributes ra) {
        return portalService.loginUser(username, password, "USER")
                .map(user -> {
                    if (!"APPROVED".equalsIgnoreCase(user.getAuthorizedStatus())) {
                        ra.addFlashAttribute("error", "Your Data User account is pending Cloud authorization.");
                        return "redirect:/user/login";
                    }
                    session.setAttribute("dataUser", user.getUsername());
                    return "redirect:/user/dashboard?tab=profile";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("error", "Invalid user credentials.");
                    return "redirect:/user/login";
                });
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "profile") String tab,
                            @RequestParam(required = false) Long downloadFileId,
                            HttpSession session,
                            Model model,
                            RedirectAttributes ra) {
        String username = (String) session.getAttribute("dataUser");
        if (username == null) {
            ra.addFlashAttribute("error", "Please login as Data User first.");
            return "redirect:/user/login";
        }
        UserAccount user = portalService.findUser(username).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("tab", tab);
        model.addAttribute("files", portalService.getAllFiles());
        model.addAttribute("requests", portalService.getRequestsForUser(username));
        model.addAttribute("downloadFileId", downloadFileId);
        return "user-dashboard";
    }

    @PostMapping("/request/{fileId}")
    public String requestFile(@PathVariable Long fileId,
                              HttpSession session,
                              RedirectAttributes ra) {
        String username = (String) session.getAttribute("dataUser");
        if (username == null) {
            return "redirect:/user/login";
        }
        portalService.createAccessRequest(fileId, username);
        ra.addFlashAttribute("msg", "Access request sent for file #" + fileId + "!");
        return "redirect:/user/dashboard?tab=files";
    }

    @PostMapping("/download")
    public Object downloadFile(@RequestParam Long fileId,
                               @RequestParam String fileKey,
                               HttpSession session,
                               RedirectAttributes ra) {
        String username = (String) session.getAttribute("dataUser");
        if (username == null) {
            return "redirect:/user/login";
        }
        try {
            Optional<RemoteFileRecord> opt = portalService.getFileById(fileId);
            if (opt.isEmpty()) {
                ra.addFlashAttribute("error", "Requested file not found.");
                return "redirect:/user/dashboard?tab=downloads";
            }
            RemoteFileRecord rec = opt.get();
            byte[] decryptedBytes = portalService.downloadDecryptedFile(fileId, fileKey);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + rec.getOriginalFileName() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(decryptedBytes);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/user/dashboard?tab=downloads&downloadFileId=" + fileId;
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("dataUser");
        return "redirect:/portal";
    }
}