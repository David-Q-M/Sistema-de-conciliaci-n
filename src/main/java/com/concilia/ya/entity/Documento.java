package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "documento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_documento")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @Column(name = "tipo_logico", nullable = false, length = 30)
    private String tipoLogico; // SOLICITUD, DESIGNACION, INVITACION, CONSTANCIA, ACTA, ...

    @Column(name = "codigo_formato", length = 2)
    private String codigoFormato;    // A, B, C, D, ...

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "ruta_archivo", nullable = false, length = 255)
    private String rutaArchivo;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generado_por_usuario_id")
    private Usuario generadoPor;

    @Column(name = "firmado_centro", nullable = false)
    private Boolean firmadoCentro = false;

    @Column(name = "firmado_abogado", nullable = false)
    private Boolean firmadoAbogado = false;

    @Column(name = "firmado_partes", nullable = false)
    private Boolean firmadoPartes = false;

    @Column(name = "hash_documento", length = 255)
    private String hashDocumento;

    @Column(name = "qr_contenido", length = 255)
    private String qrContenido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_abogado_verificador")
    private Usuario abogadoVerificador;

    @Column(name = "fecha_verificacion")
    private LocalDateTime fechaVerificacion;

    @Column(name = "comentarios_verificacion", columnDefinition = "TEXT")
    private String comentariosVerificacion;
}
