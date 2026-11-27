package com.acerlong.acerlong_vws.conteo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConteoCiclicoRepository extends JpaRepository<ConteoCiclico, Long> {
    List<ConteoCiclico> findTop50ByOrderByIdDesc();

    List<ConteoCiclico> findTop10ByEstadoOrderByIdDesc(EstadoConteo estado);

    long countByEstadoNot(EstadoConteo estado);
}
