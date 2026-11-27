package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.maestros.Transportista;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Salida del CD sustentada con guia de remision (RF012, RF013). */
@Entity
@Table(name = "despacho")
@Getter
@Setter
@NoArgsConstructor
public class Despacho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_pedido", unique = true)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_transportista")
    private Transportista transportista;

    @Column(length = 10)
    private String placa;

    @Column(name = "licencia_conductor", length = 15)
    private String licenciaConductor;

    @Column(length = 30)
    private String motivo;

    @Column(name = "punto_partida", length = 200)
    private String puntoPartida;

    @Column(name = "punto_llegada", length = 200)
    private String puntoLlegada;

    @Column(name = "serie_gre", length = 4)
    private String serieGre;

    @Column(name = "numero_gre", length = 10)
    private String numeroGre;

    @Column(name = "peso_total_kg", precision = 12, scale = 2)
    private BigDecimal pesoTotalKg;

    @Column(name = "peso_balanza_kg", precision = 12, scale = 2)
    private BigDecimal pesoBalanzaKg;

    @Column(name = "fecha_traslado")
    private LocalDateTime fechaTraslado;

    @Column(length = 40)
    private String usuario;

    public String getGuia() {
        return serieGre + "-" + numeroGre;
    }

    public BigDecimal getDiferenciaBalanzaPct() {
        if (pesoBalanzaKg == null || pesoTotalKg == null || pesoTotalKg.signum() == 0) return null;
        return pesoBalanzaKg.subtract(pesoTotalKg).multiply(BigDecimal.valueOf(100))
                .divide(pesoTotalKg, 2, RoundingMode.HALF_UP);
    }
}
