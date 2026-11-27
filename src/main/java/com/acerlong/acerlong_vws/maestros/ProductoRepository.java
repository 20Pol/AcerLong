package com.acerlong.acerlong_vws.maestros;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Producto> findAllByOrderBySkuAsc();
}
