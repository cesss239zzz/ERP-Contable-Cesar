package com.victorgym.sistemacontable.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Empresa {

    private Long id;
    private String nombre;
    private String rtn;
    private String direccion;
    private String telefono;
    private String moneda = "HNL";
    private boolean activa = true;
}