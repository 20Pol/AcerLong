package com.acerlong.acerlong_vws.recepcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RecepcionRepository extends JpaRepository<Recepcion, Long> {
    List<Recepcion> findTop100ByOrderByIdDesc();

    List<Recepcion> findByFechaArriboBetweenOrderByIdDesc(LocalDateTime desde, LocalDateTime hasta);

    List<Recepcion> findByEstadoOrderByIdDesc(EstadoRecepcion estado);

    long countByEstado(EstadoRecepcion estado);

    long countByEstadoIn(java.util.Collection<EstadoRecepcion> estados);
}
