package com.victorgym.sistemacontable.dto;

import com.victorgym.sistemacontable.model.enums.TipoCuenta;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class FilaBalanzaDTO {
    private Long   cuentaId;
    private String codigo;
    private String nombre;
    private TipoCuenta tipo;
    private BigDecimal totalDebe    = BigDecimal.ZERO;
    private BigDecimal totalHaber   = BigDecimal.ZERO;
    private BigDecimal saldoDeudor  = BigDecimal.ZERO;
    private BigDecimal saldoAcreedor = BigDecimal.ZERO;
}
