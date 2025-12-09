package com.concilia.ya.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.concilia.ya.dto.UsuarioRegistroDTO;
import com.concilia.ya.entity.Persona;
import com.concilia.ya.entity.Rol;
import com.concilia.ya.entity.Usuario;
import com.concilia.ya.repository.PersonaRepository;
import com.concilia.ya.repository.RolRepository;
import com.concilia.ya.repository.UsuarioRepository;
import com.concilia.ya.service.UsuarioService;

import java.time.LocalDateTime;   // <-- IMPORTANTE: agregado
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              PersonaRepository personaRepository,
                              RolRepository rolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.personaRepository = personaRepository;
        this.rolRepository = rolRepository;
    }

    @Override
    public Usuario registrarUsuario(UsuarioRegistroDTO dto) {

        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("El username ya está en uso");
        }
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email ya está en uso");
        }

        // Buscar o crear persona
        Persona persona = personaRepository
                .findByTipoDocumentoAndNumeroDocumento(dto.getTipoDocumento(), dto.getNumeroDocumento())
                .orElseGet(() -> {
                    Persona p = Persona.builder()
                            .tipoPersona(dto.getTipoPersona())
                            .nombres(dto.getNombres())
                            .apellidos(dto.getApellidos())
                            .razonSocial(dto.getRazonSocial())
                            .tipoDocumento(dto.getTipoDocumento())
                            .numeroDocumento(dto.getNumeroDocumento())
                            .telefono(dto.getTelefono())
                            .email(dto.getEmail())
                            .direccion(dto.getDireccion())
                            .distrito(dto.getDistrito())
                            .provincia(dto.getProvincia())
                            .departamento(dto.getDepartamento())
                            .activo(true)
                            .build();
                    return personaRepository.save(p);
                });

        // Rol principal
        Rol rol = rolRepository.findByNombre(dto.getRolPrincipal())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + dto.getRolPrincipal()));

        Set<Rol> roles = new HashSet<>();
        roles.add(rol);

        // TODO: en producción encriptar password con BCryptPasswordEncoder
        Usuario usuario = Usuario.builder()
                .persona(persona)
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .estado("ACTIVO")
                .debeCambiarPassword(false)
                .fechaCreacion(LocalDateTime.now())  // <-- AQUÍ SE PONE LA FECHA
                .roles(roles)
                .build();

        return usuarioRepository.save(usuario);
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
}
