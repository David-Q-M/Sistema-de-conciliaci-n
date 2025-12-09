package com.concilia.ya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DocumentoSimpleDTO {

    private Integer id;
    private String tipoLogico;
    private String codigoFormato;
    private String nombre;
    private String rutaArchivo;
    private LocalDateTime fechaGeneracion;
}
