package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParteDTO {

    private Integer idPersona;
    private String tipoParte;      // SOLICITANTE / INVITADO
    private String nombres;
    private String apellidos;
    private String razonSocial;
    private String tipoDocumento;
    private String numeroDocumento;
    private String email;
    private String telefono;
}
