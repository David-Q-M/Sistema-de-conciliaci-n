package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_audiencia")
    private Audiencia audiencia;

    @Column(name = "tipo_notificacion", nullable = false, length = 20)
    private String tipoNotificacion; // INVITACION, CITACION, OBSERVACION, RESULTADO...

    @Column(name = "canal", nullable = false, length = 20)
    private String canal; // EMAIL, FISICA, SISTEMA

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinatario_persona_id", nullable = false)
    private Persona destinatario;

    @Column(name = "direccion_envio", length = 255)
    private String direccionEnvio; // email o dirección física

    @Column(name = "asunto", length = 255)
    private String asunto;

    @Column(name = "contenido", columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "fecha_programada")
    private LocalDateTime fechaProgramada;

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // PENDIENTE, ENVIADA, ENTREGADA, NO_ENTREGADA, ERROR

    @Column(name = "resultado_detalle", columnDefinition = "TEXT")
    private String resultadoDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_responsable")
    private Usuario usuarioResponsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_documento")
    private Documento documento;
}
