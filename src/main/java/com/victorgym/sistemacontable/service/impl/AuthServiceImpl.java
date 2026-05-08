package com.victorgym.sistemacontable.service.impl;

import com.victorgym.sistemacontable.model.Usuario;
import com.victorgym.sistemacontable.model.enums.Rol;
import com.victorgym.sistemacontable.service.ArchivoService;
import com.victorgym.sistemacontable.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ArchivoService archivoService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Usuario registrarAdministrador(String username, String password, String email) {
        List<Usuario> usuarios = archivoService.leerUsuarios();

        if (usuarios.stream().anyMatch(u -> u.getUsername().equals(username))) {
            throw new IllegalArgumentException("El nombre de usuario ya existe: " + username);
        }
        if (usuarios.stream().anyMatch(u -> u.getEmail().equals(email))) {
            throw new IllegalArgumentException("El correo ya está registrado: " + email);
        }

        Usuario admin = new Usuario();
        admin.setId(ArchivoService.nextId(usuarios, Usuario::getId));
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setEmail(email);
        admin.setRol(Rol.ADMIN);
        admin.setActivo(true);

        usuarios.add(admin);
        archivoService.guardarUsuarios(usuarios);
        return admin;
    }

    @Override
    public boolean existeAlgunUsuario() {
        return !archivoService.leerUsuarios().isEmpty();
    }
}