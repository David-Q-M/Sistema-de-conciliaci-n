package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DecisionDesignacionDTO {

    private Integer idConciliador; // para validar que sea el dueño del caso
    private String accion;         // "ACEPTAR" o "RECHAZAR"
    private String comentario;     // opcional, motivo
}
