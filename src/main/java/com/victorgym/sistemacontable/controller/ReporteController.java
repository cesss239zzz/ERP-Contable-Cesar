package com.victorgym.sistemacontable.controller;

import com.victorgym.sistemacontable.dto.EstadoResultadosDTO;
import com.victorgym.sistemacontable.dto.FilaBalanzaDTO;
import com.victorgym.sistemacontable.model.AsientoContable;
import com.victorgym.sistemacontable.service.ReporteService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    // ── Menú de reportes ──────────────────────────────────────────────────────

    @GetMapping
    public String index(HttpSession session, Model model) {
        if (session.getAttribute(EmpresaController.SESSION_EMPRESA_ID) == null)
            return "redirect:/seleccionar-empresa";
        poblarSesion(session, model);
        return "reportes/index";
    }

    // ── Libro Diario ──────────────────────────────────────────────────────────

    @GetMapping("/libro-diario")
    public String libroDiario(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            HttpSession session, Model model) {

        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        LocalDate[] rango = resolverRango(inicio, fin);
        List<AsientoContable> partidas = reporteService.obtenerLibroDiario(empresaId, rango[0], rango[1]);

        model.addAttribute("partidas", partidas);
        model.addAttribute("inicio",   rango[0]);
        model.addAttribute("fin",      rango[1]);
        poblarSesion(session, model);
        return "reportes/libro-diario";
    }

    // ── Balanza de Comprobación ───────────────────────────────────────────────

    @GetMapping("/balanza")
    public String balanza(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            HttpSession session, Model model) {

        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        LocalDate[] rango = resolverRango(inicio, fin);
        List<FilaBalanzaDTO> filas = reporteService.obtenerBalanza(empresaId, rango[0], rango[1]);

        model.addAttribute("filas",  filas);
        model.addAttribute("inicio", rango[0]);
        model.addAttribute("fin",    rango[1]);
        poblarSesion(session, model);
        return "reportes/balanza-comprobacion";
    }

    // ── Estado de Resultados ──────────────────────────────────────────────────

    @GetMapping("/estado-resultados")
    public String estadoResultados(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            HttpSession session, Model model) {

        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return "redirect:/seleccionar-empresa";

        LocalDate[] rango = resolverRango(inicio, fin);
        EstadoResultadosDTO er = reporteService.obtenerEstadoResultados(empresaId, rango[0], rango[1]);

        model.addAttribute("er",     er);
        model.addAttribute("inicio", rango[0]);
        model.addAttribute("fin",    rango[1]);
        poblarSesion(session, model);
        return "reportes/estado-resultados";
    }

    // ── Exportar Catálogo Excel ───────────────────────────────────────────────

    @GetMapping("/exportar/catalogo")
    public ResponseEntity<byte[]> exportarCatalogo(HttpSession session) throws IOException {
        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return ResponseEntity.status(401).build();
        byte[] data = reporteService.exportarCatalogoExcel(empresaId);
        return descarga(data, "catalogo-cuentas.xlsx");
    }

    // ── Exportar Libro Diario Excel ───────────────────────────────────────────

    @GetMapping("/exportar/libro-diario")
    public ResponseEntity<byte[]> exportarLibroDiario(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            HttpSession session) throws IOException {

        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return ResponseEntity.status(401).build();
        LocalDate[] rango = resolverRango(inicio, fin);
        byte[] data = reporteService.exportarLibroDiarioExcel(empresaId, rango[0], rango[1]);
        return descarga(data, "libro-diario.xlsx");
    }

    // ── Exportar Balanza Excel ────────────────────────────────────────────────

    @GetMapping("/exportar/balanza")
    public ResponseEntity<byte[]> exportarBalanza(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            HttpSession session) throws IOException {

        Long empresaId = requireEmpresa(session);
        if (empresaId == null) return ResponseEntity.status(401).build();
        LocalDate[] rango = resolverRango(inicio, fin);
        byte[] data = reporteService.exportarBalanzaExcel(empresaId, rango[0], rango[1]);
        return descarga(data, "balanza-comprobacion.xlsx");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void poblarSesion(HttpSession session, Model model) {
        model.addAttribute("empresaNombre", session.getAttribute(EmpresaController.SESSION_EMPRESA_NOMBRE));
        model.addAttribute("empresaMoneda", session.getAttribute(EmpresaController.SESSION_EMPRESA_MONEDA));
        model.addAttribute("empresaRtn",    session.getAttribute(EmpresaController.SESSION_EMPRESA_RTN));
    }

    private Long requireEmpresa(HttpSession session) {
        return (Long) session.getAttribute(EmpresaController.SESSION_EMPRESA_ID);
    }

    private LocalDate[] resolverRango(String inicio, String fin) {
        LocalDate hoy       = LocalDate.now();
        LocalDate primerDia = hoy.withDayOfMonth(1);
        LocalDate ini = parseFecha(inicio, primerDia);
        LocalDate fnl = parseFecha(fin, hoy);
        if (ini.isAfter(fnl)) ini = primerDia;
        return new LocalDate[]{ini, fnl};
    }

    private LocalDate parseFecha(String s, LocalDate defecto) {
        if (s == null || s.isBlank()) return defecto;
        try { return LocalDate.parse(s); } catch (DateTimeParseException e) { return defecto; }
    }

    private ResponseEntity<byte[]> descarga(byte[] data, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(XLSX)
                .body(data);
    }
}
