package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class SolicitudSimpleDTO {

    private Integer idSolicitud;
    private LocalDate fechaSolicitud;
    private String descripcionHechos;
    private String pretension;
    private String estado;
}
