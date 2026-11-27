package com.acerlong.acerlong_vws.recepcion;

import com.acerlong.acerlong_vws.maestros.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Lote / colada recibido e identificado con QR (RF004). */
@Entity
@Table(name = "lote")
@Getter
@Setter
@NoArgsConstructor
public class Lote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_recepcion")
    private Recepcion recepcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "codigo_lote", nullable = false, unique = true, length = 25)
    private String codigoLote;

    /** Cantidad de paquetes / rollos */
    @Column(nullable = false)
    private int cantidad;

    @Column(name = "peso_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal pesoKg;

    @Column(name = "fecha_produccion")
    private LocalDate fechaProduccion;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoLote estado = EstadoLote.RECIBIDO;

    public BigDecimal pesoPorPaquete() {
        return pesoKg.divide(BigDecimal.valueOf(cantidad), 4, RoundingMode.HALF_UP);
    }

    /** Peso proporcional a una cantidad de paquetes del lote. */
    public BigDecimal pesoDe(int paquetes) {
        if (paquetes == cantidad) return pesoKg;
        return pesoPorPaquete().multiply(BigDecimal.valueOf(paquetes)).setScale(2, RoundingMode.HALF_UP);
    }
}
