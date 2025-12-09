package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "designacion_conciliador")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DesignacionConciliador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_designacion")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conciliador", nullable = false)
    private Usuario conciliador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_director", nullable = false)
    private Usuario director;

    @Column(name = "fecha_designacion", nullable = false)
    private LocalDateTime fechaDesignacion;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // PENDIENTE, ACEPTADA, RECHAZADA

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "id_documento")
    private Integer idDocumento; // luego lo usaremos para el PDF del Formato B
}
