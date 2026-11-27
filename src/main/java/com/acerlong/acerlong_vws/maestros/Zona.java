package com.acerlong.acerlong_vws.maestros;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "zona")
@Getter
@Setter
@NoArgsConstructor
public class Zona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 10)
    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String nombre;

    /** PISO, RACK_CANTILEVER, PATIO */
    @NotBlank
    @Column(length = 20)
    private String tipo;

    /** Familia de producto que admite; vacio = cualquiera */
    @Column(name = "familia_permitida", length = 40)
    private String familiaPermitida;

    public Zona(String codigo, String nombre, String tipo, String familiaPermitida) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.familiaPermitida = familiaPermitida;
    }

    public boolean admite(Producto p) {
        return familiaPermitida == null || familiaPermitida.isBlank() || familiaPermitida.equals(p.getFamilia());
    }
}
