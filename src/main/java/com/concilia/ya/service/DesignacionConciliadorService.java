package com.concilia.ya.service;

import com.concilia.ya.dto.DecisionDesignacionDTO;
import com.concilia.ya.dto.DesignacionConciliadorDTO;

import java.util.List;

public interface DesignacionConciliadorService {

    List<DesignacionConciliadorDTO> listarDesignacionesDeConciliador(Integer idConciliador, String estado);

    DesignacionConciliadorDTO responderDesignacion(Integer idDesignacion, DecisionDesignacionDTO dto);
}
