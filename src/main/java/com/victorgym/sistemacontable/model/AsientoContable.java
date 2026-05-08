package com.victorgym.sistemacontable.model;

import com.victorgym.sistemacontable.model.enums.EstadoAsiento;
import com.victorgym.sistemacontable.model.enums.TipoPoliza;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class AsientoContable {

    private Long id;
    private Long empresaId;
    private Integer numero;
    private String numeroPartida;
    private String referencia;
    private TipoPoliza tipoPoliza;
    private LocalDate fecha;
    private String descripcion;
    private EstadoAsiento estado;
    private LocalDateTime creadoEn;
    private List<DetalleAsiento> detalles = new ArrayList<>();
}