package com.acerlong.acerlong_vws.recepcion;

import com.acerlong.acerlong_vws.maestros.Transportista;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.acerlong.acerlong_vws.common.Paso;

/** Arribo de un camion desde la planta de Pisco (RF001-RF003). */
@Entity
@Table(name = "recepcion")
@Getter
@Setter
@NoArgsConstructor
public class Recepcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20, unique = true)
    private String numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_transportista")
    private Transportista transportista;

    @Column(name = "registrado_por", length = 40)
    private String registradoPor;

    @Column(length = 10, nullable = false)
    private String placa;

    @Column(length = 100)
    private String conductor;

    @Column(name = "serie_guia", length = 4, nullable = false)
    private String serieGuia;

    @Column(name = "numero_guia", length = 10, nullable = false)
    private String numeroGuia;

    @Column(name = "peso_guia_kg", precision = 12, scale = 2, nullable = false)
    private BigDecimal pesoGuiaKg;

    @Column(name = "paquetes_guia")
    private Integer paquetesGuia;

    @Column(name = "peso_bruto_kg", precision = 12, scale = 2)
    private BigDecimal pesoBrutoKg;

    @Column(name = "tara_kg", precision = 12, scale = 2)
    private BigDecimal taraKg;

    @Column(name = "diferencia_pct", precision = 6, scale = 3)
    private BigDecimal diferenciaPct;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoRecepcion estado = EstadoRecepcion.EN_PATIO;

    @Column(length = 500)
    private String observacion;

    @Column(name = "fecha_arribo")
    private LocalDateTime fechaArribo;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @OneToMany(mappedBy = "recepcion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Lote> lotes = new ArrayList<>();

    public String getGuia() {
        return serieGuia + "-" + numeroGuia;
    }

    public BigDecimal getPesoNetoKg() {
        if (pesoBrutoKg == null || taraKg == null) return null;
        return pesoBrutoKg.subtract(taraKg);
    }

    public BigDecimal getDiferenciaKg() {
        BigDecimal neto = getPesoNetoKg();
        return neto == null ? null : neto.subtract(pesoGuiaKg);
    }

    /** Calcula la diferencia % y devuelve true si esta dentro de la tolerancia. */
    public boolean conciliar(BigDecimal toleranciaPct) {
        BigDecimal neto = getPesoNetoKg();
        diferenciaPct = neto.subtract(pesoGuiaKg).multiply(BigDecimal.valueOf(100))
                .divide(pesoGuiaKg, 3, RoundingMode.HALF_UP);
        boolean ok = diferenciaPct.abs().compareTo(toleranciaPct) <= 0;
        estado = ok ? EstadoRecepcion.CONCILIADA : EstadoRecepcion.OBSERVADA;
        return ok;
    }

    public int getPaquetesRegistrados() {
        return lotes.stream().mapToInt(Lote::getCantidad).sum();
    }

    public BigDecimal getPesoLotesKg() {
        return lotes.stream().map(Lote::getPesoKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isCerrada() {
        return estado == EstadoRecepcion.CERRADA;
    }

    // ---------- Barra de progreso del flujo de recepcion ----------
    private boolean lotesUbicados() {
        return !lotes.isEmpty() && lotes.stream().allMatch(l -> l.getEstado() != EstadoLote.RECIBIDO);
    }

    public List<Paso> getPasos() {
        return List.of(
                new Paso("Arribo", true),
                new Paso("Pesaje", estado != EstadoRecepcion.EN_PATIO),
                new Paso("Lotes", !lotes.isEmpty()),
                new Paso("Cierre", estado == EstadoRecepcion.CERRADA),
                new Paso("Ubicación", lotesUbicados()));
    }

    public int getAvancePct() {
        long hechos = getPasos().stream().filter(Paso::isHecho).count();
        return (int) (hechos * 100 / getPasos().size());
    }

    /** Lo que falta hacer a continuacion. */
    public String getSiguientePaso() {
        if (estado == EstadoRecepcion.EN_PATIO) return "Registrar el pesaje del camión en balanza";
        if (lotes.isEmpty()) return "Registrar los lotes recibidos";
        if (estado == EstadoRecepcion.OBSERVADA && (observacion == null || observacion.isBlank()))
            return "Registrar la observación por diferencia de peso";
        if (estado != EstadoRecepcion.CERRADA) return "Imprimir etiquetas QR y cerrar la recepción";
        if (!lotesUbicados()) return "Ubicar los lotes en el almacén (menú Ubicar lotes)";
        return null;
    }
}
