package com.concilia.ya.service.impl;

import com.concilia.ya.dto.DecisionDesignacionDTO;
import com.concilia.ya.dto.DesignacionConciliadorDTO;
import com.concilia.ya.entity.DesignacionConciliador;
import com.concilia.ya.entity.Expediente;
import com.concilia.ya.entity.Usuario;
import com.concilia.ya.repository.DesignacionConciliadorRepository;
import com.concilia.ya.repository.ExpedienteRepository;
import com.concilia.ya.repository.UsuarioRepository;
import com.concilia.ya.service.DesignacionConciliadorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DesignacionConciliadorServiceImpl implements DesignacionConciliadorService {

    private final DesignacionConciliadorRepository designacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ExpedienteRepository expedienteRepository;

    public DesignacionConciliadorServiceImpl(DesignacionConciliadorRepository designacionRepository,
                                             UsuarioRepository usuarioRepository,
                                             ExpedienteRepository expedienteRepository) {
        this.designacionRepository = designacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.expedienteRepository = expedienteRepository;
    }

    @Override
    public List<DesignacionConciliadorDTO> listarDesignacionesDeConciliador(Integer idConciliador, String estado) {

        List<DesignacionConciliador> lista;

        if (estado == null || estado.isBlank()) {
            lista = designacionRepository.findByConciliador_Id(idConciliador);
        } else {
            lista = designacionRepository.findByConciliador_IdAndEstado(idConciliador, estado);
        }

        return lista.stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public DesignacionConciliadorDTO responderDesignacion(Integer idDesignacion, DecisionDesignacionDTO dto) {

        DesignacionConciliador designacion = designacionRepository.findById(idDesignacion)
                .orElseThrow(() -> new RuntimeException("Designación no encontrada"));

        Usuario conciliador = designacion.getConciliador();

        if (!conciliador.getId().equals(dto.getIdConciliador())) {
            throw new RuntimeException("Esta designación no pertenece al conciliador indicado");
        }

        if (!"PENDIENTE".equalsIgnoreCase(designacion.getEstado())) {
            throw new RuntimeException("La designación ya fue respondida anteriormente");
        }

        Expediente expediente = designacion.getExpediente();

        String accion = dto.getAccion();
        if ("ACEPTAR".equalsIgnoreCase(accion)) {
            designacion.setEstado("ACEPTADA");
            designacion.setFechaRespuesta(LocalDateTime.now());
            designacion.setObservaciones(dto.getComentario());

            // El expediente ya tiene id_conciliador_actual asignado
            // Podrías cambiar de estado a EN_AUDIENCIA cuando programes la 1ra audiencia
            expedienteRepository.save(expediente);
            designacionRepository.save(designacion);

        } else if ("RECHAZAR".equalsIgnoreCase(accion)) {
            designacion.setEstado("RECHAZADA");
            designacion.setFechaRespuesta(LocalDateTime.now());
            designacion.setObservaciones(dto.getComentario());

            // Dejas el expediente sin conciliador asignado para que el director designe otro
            expediente.setConciliadorActual(null);
            expedienteRepository.save(expediente);
            designacionRepository.save(designacion);

        } else {
            throw new RuntimeException("Acción no válida. Use ACEPTAR o RECHAZAR");
        }

        return toDTO(designacion);
    }

    private DesignacionConciliadorDTO toDTO(DesignacionConciliador d) {
        Expediente exp = d.getExpediente();
        return DesignacionConciliadorDTO.builder()
                .idDesignacion(d.getId())
                .idExpediente(exp.getId())
                .numeroExpediente(exp.getNumeroExpediente())
                .codigoSeguimiento(exp.getCodigoSeguimiento())
                .materia(exp.getMateria())
                .idConciliador(d.getConciliador() != null ? d.getConciliador().getId() : null)
                .idDirector(d.getDirector() != null ? d.getDirector().getId() : null)
                .estadoDesignacion(d.getEstado())
                .estadoExpediente(exp.getEstado())
                .fechaDesignacion(d.getFechaDesignacion())
                .fechaRespuesta(d.getFechaRespuesta())
                .observaciones(d.getObservaciones())
                .build();
    }
}
