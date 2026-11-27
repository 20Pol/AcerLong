package com.acerlong.acerlong_vws.maestros;

import com.acerlong.acerlong_vws.common.BusinessException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "ubicacion")
@Getter
@Setter
@NoArgsConstructor
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_zona")
    private Zona zona;

    /** Codigo impreso en el QR de la ubicacion, ej. A-R03-N2-P05 */
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "capacidad_kg", precision = 12, scale = 2)
    private BigDecimal capacidadKg;

    @Column(name = "ocupado_kg", precision = 12, scale = 2)
    private BigDecimal ocupadoKg = BigDecimal.ZERO;

    /** Distancia aproximada a la zona de despacho (m) */
    @Column(name = "distancia_despacho_m")
    private int distanciaDespachoM;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoUbicacion estado = EstadoUbicacion.LIBRE;

    public Ubicacion(Zona zona, String codigo, BigDecimal capacidadKg, int distanciaDespachoM) {
        this.zona = zona;
        this.codigo = codigo;
        this.capacidadKg = capacidadKg;
        this.distanciaDespachoM = distanciaDespachoM;
    }

    public BigDecimal getLibreKg() {
        return capacidadKg.subtract(ocupadoKg).max(BigDecimal.ZERO);
    }

    public int getOcupacionPct() {
        if (capacidadKg == null || capacidadKg.signum() == 0) return 0;
        return ocupadoKg.multiply(BigDecimal.valueOf(100)).divide(capacidadKg, 0, RoundingMode.HALF_UP).intValue();
    }

    public boolean isBloqueada() {
        return estado == EstadoUbicacion.BLOQUEADA;
    }

    public void ocupar(BigDecimal kg) {
        if (isBloqueada()) throw new BusinessException("La ubicación " + codigo + " está bloqueada");
        if (kg.compareTo(getLibreKg()) > 0) {
            throw new BusinessException("La ubicación " + codigo + " no tiene capacidad suficiente (libre: "
                    + getLibreKg() + " kg)");
        }
        ocupadoKg = ocupadoKg.add(kg);
        recalcularEstado();
    }

    public void liberar(BigDecimal kg) {
        ocupadoKg = ocupadoKg.subtract(kg).max(BigDecimal.ZERO);
        recalcularEstado();
    }

    public void recalcularEstado() {
        if (isBloqueada()) return;
        if (ocupadoKg.signum() == 0) estado = EstadoUbicacion.LIBRE;
        else if (ocupadoKg.compareTo(capacidadKg) >= 0) estado = EstadoUbicacion.LLENA;
        else estado = EstadoUbicacion.PARCIAL;
    }
}
