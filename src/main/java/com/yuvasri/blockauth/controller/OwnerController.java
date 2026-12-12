package com.yuvasri.blockauth.controller;

import com.yuvasri.blockauth.model.UserAccount;
import com.yuvasri.blockauth.service.PortalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final PortalService portalService;

    public OwnerController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "owner-register";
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
            portalService.registerUser(username, password, "OWNER", mobile, email, dob, gender, profilePic);
            ra.addFlashAttribute("msg", "Owner registered! Please wait for Cloud authorization before login.");
            return "redirect:/owner/login";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/owner/register";
        }
    }

    @GetMapping("/login")
    public String loginForm() {
        return "owner-login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              RedirectAttributes ra) {
        return portalService.loginUser(username, password, "OWNER")
                .map(user -> {
                    if (!"APPROVED".equalsIgnoreCase(user.getAuthorizedStatus())) {
                        ra.addFlashAttribute("error", "Your Data Owner account is pending Cloud authorization.");
                        return "redirect:/owner/login";
                    }
                    session.setAttribute("ownerUser", user.getUsername());
                    return "redirect:/owner/dashboard?tab=profile";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("error", "Invalid owner credentials.");
                    return "redirect:/owner/login";
                });
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "profile") String tab,
                            @RequestParam(defaultValue = "ALL") String network,
                            HttpSession session,
                            Model model,
                            RedirectAttributes ra) {
        String ownerUsername = (String) session.getAttribute("ownerUser");
        if (ownerUsername == null) {
            ra.addFlashAttribute("error", "Please login as Data Owner first.");
            return "redirect:/owner/login";
        }
        UserAccount owner = portalService.findUser(ownerUsername).orElse(null);
        model.addAttribute("owner", owner);
        model.addAttribute("tab", tab);
        model.addAttribute("selectedNetwork", network);
        model.addAttribute("files", portalService.getFilesByOwner(ownerUsername, network));
        model.addAttribute("requests", portalService.getAllRequests());
        return "owner-dashboard";
    }

    @PostMapping("/request-key")
    public String requestKey(HttpSession session, RedirectAttributes ra) {
        String ownerUsername = (String) session.getAttribute("ownerUser");
        if (ownerUsername == null) {
            return "redirect:/owner/login";
        }
        portalService.requestKeysForOwner(ownerUsername);
        ra.addFlashAttribute("msg", "Encryption & Secret Key request sent to Cloud!");
        return "redirect:/owner/dashboard?tab=key";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam String ownerName,
                             @RequestParam(required = false) String ipAddress,
                             @RequestParam(required = false) String fileName,
                             @RequestParam(required = false) String secretKey,
                             @RequestParam(required = false) String hashKey,
                             @RequestParam(required = false) String fileKey,
                             @RequestParam(defaultValue = "Network 1") String networkName,
                             @RequestParam(defaultValue = "Node 1 - Validator") String nodeName,
                             @RequestParam(required = false) String categoryTag,
                             @RequestParam("file") MultipartFile file,
                             HttpSession session,
                             RedirectAttributes ra) {
        String ownerUsername = (String) session.getAttribute("ownerUser");
        if (ownerUsername == null) {
            return "redirect:/owner/login";
        }
        try {
            if (file == null || file.isEmpty()) {
                ra.addFlashAttribute("error", "Please choose a remote sensing file to upload.");
                return "redirect:/owner/dashboard?tab=upload";
            }
            String effectiveOwner = (ownerName == null || ownerName.isBlank()) ? ownerUsername : ownerName.trim();
            portalService.uploadRemoteFile(effectiveOwner, ipAddress, fileName, secretKey, hashKey,
                    fileKey, networkName, nodeName, categoryTag, file);
            ra.addFlashAttribute("msg", "Remote sensing file encrypted & added to " + networkName + "!");
            return "redirect:/owner/dashboard?tab=files";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Upload failed: " + e.getMessage());
            return "redirect:/owner/dashboard?tab=upload";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("ownerUser");
        return "redirect:/portal";
    }
}