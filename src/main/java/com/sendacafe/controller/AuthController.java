package com.sendacafe.controller;

import com.sendacafe.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final AccountService accounts;

    public AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/registro")
    public String register() { return "registro"; }

    @PostMapping("/registro")
    public String registerClient(@RequestParam String fullName,
                                 @RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirect) {
        try {
            accounts.registerClient(fullName, username, password, confirmPassword);
            redirect.addFlashAttribute("registered", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("registrationError", ex.getMessage());
            redirect.addFlashAttribute("fullName", fullName);
            redirect.addFlashAttribute("username", username);
            return "redirect:/registro";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() { return "access-denied"; }
}
