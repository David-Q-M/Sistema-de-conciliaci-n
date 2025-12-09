package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SolicitudConciliacionCrearDTO {

    private Integer idUsuarioSolicitante;
    private Integer idCentro;

    private String materia;
    private String modalidad;  // PRESENCIAL / VIRTUAL / MIXTA

    private String hechos;
    private String otrasPersonasAlimentarias;
    private String pretension;
    private String documentosAdjuntosDesc;

    private InvitadoDTO invitado;
}
