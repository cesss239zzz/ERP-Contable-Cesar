package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.model.Cuenta;
import com.victorgym.sistemacontable.model.enums.NaturalezaCuenta;
import com.victorgym.sistemacontable.model.enums.TipoCuenta;
import com.victorgym.sistemacontable.service.CuentaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    public String listar(HttpSession session, Model model) {
        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        List<Cuenta> cuentas = cuentaService.listarPorEmpresa(empresaId);
        model.addAttribute("cuentas", cuentas);
        model.addAttribute("empresaNombre",  session.getAttribute(EmpresaController.SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda",  session.getAttribute(EmpresaController.SESSION_EMPRESA_MONEDA));
        model.addAttribute("cuenta", new Cuenta());
        model.addAttribute("tipos",      TipoCuenta.values());
        model.addAttribute("naturalezas", NaturalezaCuenta.values());
        return "catalogo-cuentas";
    }

    @PostMapping("/nueva")
    public String guardar(
            @ModelAttribute Cuenta cuenta,
            HttpSession session,
            RedirectAttributes ra) {

        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        try {
            if (cuenta.getCodigo() == null || cuenta.getCodigo().isBlank()) {
                throw new IllegalArgumentException("El código de cuenta es obligatorio.");
            }
            if (cuentaService.existeCodigo(empresaId, cuenta.getCodigo())) {
                throw new IllegalArgumentException(
                        "Ya existe una cuenta con el código '" + cuenta.getCodigo() + "'.");
            }
            cuenta.setEmpresaId(empresaId);
            cuenta.setActiva(true);
            cuentaService.guardar(cuenta);
            ra.addFlashAttribute("successMsg",
                    "Cuenta " + cuenta.getCodigo() + " - " + cuenta.getNombre() + " creada correctamente.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/cuentas";
    }
}