package com.concilia.ya.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "centro_conciliacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CentroConciliacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_centro")
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "tipo_resolucion", length = 50)
    private String tipoResolucion;

    @Column(name = "numero_resolucion", length = 50)
    private String numeroResolucion;

    @Column(name = "anio_resolucion", length = 4)
    private String anioResolucion;

    @Column(name = "ruc", length = 15)
    private String ruc;

    @Column(name = "direccion", length = 255)
    private String direccion;

    @Column(name = "telefono", length = 50)
    private String telefono;

    @Column(name = "ciudad", length = 100)
    private String ciudad;

    @Column(name = "provincia", length = 100)
    private String provincia;

    @Column(name = "departamento", length = 100)
    private String departamento;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}
