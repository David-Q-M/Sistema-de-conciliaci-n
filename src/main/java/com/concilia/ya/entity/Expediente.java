package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "expediente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_expediente")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_centro", nullable = false)
    private CentroConciliacion centro;

    @Column(name = "numero_expediente", nullable = false, length = 30)
    private String numeroExpediente;

    @Column(name = "codigo_seguimiento", nullable = false, length = 50)
    private String codigoSeguimiento;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado; // EN_REVISION, OBSERVADA, etc.

    @Column(name = "materia", length = 150)
    private String materia;

    @Column(name = "modalidad", nullable = false, length = 20)
    private String modalidad; // PRESENCIAL, VIRTUAL, MIXTA

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_director")
    private Usuario director;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conciliador_actual")
    private Usuario conciliadorActual;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_abogado")
    private Usuario abogado;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}
