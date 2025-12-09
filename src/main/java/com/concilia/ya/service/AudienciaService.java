package com.concilia.ya.service;

import com.concilia.ya.dto.AudienciaResultadoDTO;
import com.concilia.ya.dto.AudienciaCrearDTO;
import com.concilia.ya.dto.AudienciaDTO;

import java.util.List;

public interface AudienciaService {

    AudienciaDTO programarAudiencia(AudienciaCrearDTO dto);

    List<AudienciaDTO> listarPorExpediente(Integer idExpediente);
    
    AudienciaDTO registrarResultado(Integer idAudiencia, AudienciaResultadoDTO dto);
}
