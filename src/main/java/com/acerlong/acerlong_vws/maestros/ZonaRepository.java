package com.acerlong.acerlong_vws.maestros;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZonaRepository extends JpaRepository<Zona, Long> {
    List<Zona> findAllByOrderByCodigoAsc();

    boolean existsByCodigo(String codigo);
}
