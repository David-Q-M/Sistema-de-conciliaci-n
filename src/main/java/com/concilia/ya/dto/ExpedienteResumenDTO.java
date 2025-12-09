package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ExpedienteResumenDTO {

    private Integer id;
    private String numeroExpediente;
    private String codigoSeguimiento;
    private String materia;
    private String estado;
    private String modalidad;
    private LocalDateTime fechaCreacion;

    private String solicitanteNombre;
    private String invitadoNombre;

    private String directorNombre;
    private String conciliadorNombre;

    private LocalDateTime ultimaAudienciaFechaHora;
    private String ultimaAudienciaEstado;
}
