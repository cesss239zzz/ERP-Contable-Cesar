package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping
    public String mostrarRegistro(Model model) {
        if (authService.existeAlgunUsuario()) {
            // Solo se permite registrar si no hay ningún usuario aún
            return "redirect:/login";
        }
        return "registro";
    }

    @PostMapping
    public String registrar(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        if (authService.existeAlgunUsuario()) {
            return "redirect:/login";
        }

        try {
            authService.registrarAdministrador(username, password, email);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Administrador creado correctamente. Inicie sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/registro";
        }
    }
}