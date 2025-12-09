package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificacionSimpleDTO {

    private Integer id;
    private String tipoNotificacion;
    private String canal;
    private String destinatarioNombre;
    private String direccionEnvio;
    private String asunto;
    private LocalDateTime fechaProgramada;
    private LocalDateTime fechaEnvio;
    private String estado;
}
