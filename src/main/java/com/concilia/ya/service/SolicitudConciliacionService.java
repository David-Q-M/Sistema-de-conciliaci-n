package com.concilia.ya.service;

import com.concilia.ya.dto.RevisionSolicitudDTO;
import com.concilia.ya.dto.SolicitudConciliacionCrearDTO;
import com.concilia.ya.dto.SolicitudConciliacionRespuestaDTO;

public interface SolicitudConciliacionService {

    SolicitudConciliacionRespuestaDTO crearSolicitud(SolicitudConciliacionCrearDTO dto);
    
    SolicitudConciliacionRespuestaDTO revisarSolicitud(Integer idSolicitud, RevisionSolicitudDTO dto);
   
}
