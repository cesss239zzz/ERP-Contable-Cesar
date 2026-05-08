package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.model.Empresa;
import com.victorgym.sistemacontable.service.EmpresaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class EmpresaController {

    public static final String SESSION_EMPRESA_ID     = "EMPRESA_ACTUAL_ID";
    public static final String SESSION_EMPRESA_NOMBRE = "EMPRESA_ACTUAL_NOMBRE";
    public static final String SESSION_EMPRESA_MONEDA = "EMPRESA_ACTUAL_MONEDA";
    public static final String SESSION_EMPRESA_RTN    = "EMPRESA_ACTUAL_RTN";

    private final EmpresaService empresaService;

    // ── Selección de empresa ──────────────────────────────────────────────────

    @GetMapping("/seleccionar-empresa")
    public String mostrarEmpresas(Model model, Authentication auth) {
        List<Empresa> empresas = empresaService.listarPorUsuario(auth.getName());
        model.addAttribute("empresas", empresas);
        model.addAttribute("username", auth.getName());
        return "seleccionar-empresa";
    }

    @PostMapping("/seleccionar-empresa")
    public String seleccionar(
            @RequestParam Long empresaId,
            HttpSession session,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            Empresa empresa = empresaService.validarAccesoYObtener(empresaId, auth.getName());
            session.setAttribute(SESSION_EMPRESA_ID,     empresa.getId());
            session.setAttribute(SESSION_EMPRESA_NOMBRE, empresa.getNombre());
            session.setAttribute(SESSION_EMPRESA_MONEDA, empresa.getMoneda());
            session.setAttribute(SESSION_EMPRESA_RTN,    empresa.getRtn());
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Acceso denegado a esa empresa.");
            return "redirect:/seleccionar-empresa";
        }
    }

    // ── Nueva empresa ─────────────────────────────────────────────────────────

    @GetMapping("/empresas/nueva")
    public String formNueva(Model model) {
        model.addAttribute("empresa", new Empresa());
        return "nueva-empresa";
    }

    @PostMapping("/empresas/nueva")
    public String crearEmpresa(
            @ModelAttribute Empresa empresa,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            empresaService.crear(empresa, auth.getName());
            redirectAttributes.addFlashAttribute("successMsg",
                    "Empresa \"" + empresa.getNombre() + "\" creada correctamente.");
            return "redirect:/seleccionar-empresa";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/empresas/nueva";
        }
    }

    // ── Dashboard (placeholder) ───────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_EMPRESA_ID) == null) {
            return "redirect:/seleccionar-empresa";
        }
        model.addAttribute("empresaNombre", session.getAttribute(SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda", session.getAttribute(SESSION_EMPRESA_MONEDA));
        return "dashboard";
    }
}