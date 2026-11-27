package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.recepcion.Lote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoKardexRepository extends JpaRepository<MovimientoKardex, Long> {

    Optional<MovimientoKardex> findTopByProductoOrderByIdDesc(Producto producto);

    Optional<MovimientoKardex> findTopByProductoAndFechaBeforeOrderByIdDesc(Producto producto, LocalDateTime fecha);

    Page<MovimientoKardex> findByProductoAndFechaBetweenOrderByIdAsc(Producto producto, LocalDateTime desde,
                                                                      LocalDateTime hasta, Pageable pageable);

    List<MovimientoKardex> findByProductoAndFechaBetweenOrderByIdAsc(Producto producto, LocalDateTime desde,
                                                                      LocalDateTime hasta);

    List<MovimientoKardex> findByLoteOrderByIdAsc(Lote lote);

    @Query("select sum(m.pesoKg) from MovimientoKardex m where m.producto = :producto")
    BigDecimal saldoProducto(@Param("producto") Producto producto);
}
