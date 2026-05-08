package com.victorgym.sistemacontable.service;

import com.victorgym.sistemacontable.model.Cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaService {

    List<Cuenta> listarPorEmpresa(Long empresaId);

    Optional<Cuenta> buscarPorCodigo(Long empresaId, String codigo);

    Cuenta guardar(Cuenta cuenta);

    boolean existeCodigo(Long empresaId, String codigo);
}