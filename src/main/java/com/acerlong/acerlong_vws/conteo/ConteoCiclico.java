package com.acerlong.acerlong_vws.conteo;

import com.acerlong.acerlong_vws.maestros.Zona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conteo_ciclico")
@Getter
@Setter
@NoArgsConstructor
public class ConteoCiclico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20, unique = true)
    private String numero;

    @Column(name = "fecha_programada")
    private LocalDate fechaProgramada;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private CriterioConteo criterio;

    @ManyToOne
    @JoinColumn(name = "id_zona")
    private Zona zona;

    @Column(length = 40)
    private String responsable;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoConteo estado = EstadoConteo.PROGRAMADO;

    @OneToMany(mappedBy = "conteo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<DetalleConteo> detalles = new ArrayList<>();

    public long getContados() {
        return detalles.stream().filter(d -> d.getCantidadFisica() != null).count();
    }

    public long getConDiferencia() {
        return detalles.stream().filter(d -> d.getCantidadFisica() != null && d.getDiferencia() != 0).count();
    }

    /** % de ubicaciones contadas sin diferencia (exactitud de inventario). */
    public double getExactitudPct() {
        long contados = getContados();
        if (contados == 0) return 0;
        return 100.0 * (contados - getConDiferencia()) / contados;
    }
}
