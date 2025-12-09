package com.concilia.ya.service.impl;

import com.concilia.ya.entity.*;
import com.concilia.ya.repository.*;
import com.concilia.ya.service.InvitacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InvitacionServiceImpl implements InvitacionService {

    private final AudienciaRepository audienciaRepository;
    private final ParteExpedienteRepository parteExpedienteRepository;
    private final DocumentoRepository documentoRepository;
    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;

    public InvitacionServiceImpl(AudienciaRepository audienciaRepository,
                                 ParteExpedienteRepository parteExpedienteRepository,
                                 DocumentoRepository documentoRepository,
                                 NotificacionRepository notificacionRepository,
                                 UsuarioRepository usuarioRepository) {
        this.audienciaRepository = audienciaRepository;
        this.parteExpedienteRepository = parteExpedienteRepository;
        this.documentoRepository = documentoRepository;
        this.notificacionRepository = notificacionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public int generarInvitacionesParaAudiencia(Integer idAudiencia, Integer idUsuarioResponsable) {

        Audiencia audiencia = audienciaRepository.findById(idAudiencia)
                .orElseThrow(() -> new RuntimeException("Audiencia no encontrada"));

        Expediente expediente = audiencia.getExpediente();

        Usuario responsable = usuarioRepository.findById(idUsuarioResponsable)
                .orElseThrow(() -> new RuntimeException("Usuario responsable no encontrado"));

        // Partes: solicitante e invitado
        List<ParteExpediente> solicitantes =
                parteExpedienteRepository.findByExpediente_IdAndTipoParte(expediente.getId(), "SOLICITANTE");
        List<ParteExpediente> invitados =
                parteExpedienteRepository.findByExpediente_IdAndTipoParte(expediente.getId(), "INVITADO");

        if (solicitantes.isEmpty() || invitados.isEmpty()) {
            throw new RuntimeException("No se encontraron solicitantes o invitados para el expediente");
        }

        int contador = 0;

        // Invitación a cada invitado (Formato C)
        for (ParteExpediente parte : invitados) {
            contador += crearDocumentoYNotificacion(
                    expediente,
                    audiencia,
                    parte.getPersona(),
                    responsable,
                    "INVITACION",
                    "C"
            );
        }

        // Opcional: notificar también al solicitante (misma audiencia)
        for (ParteExpediente parte : solicitantes) {
            contador += crearDocumentoYNotificacion(
                    expediente,
                    audiencia,
                    parte.getPersona(),
                    responsable,
                    "INVITACION",
                    "C"
            );
        }

        return contador;
    }

    private int crearDocumentoYNotificacion(Expediente expediente,
                                            Audiencia audiencia,
                                            Persona destinatario,
                                            Usuario responsable,
                                            String tipoNotificacion,
                                            String codigoFormato) {

        // En este punto aún no generamos PDF real; usamos una ruta simbólica
        String nombreDoc = String.format("INVITACION_%s_EXP_%s", destinatario.getNumeroDocumento(), expediente.getNumeroExpediente());
        String ruta = String.format("/expedientes/%d/%s.pdf", expediente.getId(), nombreDoc);

        Documento doc = Documento.builder()
                .expediente(expediente)
                .tipoLogico("INVITACION")
                .codigoFormato(codigoFormato) // Formato C
                .nombre(nombreDoc)
                .rutaArchivo(ruta)
                .fechaGeneracion(LocalDateTime.now())
                .generadoPor(responsable)
                .firmadoCentro(false)
                .firmadoAbogado(false)
                .firmadoPartes(false)
                .build();

        doc = documentoRepository.save(doc);

        String asunto = "Invitación a audiencia de conciliación";
        String contenido = String.format(
                "Estimado(a) %s,\n\nSe le invita a la audiencia de conciliación del expediente %s, " +
                "programada para el %s a las %s.\n\nAtentamente,\nCentro de Conciliación.",
                destinatario.getNombres() != null ? destinatario.getNombres() : "",
                expediente.getNumeroExpediente(),
                audiencia.getFecha().toString(),
                audiencia.getHora().toString()
        );

        Notificacion notificacion = Notificacion.builder()
                .expediente(expediente)
                .audiencia(audiencia)
                .tipoNotificacion(tipoNotificacion)   // INVITACION
                .canal("SISTEMA")                    // luego podrás usar EMAIL/FISICA
                .destinatario(destinatario)
                .direccionEnvio(destinatario.getEmail())
                .asunto(asunto)
                .contenido(contenido)
                .fechaProgramada(LocalDateTime.now())
                .estado("PENDIENTE")
                .usuarioResponsable(responsable)
                .documento(doc)
                .build();

        notificacionRepository.save(notificacion);

        return 1;
    }
}
