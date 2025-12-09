package com.concilia.ya.service;

import com.concilia.ya.dto.UsuarioRegistroDTO;
import com.concilia.ya.entity.Usuario;

import java.util.List;

public interface UsuarioService {

    Usuario registrarUsuario(UsuarioRegistroDTO dto);

    List<Usuario> listarUsuarios();
}
