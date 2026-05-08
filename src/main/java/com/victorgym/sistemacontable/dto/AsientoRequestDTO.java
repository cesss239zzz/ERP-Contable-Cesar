package com.victorgym.sistemacontable.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsientoRequestDTO {

    private LocalDate fecha;
    private String descripcion;
    private List<DetalleRequestDTO> detalles;
}