package com.concilia.ya.service.impl;

import com.concilia.ya.dto.InvitadoDTO;
import com.concilia.ya.dto.RevisionSolicitudDTO;
import com.concilia.ya.dto.SolicitudConciliacionCrearDTO;
import com.concilia.ya.dto.SolicitudConciliacionRespuestaDTO;
import com.concilia.ya.entity.*;
import com.concilia.ya.repository.*;
import com.concilia.ya.service.SolicitudConciliacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Service
@Transactional
public class SolicitudConciliacionServiceImpl implements SolicitudConciliacionService {

    private final SolicitudConciliacionRepository solicitudRepository;
    private final ExpedienteRepository expedienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final CentroConciliacionRepository centroConciliacionRepository;
    private final ParteExpedienteRepository parteExpedienteRepository;
    private final DesignacionConciliadorRepository designacionConciliadorRepository;

    public SolicitudConciliacionServiceImpl(SolicitudConciliacionRepository solicitudRepository,
                                            ExpedienteRepository expedienteRepository,
                                            UsuarioRepository usuarioRepository,
                                            PersonaRepository personaRepository,
                                            CentroConciliacionRepository centroConciliacionRepository,
                                            ParteExpedienteRepository parteExpedienteRepository,
                                            DesignacionConciliadorRepository designacionConciliadorRepository) {
        this.solicitudRepository = solicitudRepository;
        this.expedienteRepository = expedienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.personaRepository = personaRepository;
        this.centroConciliacionRepository = centroConciliacionRepository;
        this.parteExpedienteRepository = parteExpedienteRepository;
        this.designacionConciliadorRepository = designacionConciliadorRepository;
    }

    @Override
    public SolicitudConciliacionRespuestaDTO crearSolicitud(SolicitudConciliacionCrearDTO dto) {

        Usuario solicitante = usuarioRepository.findById(dto.getIdUsuarioSolicitante())
                .orElseThrow(() -> new RuntimeException("Usuario solicitante no encontrado"));

        if (solicitante.getPersona() == null) {
            throw new RuntimeException("El usuario solicitante no tiene persona asociada");
        }

        CentroConciliacion centro = centroConciliacionRepository.findById(dto.getIdCentro())
                .orElseThrow(() -> new RuntimeException("Centro de conciliación no encontrado"));

        InvitadoDTO invitadoDTO = dto.getInvitado();
        if (invitadoDTO == null) {
            throw new RuntimeException("Los datos del invitado son obligatorios");
        }

        // Buscar o crear persona invitada
        Persona invitado = personaRepository
                .findByTipoDocumentoAndNumeroDocumento(
                        invitadoDTO.getTipoDocumento(),
                        invitadoDTO.getNumeroDocumento())
                .orElseGet(() -> {
                    Persona p = Persona.builder()
                            .tipoPersona(invitadoDTO.getTipoPersona())
                            .nombres(invitadoDTO.getNombres())
                            .apellidos(invitadoDTO.getApellidos())
                            .razonSocial(invitadoDTO.getRazonSocial())
                            .tipoDocumento(invitadoDTO.getTipoDocumento())
                            .numeroDocumento(invitadoDTO.getNumeroDocumento())
                            .telefono(invitadoDTO.getTelefono())
                            .email(invitadoDTO.getEmail())
                            .direccion(invitadoDTO.getDireccion())
                            .distrito(invitadoDTO.getDistrito())
                            .provincia(invitadoDTO.getProvincia())
                            .departamento(invitadoDTO.getDepartamento())
                            .activo(true)
                            .build();
                    return personaRepository.save(p);
                });

        // Generar número de expediente y código de seguimiento
        long consecutivo = expedienteRepository.count() + 1;
        String numeroExpediente = String.format("EXP-%d-%06d", Year.now().getValue(), consecutivo);
        String codigoSeguimiento = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Crear expediente
        Expediente expediente = Expediente.builder()
                .centro(centro)
                .numeroExpediente(numeroExpediente)
                .codigoSeguimiento(codigoSeguimiento)
                .estado("EN_REVISION")
                .materia(dto.getMateria())
                .modalidad(dto.getModalidad())
                .fechaCreacion(LocalDateTime.now())
                .build();

        expediente = expedienteRepository.save(expediente);

        // Crear solicitud de conciliación
        SolicitudConciliacion solicitud = SolicitudConciliacion.builder()
                .expediente(expediente)
                .usuarioSolicitante(solicitante)
                .fechaSolicitud(LocalDate.now())
                .descripcionHechos(dto.getHechos())
                .otrasPersonasAlimentarias(dto.getOtrasPersonasAlimentarias())
                .pretension(dto.getPretension())
                .documentosAdjuntosDesc(dto.getDocumentosAdjuntosDesc())
                .estado("ENVIADA")
                .build();

        solicitud = solicitudRepository.save(solicitud);

        // Registrar partes en parte_expediente
        ParteExpediente parteSolicitante = ParteExpediente.builder()
                .expediente(expediente)
                .persona(solicitante.getPersona())
                .tipoParte("SOLICITANTE")
                .usuario(solicitante)
                .build();
        parteExpedienteRepository.save(parteSolicitante);

        ParteExpediente parteInvitado = ParteExpediente.builder()
                .expediente(expediente)
                .persona(invitado)
                .tipoParte("INVITADO")
                .build();
        parteExpedienteRepository.save(parteInvitado);

        return SolicitudConciliacionRespuestaDTO.builder()
                .idSolicitud(solicitud.getId())
                .idExpediente(expediente.getId())
                .numeroExpediente(expediente.getNumeroExpediente())
                .codigoSeguimiento(expediente.getCodigoSeguimiento())
                .estadoSolicitud(solicitud.getEstado())
                .estadoExpediente(expediente.getEstado())
                .build();
    }

