package com.acerlong.acerlong_vws.maestros;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransportistaRepository extends JpaRepository<Transportista, Long> {
    boolean existsByRuc(String ruc);

    List<Transportista> findAllByOrderByRazonSocialAsc();
}
