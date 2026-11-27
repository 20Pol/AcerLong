package com.acerlong.acerlong_vws.conteo;

import com.acerlong.acerlong_vws.inventario.Stock;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "detalle_conteo")
@Getter
@Setter
@NoArgsConstructor
public class DetalleConteo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conteo")
    private ConteoCiclico conteo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_stock")
    private Stock stock;

    @Column(name = "cantidad_sistema")
    private int cantidadSistema;

    @Column(name = "cantidad_fisica")
    private Integer cantidadFisica;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoDetalleConteo estado = EstadoDetalleConteo.PENDIENTE;

    @Column(name = "contado_por", length = 40)
    private String contadoPor;

    @Column(name = "aprobado_por", length = 40)
    private String aprobadoPor;

    public int getDiferencia() {
        return cantidadFisica == null ? 0 : cantidadFisica - cantidadSistema;
    }
}
