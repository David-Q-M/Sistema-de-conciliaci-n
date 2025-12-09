package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AudienciaResultadoDTO {

    private String resultado;        // ACUERDO_TOTAL, ACUERDO_PARCIAL, FALTA_DE_ACUERDO,
                                     // INASISTENCIA_SIMPLE, INASISTENCIA_AMBAS,
                                     // DECISION_MOTIVADA, RECTIFICACION

    private String observaciones;

    // Solo se usa cuando hay que reprogramar (segunda convocatoria)
    private String nuevaFecha;       // "2025-12-20"
    private String nuevaHora;        // "09:30"
    private String nuevaModalidad;   // opcional
    private String nuevoLugar;       // opcional
}
