package com.acerlong.acerlong_vws.despacho;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orden_picking")
@Getter
@Setter
@NoArgsConstructor
public class OrdenPicking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20, unique = true)
    private String numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pedido")
    private Pedido pedido;

    /** username del operador asignado */
    @Column(length = 40)
    private String operador;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoPicking estado = EstadoPicking.GENERADA;

    @Column(name = "fecha_generacion")
    private LocalDateTime fechaGeneracion;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("secuencia ASC")
    private List<DetallePicking> tareas = new ArrayList<>();

    public long getTareasHechas() {
        return tareas.stream().filter(DetallePicking::isEscaneado).count();
    }

    public DetallePicking getSiguienteTarea() {
        return tareas.stream().filter(t -> !t.isEscaneado()).findFirst().orElse(null);
    }
}
