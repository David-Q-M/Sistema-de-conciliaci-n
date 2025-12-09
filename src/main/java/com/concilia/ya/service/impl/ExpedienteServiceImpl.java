package com.concilia.ya.service.impl;

import com.concilia.ya.dto.*;
import com.concilia.ya.entity.*;
import com.concilia.ya.repository.*;
import com.concilia.ya.service.ExpedienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExpedienteServiceImpl implements ExpedienteService {

    private final ExpedienteRepository expedienteRepository;
    private final ParteExpedienteRepository parteExpedienteRepository;
    private final AudienciaRepository audienciaRepository;
    private final SolicitudConciliacionRepository solicitudRepository;
    private final DocumentoRepository documentoRepository;
    private final NotificacionRepository notificacionRepository;

    public ExpedienteServiceImpl(ExpedienteRepository expedienteRepository,
                                 ParteExpedienteRepository parteExpedienteRepository,
                                 AudienciaRepository audienciaRepository,
                                 SolicitudConciliacionRepository solicitudRepository,
                                 DocumentoRepository documentoRepository,
                                 NotificacionRepository notificacionRepository) {
        this.expedienteRepository = expedienteRepository;
        this.parteExpedienteRepository = parteExpedienteRepository;
        this.audienciaRepository = audienciaRepository;
        this.solicitudRepository = solicitudRepository;
        this.documentoRepository = documentoRepository;
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    public List<ExpedienteResumenDTO> listarTodos() {
        return expedienteRepository.findAll()
                .stream()
                .map(this::toResumen)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExpedienteResumenDTO> listarPorSolicitante(Integer idUsuarioSolicitante) {
        return parteExpedienteRepository
                .findByUsuario_IdAndTipoParte(idUsuarioSolicitante, "SOLICITANTE")
                .stream()
                .map(ParteExpediente::getExpediente)
                .distinct()
                .map(this::toResumen)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExpedienteResumenDTO> listarPorConciliador(Integer idUsuarioConciliador) {
        return expedienteRepository.findAll()
                .stream()
                .filter(e -> e.getConciliadorActual() != null
                        && e.getConciliadorActual().getId().equals(idUsuarioConciliador))
                .map(this::toResumen)
                .collect(Collectors.toList());
    }

    @Override
    public ExpedienteDetalleDTO obtenerDetalle(Integer idExpediente) {
        Expediente exp = expedienteRepository.findById(idExpediente)
                .orElseThrow(() -> new RuntimeException("Expediente no encontrado"));

        // Partes
        List<ParteExpediente> partes = parteExpedienteRepository.findByExpediente_Id(idExpediente);
        List<ParteDTO> solicitantes = partes.stream()
                .filter(p -> "SOLICITANTE".equals(p.getTipoParte()))
                .map(this::toParteDTO)
                .toList();
        List<ParteDTO> invitados = partes.stream()
                .filter(p -> "INVITADO".equals(p.getTipoParte()))
                .map(this::toParteDTO)
                .toList();

        // Solicitud principal
        SolicitudSimpleDTO solicitudDTO = solicitudRepository.findAll().stream()
                .filter(s -> s.getExpediente().getId().equals(idExpediente))
                .max(Comparator.comparingInt(SolicitudConciliacion::getId))
                .map(this::toSolicitudSimpleDTO)
                .orElse(null);

        // Audiencias
        List<AudienciaDTO> audiencias = audienciaRepository.findByExpediente_Id(idExpediente)
                .stream()
                .map(a -> AudienciaDTO.builder()
                        .id(a.getId())
                        .idExpediente(exp.getId())
                        .numeroExpediente(exp.getNumeroExpediente())
                        .numeroConvocatoria(a.getNumeroConvocatoria())
                        .modalidad(a.getModalidad())
                        .lugar(a.getLugar())
                        .linkVirtual(null)
                        .fechaHora(a.getFechaHora())
                        .estado(a.getEstado())
                        .observaciones(a.getObservaciones())
                        .resultado(a.getResultado())
                        .idDocumentoActa(a.getIdDocumentoActa())
                        .build())
                .toList();

        // Documentos
        List<DocumentoSimpleDTO> documentos = documentoRepository.findByExpediente_Id(idExpediente)
                .stream()
                .map(this::toDocumentoSimpleDTO)
                .toList();

        // Notificaciones
        List<NotificacionSimpleDTO> notificaciones = notificacionRepository.findByExpediente_Id(idExpediente)
                .stream()
                .map(this::toNotificacionSimpleDTO)
                .toList();

        return ExpedienteDetalleDTO.builder()
                .id(exp.getId())
                .numeroExpediente(exp.getNumeroExpediente())
                .codigoSeguimiento(exp.getCodigoSeguimiento())
                .materia(exp.getMateria())
                .estado(exp.getEstado())
                .modalidad(exp.getModalidad())
                .fechaCreacion(exp.getFechaCreacion())
                .centroNombre(exp.getCentro().getNombre())
                .centroDireccion(exp.getCentro().getDireccion())
                .directorNombre(exp.getDirector() != null ? exp.getDirector().getPersona().getNombres() : null)
                .conciliadorNombre(exp.getConciliadorActual() != null ? exp.getConciliadorActual().getPersona().getNombres() : null)
                .abogadoNombre(exp.getAbogado() != null ? exp.getAbogado().getPersona().getNombres() : null)
                .solicitantes(solicitantes)
                .invitados(invitados)
                .solicitud(solicitudDTO)
                .audiencias(audiencias)
                .documentos(documentos)
                .notificaciones(notificaciones)
                .build();
    }

    // --------- helpers privados ---------

    private ExpedienteResumenDTO toResumen(Expediente exp) {
        List<ParteExpediente> partes = parteExpedienteRepository.findByExpediente_Id(exp.getId());

        ParteExpediente solicitante = partes.stream()
                .filter(p -> "SOLICITANTE".equals(p.getTipoParte()))
                .findFirst()
                .orElse(null);

        ParteExpediente invitado = partes.stream()
                .filter(p -> "INVITADO".equals(p.getTipoParte()))
                .findFirst()
                .orElse(null);

        var audiencias = audienciaRepository.findByExpediente_Id(exp.getId());
        var ultimaAud = audiencias.stream()
                .max(Comparator.comparing(Audiencia::getFecha).thenComparing(Audiencia::getHora))
                .orElse(null);

        return ExpedienteResumenDTO.builder()
                .id(exp.getId())
                .numeroExpediente(exp.getNumeroExpediente())
                .codigoSeguimiento(exp.getCodigoSeguimiento())
                .materia(exp.getMateria())
                .estado(exp.getEstado())
                .modalidad(exp.getModalidad())
                .fechaCreacion(exp.getFechaCreacion())
                .solicitanteNombre(solicitante != null
                        ? solicitante.getPersona().getNombres()
                        : null)
                .invitadoNombre(invitado != null
                        ? invitado.getPersona().getNombres()
                        : null)
                .directorNombre(exp.getDirector() != null
                        ? exp.getDirector().getPersona().getNombres()
                        : null)
                .conciliadorNombre(exp.getConciliadorActual() != null
                        ? exp.getConciliadorActual().getPersona().getNombres()
                        : null)
                .ultimaAudienciaFechaHora(ultimaAud != null ? ultimaAud.getFechaHora() : null)
                .ultimaAudienciaEstado(ultimaAud != null ? ultimaAud.getEstado() : null)
                .build();
    }

    private ParteDTO toParteDTO(ParteExpediente p) {
        Persona persona = p.getPersona();
        return ParteDTO.builder()
                .idPersona(persona.getId())
                .tipoParte(p.getTipoParte())
                .nombres(persona.getNombres())
                .apellidos(persona.getApellidos())
                .razonSocial(persona.getRazonSocial())
                .tipoDocumento(persona.getTipoDocumento())
                .numeroDocumento(persona.getNumeroDocumento())
                .email(persona.getEmail())
                .telefono(persona.getTelefono())
                .build();
    }

    private SolicitudSimpleDTO toSolicitudSimpleDTO(SolicitudConciliacion s) {
        return SolicitudSimpleDTO.builder()
                .idSolicitud(s.getId())
                .fechaSolicitud(s.getFechaSolicitud())
                .descripcionHechos(s.getDescripcionHechos())
                .pretension(s.getPretension())
                .estado(s.getEstado())
                .build();
    }

    private DocumentoSimpleDTO toDocumentoSimpleDTO(Documento d) {
        return DocumentoSimpleDTO.builder()
                .id(d.getId())
                .tipoLogico(d.getTipoLogico())
                .codigoFormato(d.getCodigoFormato())
                .nombre(d.getNombre())
                .rutaArchivo(d.getRutaArchivo())
                .fechaGeneracion(d.getFechaGeneracion())
                .build();
    }

    private NotificacionSimpleDTO toNotificacionSimpleDTO(Notificacion n) {
        String destNombre = n.getDestinatario() != null
                ? (n.getDestinatario().getNombres() != null
                ? n.getDestinatario().getNombres()
                : n.getDestinatario().getRazonSocial())
                : null;

        return NotificacionSimpleDTO.builder()
                .id(n.getId())
                .tipoNotificacion(n.getTipoNotificacion())
                .canal(n.getCanal())
                .destinatarioNombre(destNombre)
                .direccionEnvio(n.getDireccionEnvio())
                .asunto(n.getAsunto())
                .fechaProgramada(n.getFechaProgramada())
                .fechaEnvio(n.getFechaEnvio())
                .estado(n.getEstado())
                .build();
    }
}
