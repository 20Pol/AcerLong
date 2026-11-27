package com.acerlong.acerlong_vws.maestros;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String sku;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String descripcion;

    /** BARRAS, ALAMBRON, PERFILES, PLANCHAS, CLAVOS_ALAMBRES */
    @NotBlank
    @Column(nullable = false, length = 40)
    private String familia;

    /** Peso nominal de un paquete o rollo (kg). */
    @NotNull
    @DecimalMin("0.001")
    @Column(name = "peso_nominal_kg", precision = 10, scale = 3)
    private BigDecimal pesoNominalKg;

    /** PQT = paquete, RLL = rollo, CJA = caja */
    @NotBlank
    @Column(length = 10)
    private String unidad;

    @NotNull
    @DecimalMin("0")
    @Column(name = "stock_minimo_tn", precision = 12, scale = 3)
    private BigDecimal stockMinimoTn;

    /** A, B o C */
    @NotBlank
    @Pattern(regexp = "[ABC]")
    @Column(name = "clase_abc", length = 1)
    private String claseAbc;

    public Producto(String sku, String descripcion, String familia, BigDecimal pesoNominalKg, String unidad,
                    BigDecimal stockMinimoTn, String claseAbc) {
        this.sku = sku;
        this.descripcion = descripcion;
        this.familia = familia;
        this.pesoNominalKg = pesoNominalKg;
        this.unidad = unidad;
        this.stockMinimoTn = stockMinimoTn;
        this.claseAbc = claseAbc;
    }

    public String getEtiqueta() {
        return sku + " · " + descripcion;
    }
}
