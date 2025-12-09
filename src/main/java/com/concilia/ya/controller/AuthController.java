package com.concilia.ya.controller;

import com.concilia.ya.dto.LoginRequestDTO;
import com.concilia.ya.dto.LoginResponseDTO;
import com.concilia.ya.entity.Usuario;
import com.concilia.ya.repository.UsuarioRepository;
import com.concilia.ya.security.CustomUserDetails;
import com.concilia.ya.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
            String token = jwtUtil.generarToken(userDetails);

            Usuario u = userDetails.getUsuario();

            String roles = u.getRoles().stream()
                    .map(r -> r.getNombre())
                    .collect(Collectors.joining(","));

            LoginResponseDTO resp = LoginResponseDTO.builder()
                    .token(token)
                    .idUsuario(u.getId())
                    .username(u.getUsername())
                    .email(u.getEmail())
                    .roles(roles)
                    .build();

            return ResponseEntity.ok(resp);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).build();
        }
    }
}
