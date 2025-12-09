package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "persona",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_persona_doc",
                columnNames = {"tipo_documento", "numero_documento"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Integer id;

    @Column(name = "tipo_persona", nullable = false, length = 10)
    private String tipoPersona; // NATURAL / JURIDICA

    @Column(name = "nombres", length = 120)
    private String nombres;

    @Column(name = "apellidos", length = 120)
    private String apellidos;

    @Column(name = "razon_social", length = 200)
    private String razonSocial;

    @Column(name = "tipo_documento", nullable = false, length = 15)
    private String tipoDocumento; // DNI, CE, PASAPORTE, RUC, OTRO

    @Column(name = "numero_documento", nullable = false, length = 20)
    private String numeroDocumento;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "direccion", length = 255)
    private String direccion;

    @Column(name = "distrito", length = 100)
    private String distrito;

    @Column(name = "provincia", length = 100)
    private String provincia;

    @Column(name = "departamento", length = 100)
    private String departamento;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
