package com.victorgym.sistemacontable.service;

import com.victorgym.sistemacontable.dto.AsientoRequestDTO;
import com.victorgym.sistemacontable.dto.PartidaFormDTO;
import com.victorgym.sistemacontable.model.AsientoContable;
import com.victorgym.sistemacontable.model.Empresa;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AsientoContableService {

    AsientoContable registrarAsiento(AsientoRequestDTO request, Empresa empresa);

    AsientoContable registrarPartida(PartidaFormDTO form, Empresa empresa);

    List<AsientoContable> buscarPorRangoDeFechas(Empresa empresa, LocalDate inicio, LocalDate fin);

    AsientoContable buscarPorNumero(Empresa empresa, Integer numero);

    List<AsientoContable> listarPorEmpresa(Long empresaId);

    Optional<AsientoContable> buscarPorId(Long id);

    boolean existeReferencia(Long empresaId, String referencia);
}