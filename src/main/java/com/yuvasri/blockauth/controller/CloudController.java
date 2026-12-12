package com.yuvasri.blockauth.controller;

import com.yuvasri.blockauth.service.PortalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cloud")
public class CloudController {

    private final PortalService portalService;

    @Value("${app.cloud.username:cloud}")
    private String cloudUsername;

    @Value("${app.cloud.password:cloud123}")
    private String cloudPassword;

    public CloudController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "cloud-login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              RedirectAttributes ra) {
        if (cloudUsername.equals(username.trim()) && cloudPassword.equals(password)) {
            session.setAttribute("cloudAdmin", username.trim());
            return "redirect:/cloud/dashboard?tab=console";
        }
        ra.addFlashAttribute("error", "Invalid Cloud Server credentials.");
        return "redirect:/cloud/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "console") String tab,
                            HttpSession session,
                            Model model,
                            RedirectAttributes ra) {
        if (session.getAttribute("cloudAdmin") == null) {
            ra.addFlashAttribute("error", "Please login to Cloud Server first.");
            return "redirect:/cloud/login";
        }
        model.addAttribute("tab", tab);
        model.addAttribute("owners", portalService.getUsersByRole("OWNER"));
        model.addAttribute("users", portalService.getUsersByRole("USER"));
        model.addAttribute("files", portalService.getAllFiles());
        model.addAttribute("requests", portalService.getAllRequests());
        model.addAttribute("net1Count", portalService.countBlocks("Network 1"));
        model.addAttribute("net2Count", portalService.countBlocks("Network 2"));
        return "cloud-dashboard";
    }

    @PostMapping("/authorize/{userId}")
    public String authorizeUser(@PathVariable Long userId,
                                @RequestParam(defaultValue = "owners") String returnTab,
                                RedirectAttributes ra) {
        portalService.authorizeUser(userId);
        ra.addFlashAttribute("msg", "Account authorized successfully!");
        return "redirect:/cloud/dashboard?tab=" + returnTab;
    }

    @PostMapping("/generate-keys/{userId}")
    public String generateKeys(@PathVariable Long userId, RedirectAttributes ra) {
        portalService.generateKeysForOwner(userId);
        ra.addFlashAttribute("msg", "Encryption & Secret keys generated for Data Owner!");
        return "redirect:/cloud/dashboard?tab=keys";
    }

    @PostMapping("/send-key/{requestId}")
    public String sendDecryptionKey(@PathVariable Long requestId, RedirectAttributes ra) {
        portalService.sendDecryptionKey(requestId);
        ra.addFlashAttribute("msg", "File decryption key sent to Data User!");
        return "redirect:/cloud/dashboard?tab=sendkey";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("cloudAdmin");
        return "redirect:/portal";
    }
}