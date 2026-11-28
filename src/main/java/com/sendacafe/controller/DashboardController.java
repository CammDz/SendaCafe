package com.sendacafe.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst().orElseThrow().getAuthority();
        return switch (role) {
            case "ROLE_ADMINISTRADOR" -> "redirect:/admin/dashboard";
            case "ROLE_CLIENTE" -> "redirect:/cliente/menu";
            case "ROLE_CAJERO" -> "redirect:/cajero/dashboard";
            case "ROLE_BARISTA" -> "redirect:/barista/dashboard";
            case "ROLE_MESERO" -> "redirect:/mesero/dashboard";
            default -> "redirect:/login?error";
        };
    }
}
