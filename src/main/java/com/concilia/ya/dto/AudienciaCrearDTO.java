package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AudienciaCrearDTO {

    private Integer idExpediente;
    private Integer idConciliador; // normalmente el conciliador actual del expediente

    private String fecha;     // "2025-12-10"
    private String hora;      // "09:30"

    private String modalidad; // PRESENCIAL / VIRTUAL / MIXTA
    private String lugar;     // obligatorio si es PRESENCIAL o MIXTA
    private String linkVirtual; // obligatorio si es VIRTUAL o MIXTA

    private Integer numeroConvocatoria; // 1 (primera) o 2 (segunda)
    private String observaciones;
}
