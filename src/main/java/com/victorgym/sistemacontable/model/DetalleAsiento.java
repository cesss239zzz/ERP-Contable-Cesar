package com.victorgym.sistemacontable.model;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetalleAsiento {

    private Long id;
    private Long cuentaId;
    private String codigoCuenta;
    private String nombreCuenta;
    private BigDecimal debe;
    private BigDecimal haber;
    private String descripcion;
}