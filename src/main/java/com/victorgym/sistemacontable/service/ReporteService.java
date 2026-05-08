package com.victorgym.sistemacontable.service;

import com.victorgym.sistemacontable.dto.EstadoResultadosDTO;
import com.victorgym.sistemacontable.dto.FilaBalanzaDTO;
import com.victorgym.sistemacontable.model.AsientoContable;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ReporteService {

    List<AsientoContable> obtenerLibroDiario(Long empresaId, LocalDate inicio, LocalDate fin);

    List<FilaBalanzaDTO> obtenerBalanza(Long empresaId, LocalDate inicio, LocalDate fin);

    EstadoResultadosDTO obtenerEstadoResultados(Long empresaId, LocalDate inicio, LocalDate fin);

    byte[] exportarCatalogoExcel(Long empresaId) throws IOException;

    byte[] exportarLibroDiarioExcel(Long empresaId, LocalDate inicio, LocalDate fin) throws IOException;

    byte[] exportarBalanzaExcel(Long empresaId, LocalDate inicio, LocalDate fin) throws IOException;
}
