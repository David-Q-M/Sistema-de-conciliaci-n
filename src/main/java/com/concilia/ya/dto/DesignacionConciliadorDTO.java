package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DesignacionConciliadorDTO {

    private Integer idDesignacion;
    private Integer idExpediente;
    private String numeroExpediente;
    private String codigoSeguimiento;
    private String materia;

    private Integer idConciliador;
    private Integer idDirector;

    private String estadoDesignacion;   // PENDIENTE, ACEPTADA, RECHAZADA
    private String estadoExpediente;    // APROBADA, EN_AUDIENCIA, etc.

    private LocalDateTime fechaDesignacion;
    private LocalDateTime fechaRespuesta;
    private String observaciones;
}
