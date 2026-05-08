package com.victorgym.sistemacontable.model;

import com.victorgym.sistemacontable.model.enums.NaturalezaCuenta;
import com.victorgym.sistemacontable.model.enums.TipoCuenta;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cuenta {

    private Long id;
    private Long empresaId;
    private String codigo;
    private String nombre;
    private TipoCuenta tipo;
    private NaturalezaCuenta naturaleza;
    private int nivel;
    private boolean esCuentaMayor;
    private boolean activa = true;
}