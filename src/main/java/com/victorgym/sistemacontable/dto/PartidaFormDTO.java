package com.victorgym.sistemacontable.dto;

import com.victorgym.sistemacontable.model.enums.TipoPoliza;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class PartidaFormDTO {
    private String referencia;
    private LocalDate fecha;
    private TipoPoliza tipoPoliza;
    private String descripcion;
    private List<DetallePartidaDTO> detalles = new ArrayList<>();
}