package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.recepcion.Lote;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Movimiento de inventario (kardex). Cantidades y pesos con signo. */
@Entity
@Table(name = "movimiento_kardex", indexes = {
        @Index(name = "ix_kardex_producto_fecha", columnList = "id_producto, fecha"),
        @Index(name = "ix_kardex_lote", columnList = "id_lote")})
@Getter
@Setter
@NoArgsConstructor
public class MovimientoKardex {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_lote")
    private Lote lote;

    @ManyToOne
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private TipoMovimiento tipo;

    private int cantidad;

    @Column(name = "peso_kg", precision = 12, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "saldo_peso_kg", precision = 14, scale = 2)
    private BigDecimal saldoPesoKg;

    @Column(name = "documento_ref", length = 30)
    private String documentoRef;

    @Column(length = 120)
    private String detalle;

    @Column(length = 40)
    private String usuario;

    private LocalDateTime fecha;
}
