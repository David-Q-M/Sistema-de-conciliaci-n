package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_conciliacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudConciliacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_solicitante", nullable = false)
    private Usuario usuarioSolicitante;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDate fechaSolicitud;

    @Column(name = "descripcion_hechos", nullable = false, columnDefinition = "TEXT")
    private String descripcionHechos;

    @Column(name = "otras_personas_alimentarias", columnDefinition = "TEXT")
    private String otrasPersonasAlimentarias;

    @Column(name = "pretension", nullable = false, columnDefinition = "TEXT")
    private String pretension;

    @Column(name = "documentos_adjuntos_desc", columnDefinition = "TEXT")
    private String documentosAdjuntosDesc;

    @Column(name = "ruta_pdf_generado", length = 255)
    private String rutaPdfGenerado;

    @Column(name = "ruta_pdf_firmado", length = 255)
    private String rutaPdfFirmado;

    @Column(name = "fecha_generacion_pdf")
    private LocalDateTime fechaGeneracionPdf;

    @Column(name = "fecha_subida_pdf_firmado")
    private LocalDateTime fechaSubidaPdfFirmado;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // BORRADOR, ENVIADA, etc.
}
