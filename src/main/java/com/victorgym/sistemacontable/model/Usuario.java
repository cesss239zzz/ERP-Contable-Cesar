package com.victorgym.sistemacontable.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.victorgym.sistemacontable.model.enums.Rol;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usuario {

    private Long id;
    private String username;
    private String password;
    private String email;
    private Rol rol;
    private boolean activo = true;
    private List<Long> empresaIds = new ArrayList<>();
}