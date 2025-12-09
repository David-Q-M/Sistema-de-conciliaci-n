package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsuarioRegistroDTO {

    // Datos de persona
    private String tipoPersona;      // NATURAL o JURIDICA
    private String nombres;
    private String apellidos;
    private String razonSocial;
    private String tipoDocumento;    // DNI, CE, RUC, ...
    private String numeroDocumento;
    private String telefono;
    private String email;
    private String direccion;
    private String distrito;
    private String provincia;
    private String departamento;

    // Datos de usuario
    private String username;
    private String password;
    private String rolPrincipal;     // DIRECTOR, CONCILIADOR, ABOGADO, NOTIFICADOR, ADMIN, SOLICITANTE, INVITADO...
}
