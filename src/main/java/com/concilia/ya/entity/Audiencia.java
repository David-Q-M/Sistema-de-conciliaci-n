package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "audiencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audiencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_audiencia")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conciliador", nullable = false)
    private Usuario conciliador;

    // En la BD están separados: fecha (DATE) y hora (TIME)
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @Column(name = "modalidad", nullable = false, length = 20)
    private String modalidad; // PRESENCIAL, VIRTUAL, MIXTA

    @Column(name = "lugar", length = 255)
    private String lugar;

    @Column(name = "numero_convocatoria", nullable = false)
    private Integer numeroConvocatoria; // 1 = primera, 2 = segunda

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // PROGRAMADA, REALIZADA, REPROGRAMADA, SUSPENDIDA, CANCELADA

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    // Este campo existe en la tabla por el script inicial; lo mapeamos por si acaso
    @Column(name = "id_documento_acta")
    private Integer idDocumentoActa;
    
    @Column(name = "resultado", nullable = false, length = 30)
    private String resultado;  // SIN_RESULTADO, ACUERDO_TOTAL, ACUERDO_PARCIAL, FALTA_DE_ACUERDO,
    // INASISTENCIA_SIMPLE, INASISTENCIA_AMBAS, DECISION_MOTIVADA, RECTIFICACION
    
    // Campo sólo calculado en Java, NO existe en la BD
    @Transient
    public LocalDateTime getFechaHora() {
        return LocalDateTime.of(fecha, hora);
    }
}
