package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "parte_expediente",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_parte_exp_persona_tipo",
                columnNames = {"id_expediente", "id_persona", "tipo_parte"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParteExpediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parte")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private Expediente expediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @Column(name = "tipo_parte", nullable = false, length = 20)
    private String tipoParte; // SOLICITANTE, INVITADO, OTRO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona_representante")
    private Persona representante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}
