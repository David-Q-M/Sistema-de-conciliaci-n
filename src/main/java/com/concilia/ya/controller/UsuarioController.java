package com.concilia.ya.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.concilia.ya.dto.UsuarioRegistroDTO;
import com.concilia.ya.entity.Usuario;
import com.concilia.ya.service.UsuarioService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarUsuarios();
    }

    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@RequestBody UsuarioRegistroDTO dto) {
        Usuario creado = usuarioService.registrarUsuario(dto);
        // Por seguridad no devolvemos el password
        creado.setPassword(null);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.getId()))
                .body(creado);
    }
}
