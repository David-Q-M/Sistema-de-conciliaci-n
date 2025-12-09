package com.concilia.ya.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class InvitadoDTO {

    private String tipoPersona;     // NATURAL / JURIDICA
    private String nombres;
    private String apellidos;
    private String razonSocial;

    private String tipoDocumento;   // DNI, CE, RUC, ...
    private String numeroDocumento;

    private String telefono;
    private String email;
    private String direccion;
    private String distrito;
    private String provincia;
    private String departamento;
}
