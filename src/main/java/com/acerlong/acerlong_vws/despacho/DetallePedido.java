package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.maestros.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "detalle_pedido")
@Getter
@Setter
@NoArgsConstructor
public class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido")
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    /** Paquetes / rollos solicitados */
    private int cantidad;

    @Column(name = "cantidad_atendida")
    private int cantidadAtendida;

    public int getPendiente() {
        return cantidad - cantidadAtendida;
    }
}
