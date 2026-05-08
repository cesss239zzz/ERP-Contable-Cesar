package com.victorgym.sistemacontable.service.impl;

import com.victorgym.sistemacontable.model.Empresa;
import com.victorgym.sistemacontable.model.Usuario;
import com.victorgym.sistemacontable.service.ArchivoService;
import com.victorgym.sistemacontable.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmpresaServiceImpl implements EmpresaService {

    private final ArchivoService archivoService;

    @Override
    public List<Empresa> listarPorUsuario(String username) {
        List<Empresa> empresas = archivoService.leerEmpresas();
        return archivoService.leerUsuarios().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .map(u -> empresas.stream()
                        .filter(e -> e.isActiva() && u.getEmpresaIds().contains(e.getId()))
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }

    @Override
    public Empresa buscarPorId(Long id) {
        return archivoService.leerEmpresas().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Empresa no encontrada con id: " + id));
    }

    @Override
    public Empresa validarAccesoYObtener(Long empresaId, String username) {
        Empresa empresa = buscarPorId(empresaId);
        boolean tieneAcceso = archivoService.leerUsuarios().stream()
                .filter(u -> u.getUsername().equals(username))
                .anyMatch(u -> u.getEmpresaIds().contains(empresaId));
        if (!tieneAcceso) {
            throw new AccessDeniedException("El usuario no tiene acceso a esta empresa.");
        }
        return empresa;
    }

    @Override
    public Empresa crear(Empresa empresa, String usernameDelAdmin) {
        List<Empresa> empresas = archivoService.leerEmpresas();
        List<Usuario> usuarios = archivoService.leerUsuarios();

        Usuario admin = usuarios.stream()
                .filter(u -> u.getUsername().equals(usernameDelAdmin))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usernameDelAdmin));

        empresa.setId(ArchivoService.nextId(empresas, Empresa::getId));
        empresas.add(empresa);
        archivoService.guardarEmpresas(empresas);

        admin.getEmpresaIds().add(empresa.getId());
        archivoService.guardarUsuarios(usuarios);

        return empresa;
    }
}