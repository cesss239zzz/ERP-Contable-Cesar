package com.victorgym.sistemacontable.service;

import com.victorgym.sistemacontable.model.Usuario;

public interface AuthService {

    Usuario registrarAdministrador(String username, String password, String email);

    boolean existeAlgunUsuario();
}