package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.dto.PartidaFormDTO;
import com.victorgym.sistemacontable.model.AsientoContable;
import com.victorgym.sistemacontable.model.Empresa;
import com.victorgym.sistemacontable.model.enums.TipoPoliza;
import com.victorgym.sistemacontable.service.AsientoContableService;
import com.victorgym.sistemacontable.service.EmpresaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/partidas")
@RequiredArgsConstructor
public class PartidaController {

    private final AsientoContableService asientoService;
    private final EmpresaService empresaService;

    // ── Listado ───────────────────────────────────────────────────────────────

    @GetMapping
    public String listar(HttpSession session, Model model) {
        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        List<AsientoContable> partidas = asientoService.listarPorEmpresa(empresaId);
        model.addAttribute("partidas",      partidas);
        model.addAttribute("empresaNombre", session.getAttribute(EmpresaController.SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda", session.getAttribute(EmpresaController.SESSION_EMPRESA_MONEDA));
        return "lista-partidas";
    }

    // ── Formulario nueva partida ──────────────────────────────────────────────

    @GetMapping("/nueva")
    public String formNueva(HttpSession session, Model model) {
        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        model.addAttribute("form",          new PartidaFormDTO());
        model.addAttribute("tiposPoliza",   TipoPoliza.values());
        model.addAttribute("hoy",           LocalDate.now());
        model.addAttribute("empresaNombre", session.getAttribute(EmpresaController.SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda", session.getAttribute(EmpresaController.SESSION_EMPRESA_MONEDA));
        return "partidas";
    }

    // ── Guardar partida ───────────────────────────────────────────────────────

    @PostMapping("/nueva")
    public String guardar(
            @ModelAttribute PartidaFormDTO form,
            HttpSession session,
            RedirectAttributes ra) {

        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        try {
            Empresa empresa = empresaService.buscarPorId(empresaId);
            if (empresa == null) throw new IllegalStateException("Empresa no encontrada en sesión.");
            AsientoContable asiento = asientoService.registrarPartida(form, empresa);
            ra.addFlashAttribute("successMsg",
                    "Partida " + asiento.getNumeroPartida() + " guardada correctamente.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/partidas/nueva";
        }
        return "redirect:/partidas";
    }

    // ── Ver detalle de partida ────────────────────────────────────────────────

    @GetMapping("/{id}")
    public String ver(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        Long empresaId = (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        AsientoContable partida = asientoService.buscarPorId(id)
                .filter(a -> empresaId.equals(a.getEmpresaId()))
                .orElse(null);

        if (partida == null) return "redirect:/partidas";

        model.addAttribute("partida",       partida);
        model.addAttribute("empresaNombre", session.getAttribute(EmpresaController.SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda", session.getAttribute(EmpresaController.SESSION_EMPRESA_MONEDA));
        model.addAttribute("empresaRtn",    session.getAttribute(EmpresaController.SESSION_EMPRESA_RTN));
        return "ver-partida";
    }
}
