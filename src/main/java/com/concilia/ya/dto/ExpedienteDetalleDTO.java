package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ExpedienteDetalleDTO {

    private Integer id;
    private String numeroExpediente;
    private String codigoSeguimiento;
    private String materia;
    private String estado;
    private String modalidad;
    private LocalDateTime fechaCreacion;

    // Centro
    private String centroNombre;
    private String centroDireccion;

    // Actores
    private String directorNombre;
    private String conciliadorNombre;
    private String abogadoNombre;

    // Partes
    private List<ParteDTO> solicitantes;
    private List<ParteDTO> invitados;

    // Solicitud
    private SolicitudSimpleDTO solicitud;

    // Audiencias
    private List<AudienciaDTO> audiencias;

    // Documentos
    private List<DocumentoSimpleDTO> documentos;

    // Notificaciones
    private List<NotificacionSimpleDTO> notificaciones;
}
