package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.inventario.Stock;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Tarea de picking: recoger una cantidad de un lote en una ubicacion. */
@Entity
@Table(name = "detalle_picking")
@Getter
@Setter
@NoArgsConstructor
public class DetallePicking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_picking")
    private OrdenPicking orden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_stock")
    private Stock stock;

    private int secuencia;

    private int cantidad;

    @Column(name = "peso_kg", precision = 12, scale = 2)
    private BigDecimal pesoKg;

    private boolean escaneado;

    @Column(name = "fecha_escaneo")
    private LocalDateTime fechaEscaneo;
}
