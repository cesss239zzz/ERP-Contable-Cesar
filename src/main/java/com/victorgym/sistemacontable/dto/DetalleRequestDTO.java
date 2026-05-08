package com.victorgym.sistemacontable.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleRequestDTO {

    private Long cuentaId;
    private BigDecimal debe;
    private BigDecimal haber;
    private String descripcion;
}