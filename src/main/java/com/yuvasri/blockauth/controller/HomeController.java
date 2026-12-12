package com.yuvasri.blockauth.controller;

import com.yuvasri.blockauth.service.PortalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HomeController {

    private final PortalService portalService;

    public HomeController(PortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/portal")
    public String portal(Model model) {
        model.addAttribute("block1Count", portalService.countBlocks("Network 1"));
        model.addAttribute("block2Count", portalService.countBlocks("Network 2"));
        return "portal";
    }

    @GetMapping("/network/{id}")
    public String networkView(@PathVariable int id, Model model) {
        String netName = (id == 2) ? "Network 2" : "Network 1";
        String netLabel = (id == 2)
                ? "Network 2 (Block 2) - Sidechain Network"
                : "Network 1 (Block 1) - Main Blockchain Network";
        model.addAttribute("networkId", id);
        model.addAttribute("networkName", netName);
        model.addAttribute("networkLabel", netLabel);
        model.addAttribute("blocks", portalService.getBlocksForNetwork(netName));
        model.addAttribute("files", portalService.getFilesByNetwork(netName));
        return "network-view";
    }
}