    @Override
    public SolicitudConciliacionRespuestaDTO revisarSolicitud(Integer idSolicitud, RevisionSolicitudDTO dto) {

        SolicitudConciliacion solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        Expediente expediente = solicitud.getExpediente();

        Usuario director = usuarioRepository.findById(dto.getIdDirector())
                .orElseThrow(() -> new RuntimeException("Director no encontrado"));

        String accion = dto.getAccion();
        if (accion == null) {
            throw new RuntimeException("Debe indicar la acción: APROBAR, OBSERVAR o RECHAZAR");
        }

        if ("APROBAR".equalsIgnoreCase(accion)) {

            if (dto.getIdConciliador() == null) {
                throw new RuntimeException("Debe indicar el conciliador al aprobar la solicitud");
            }

            Usuario conciliador = usuarioRepository.findById(dto.getIdConciliador())
                    .orElseThrow(() -> new RuntimeException("Conciliador no encontrado"));

            solicitud.setEstado("APROBADA");
            expediente.setEstado("APROBADA");
            expediente.setDirector(director);
            expediente.setConciliadorActual(conciliador);
            expediente.setObservaciones(dto.getObservacion());

            expedienteRepository.save(expediente);
            solicitudRepository.save(solicitud);

            DesignacionConciliador designacion = DesignacionConciliador.builder()
                    .expediente(expediente)
                    .director(director)
                    .conciliador(conciliador)
                    .fechaDesignacion(LocalDateTime.now())
                    .estado("PENDIENTE")
                    .observaciones(dto.getObservacion())
                    .build();

            designacionConciliadorRepository.save(designacion);

        } else if ("OBSERVAR".equalsIgnoreCase(accion)) {

            solicitud.setEstado("OBSERVADA");
            expediente.setEstado("OBSERVADA");
            expediente.setDirector(director);
            expediente.setObservaciones(dto.getObservacion());

            expedienteRepository.save(expediente);
            solicitudRepository.save(solicitud);

        } else if ("RECHAZAR".equalsIgnoreCase(accion)) {

            solicitud.setEstado("RECHAZADA");
            expediente.setEstado("RECHAZADA");
            expediente.setDirector(director);
            expediente.setObservaciones(dto.getObservacion());

            expedienteRepository.save(expediente);
            solicitudRepository.save(solicitud);

        } else {
            throw new RuntimeException("Acción no válida. Use APROBAR, OBSERVAR o RECHAZAR.");
        }

        return SolicitudConciliacionRespuestaDTO.builder()
                .idSolicitud(solicitud.getId())
                .idExpediente(expediente.getId())
                .numeroExpediente(expediente.getNumeroExpediente())
                .codigoSeguimiento(expediente.getCodigoSeguimiento())
                .estadoSolicitud(solicitud.getEstado())
                .estadoExpediente(expediente.getEstado())
                .build();
    }
}
