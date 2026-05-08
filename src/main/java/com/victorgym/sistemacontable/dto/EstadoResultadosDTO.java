package com.victorgym.sistemacontable.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class EstadoResultadosDTO {

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    private List<FilaBalanzaDTO> detalleIngresos = new ArrayList<>();
    private List<FilaBalanzaDTO> detalleCostos   = new ArrayList<>();
    private List<FilaBalanzaDTO> detalleGastos   = new ArrayList<>();

    private BigDecimal totalIngresos   = BigDecimal.ZERO;
    private BigDecimal totalCostos     = BigDecimal.ZERO;
    private BigDecimal utilidadBruta   = BigDecimal.ZERO;
    private BigDecimal totalGastos     = BigDecimal.ZERO;
    private BigDecimal utilidadNeta    = BigDecimal.ZERO;
}
