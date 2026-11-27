package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.maestros.Cliente;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.acerlong.acerlong_vws.common.Paso;

@Entity
@Table(name = "pedido")
@Getter
@Setter
@NoArgsConstructor
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nro_pedido", nullable = false, unique = true, length = 20)
    private String nroPedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @Column(name = "fecha_entrega")
    private LocalDate fechaEntrega;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    public BigDecimal getPesoEstimadoKg() {
        return detalles.stream()
                .map(d -> d.getProducto().getPesoNominalKg().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEditable() {
        return estado == EstadoPedido.PENDIENTE;
    }

    // ---------- Barra de progreso del flujo de despacho ----------
    public List<Paso> getPasos() {
        return List.of(
                new Paso("Registrado", true),
                new Paso("Productos", !detalles.isEmpty()),
                new Paso("Picking generado", estado != EstadoPedido.PENDIENTE),
                new Paso("Picking completo", estado == EstadoPedido.LISTO || estado == EstadoPedido.DESPACHADO),
                new Paso("Despachado", estado == EstadoPedido.DESPACHADO));
    }

    public int getAvancePct() {
        long hechos = getPasos().stream().filter(Paso::isHecho).count();
        return (int) (hechos * 100 / getPasos().size());
    }

    public String getSiguientePaso() {
        if (detalles.isEmpty()) return "Agregar los productos del pedido";
        return switch (estado) {
            case PENDIENTE -> "Generar la orden de picking";
            case EN_PICKING -> "Completar el picking escaneando los QR";
            case LISTO -> "Despachar y emitir la guía de remisión";
            case DESPACHADO -> null;
        };
    }
}
