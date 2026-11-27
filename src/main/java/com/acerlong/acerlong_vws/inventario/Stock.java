package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.recepcion.Lote;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Saldo de un lote en una ubicacion. */
@Entity
@Table(name = "stock", uniqueConstraints = @UniqueConstraint(columnNames = {"id_lote", "id_ubicacion"}))
@Getter
@Setter
@NoArgsConstructor
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_lote")
    private Lote lote;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "peso_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal pesoKg = BigDecimal.ZERO;

    @Column(name = "cantidad_reservada", nullable = false)
    private int cantidadReservada;

    /** Bloqueo optimista: evita que dos operadores reserven el mismo stock a la vez. */
    @Version
    private Long version;

    public Stock(Lote lote, Ubicacion ubicacion) {
        this.lote = lote;
        this.ubicacion = ubicacion;
    }

    public int getDisponible() {
        return cantidad - cantidadReservada;
    }
}
