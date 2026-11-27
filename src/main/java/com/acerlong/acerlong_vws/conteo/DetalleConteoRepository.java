package com.acerlong.acerlong_vws.conteo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleConteoRepository extends JpaRepository<DetalleConteo, Long> {
    long countByEstado(EstadoDetalleConteo estado);
}
