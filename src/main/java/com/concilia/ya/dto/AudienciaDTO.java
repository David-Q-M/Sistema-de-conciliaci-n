package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AudienciaDTO {

    private Integer id;
    private Integer idExpediente;
    private String numeroExpediente;
    private Integer numeroConvocatoria;
    private String modalidad;
    private String lugar;
    private String linkVirtual;
    private LocalDateTime fechaHora;
    private String estado;
    private String observaciones;
    
    private String resultado;
    private Integer idDocumentoActa;

}
