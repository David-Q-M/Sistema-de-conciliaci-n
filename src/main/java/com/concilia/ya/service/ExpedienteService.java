package com.concilia.ya.service;

import com.concilia.ya.dto.ExpedienteDetalleDTO;
import com.concilia.ya.dto.ExpedienteResumenDTO;

import java.util.List;

public interface ExpedienteService {

    List<ExpedienteResumenDTO> listarTodos();

    List<ExpedienteResumenDTO> listarPorSolicitante(Integer idUsuarioSolicitante);

    List<ExpedienteResumenDTO> listarPorConciliador(Integer idUsuarioConciliador);

    ExpedienteDetalleDTO obtenerDetalle(Integer idExpediente);
}
