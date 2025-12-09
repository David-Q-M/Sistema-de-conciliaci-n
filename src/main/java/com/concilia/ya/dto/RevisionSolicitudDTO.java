package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RevisionSolicitudDTO {

    private Integer idDirector;
    private String accion;      // APROBAR, OBSERVAR, RECHAZAR
    private String observacion; // texto libre
    private Integer idConciliador; // obligatorio si accion = APROBAR
}
