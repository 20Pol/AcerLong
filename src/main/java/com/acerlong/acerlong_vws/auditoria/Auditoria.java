package com.acerlong.acerlong_vws.auditoria;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 40)
    private String usuario;

    @Column(length = 20)
    private String accion;

    @Column(length = 40)
    private String entidad;

    @Column(length = 1000)
    private String detalle;

    private LocalDateTime fecha;
}
