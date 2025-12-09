package com.concilia.ya.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudConciliacionRespuestaDTO {

    private Integer idSolicitud;
    private Integer idExpediente;
    private String numeroExpediente;
    private String codigoSeguimiento;
    private String estadoSolicitud;
    private String estadoExpediente;
}
