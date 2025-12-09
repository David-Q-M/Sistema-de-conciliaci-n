package com.concilia.ya.service.impl;

import com.concilia.ya.dto.AudienciaCrearDTO;
import com.concilia.ya.dto.AudienciaDTO;
import com.concilia.ya.dto.AudienciaResultadoDTO;
import com.concilia.ya.entity.Audiencia;
import com.concilia.ya.entity.Documento;
import com.concilia.ya.entity.Expediente;
import com.concilia.ya.entity.Usuario;
import com.concilia.ya.repository.AudienciaRepository;
import com.concilia.ya.repository.DocumentoRepository;
import com.concilia.ya.repository.ExpedienteRepository;
import com.concilia.ya.repository.UsuarioRepository;
import com.concilia.ya.service.AudienciaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class AudienciaServiceImpl implements AudienciaService {

    private final AudienciaRepository audienciaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final DocumentoRepository documentoRepository;

    public AudienciaServiceImpl(AudienciaRepository audienciaRepository,
                                ExpedienteRepository expedienteRepository,
                                UsuarioRepository usuarioRepository,
                                DocumentoRepository documentoRepository) {
        this.audienciaRepository = audienciaRepository;
        this.expedienteRepository = expedienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.documentoRepository = documentoRepository;
    }

    @Override
    public AudienciaDTO programarAudiencia(AudienciaCrearDTO dto) {

        Expediente expediente = expedienteRepository.findById(dto.getIdExpediente())
                .orElseThrow(() -> new RuntimeException("Expediente no encontrado"));

        Usuario conciliador = usuarioRepository.findById(dto.getIdConciliador())
                .orElseThrow(() -> new RuntimeException("Conciliador no encontrado"));

        LocalDate fecha = LocalDate.parse(dto.getFecha());
        LocalTime hora = LocalTime.parse(dto.getHora());

        if (dto.getNumeroConvocatoria() == null || dto.getNumeroConvocatoria() < 1) {
            dto.setNumeroConvocatoria(1);
        }

        Audiencia audiencia = Audiencia.builder()
                .expediente(expediente)
                .conciliador(conciliador)
                .numeroConvocatoria(dto.getNumeroConvocatoria())
                .fecha(fecha)
                .hora(hora)
                .modalidad(dto.getModalidad())
                .lugar(dto.getLugar())
                .estado("PROGRAMADA")
                .resultado("SIN_RESULTADO")
                .observaciones(dto.getObservaciones())
                .build();

        audiencia = audienciaRepository.save(audiencia);

        // Cambiamos estado del expediente a EN_AUDIENCIA
        expediente.setEstado("EN_AUDIENCIA");
        expedienteRepository.save(expediente);

        return toDTO(audiencia);
    }

    @Override
    public List<AudienciaDTO> listarPorExpediente(Integer idExpediente) {
        return audienciaRepository.findByExpediente_Id(idExpediente)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private AudienciaDTO toDTO(Audiencia a) {
        return AudienciaDTO.builder()
                .id(a.getId())
                .idExpediente(a.getExpediente().getId())
                .numeroExpediente(a.getExpediente().getNumeroExpediente())
                .numeroConvocatoria(a.getNumeroConvocatoria())
                .modalidad(a.getModalidad())
                .lugar(a.getLugar())
                .linkVirtual(null) // aún no usamos link
                .fechaHora(a.getFechaHora())
                .estado(a.getEstado())
                .observaciones(a.getObservaciones())
                .resultado(a.getResultado())
                .idDocumentoActa(a.getIdDocumentoActa())
                .build();
    }

    @Override
    public AudienciaDTO registrarResultado(Integer idAudiencia, AudienciaResultadoDTO dto) {

        Audiencia audiencia = audienciaRepository.findById(idAudiencia)
                .orElseThrow(() -> new RuntimeException("Audiencia no encontrada"));

        Expediente expediente = audiencia.getExpediente();

        String resultado = dto.getResultado();
        if (resultado == null || resultado.isBlank()) {
            throw new RuntimeException("Debe indicar el resultado de la audiencia");
        }

        audiencia.setResultado(resultado);
        audiencia.setObservaciones(dto.getObservaciones());
        audiencia.setEstado("REALIZADA");

        // ---- Lógica de negocio RF05 / RF06 ----
        switch (resultado) {
            case "ACUERDO_TOTAL":
            case "ACUERDO_PARCIAL":
            case "FALTA_DE_ACUERDO":
            case "DECISION_MOTIVADA":
            case "RECTIFICACION":
                expediente.setEstado("FINALIZADA");
                break;

            case "INASISTENCIA_SIMPLE":
            case "INASISTENCIA_AMBAS":
                if (audiencia.getNumeroConvocatoria() == 1) {
                    // Reprogramar segunda convocatoria si vienen fecha/hora nuevas
                    if (dto.getNuevaFecha() != null && dto.getNuevaHora() != null) {
                        LocalDate nuevaFecha = LocalDate.parse(dto.getNuevaFecha());
                        LocalTime nuevaHora = LocalTime.parse(dto.getNuevaHora());

                        Audiencia segunda = Audiencia.builder()
                                .expediente(expediente)
                                .conciliador(audiencia.getConciliador())
                                .numeroConvocatoria(2)
                                .fecha(nuevaFecha)
                                .hora(nuevaHora)
                                .modalidad(dto.getNuevaModalidad() != null
                                        ? dto.getNuevaModalidad()
                                        : audiencia.getModalidad())
                                .lugar(dto.getNuevoLugar() != null
                                        ? dto.getNuevoLugar()
                                        : audiencia.getLugar())
                                .estado("PROGRAMADA")
                                .resultado("SIN_RESULTADO")
                                .observaciones("Segunda convocatoria programada por inasistencia.")
                                .build();
                        audienciaRepository.save(segunda);
                        expediente.setEstado("EN_AUDIENCIA");
                    }
                } else {
                    // Segunda convocatoria también con inasistencia -> se cierra por inasistencia
                    expediente.setEstado("CERRADA_POR_INASISTENCIA");
                }
                break;

            default:
                throw new RuntimeException("Resultado no válido");
        }

        // ---- Crear acta cuando el caso termina ----
        if ("FINALIZADA".equals(expediente.getEstado())
                || "CERRADA_POR_INASISTENCIA".equals(expediente.getEstado())) {

            // Evitar crear dos veces
            if (audiencia.getIdDocumentoActa() == null) {

                String codigoFormato = obtenerCodigoFormatoActa(resultado, audiencia.getNumeroConvocatoria());

                String nombreDoc = String.format(
                        "ACTA_%s_AUD_%d",
                        expediente.getNumeroExpediente(),
                        audiencia.getId()
                );
                String ruta = String.format("/expedientes/%d/%s.pdf", expediente.getId(), nombreDoc);

                Documento acta = Documento.builder()
                        .expediente(expediente)
                        .tipoLogico("ACTA")
                        .codigoFormato(codigoFormato)
                        .nombre(nombreDoc)
                        .rutaArchivo(ruta)
                        .fechaGeneracion(LocalDateTime.now())
                        .generadoPor(audiencia.getConciliador())
                        .firmadoCentro(false)
                        .firmadoAbogado(false)
                        .firmadoPartes(false)
                        .build();

                acta = documentoRepository.save(acta);

                audiencia.setIdDocumentoActa(acta.getId());
            }
        }

        audienciaRepository.save(audiencia);
        expedienteRepository.save(expediente);

        return toDTO(audiencia);
    }

    private String obtenerCodigoFormatoActa(String resultado, Integer numeroConvocatoria) {
        // TODO: ajusta esto según los formatos MINJUS (G, H, I, J, etc.)
        if ("ACUERDO_TOTAL".equals(resultado)) {
            return "G";
        } else if ("ACUERDO_PARCIAL".equals(resultado)) {
            return "H";
        } else if ("FALTA_DE_ACUERDO".equals(resultado)) {
            return "I";
        } else if ("INASISTENCIA_SIMPLE".equals(resultado)
                || "INASISTENCIA_AMBAS".equals(resultado)) {
            return "J";
        } else {
            return null;
        }
    }
}
