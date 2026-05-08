package com.victorgym.sistemacontable.service;

import com.victorgym.sistemacontable.model.Empresa;

import java.util.List;

public interface EmpresaService {

    List<Empresa> listarPorUsuario(String username);

    Empresa buscarPorId(Long id);

    Empresa validarAccesoYObtener(Long empresaId, String username);

    Empresa crear(Empresa empresa, String usernameDelAdmin);
}