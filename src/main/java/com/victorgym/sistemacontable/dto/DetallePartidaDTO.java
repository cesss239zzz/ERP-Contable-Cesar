package com.victorgym.sistemacontable.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class DetallePartidaDTO {
    private String codigoCuenta;
    private String descripcion;
    private BigDecimal debe;
    private BigDecimal haber;
}