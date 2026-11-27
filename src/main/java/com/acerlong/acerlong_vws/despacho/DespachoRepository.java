package com.acerlong.acerlong_vws.despacho;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DespachoRepository extends JpaRepository<Despacho, Long> {
    Optional<Despacho> findByPedido(Pedido pedido);

    List<Despacho> findTop100ByOrderByIdDesc();

    List<Despacho> findByFechaTrasladoBetweenOrderByIdAsc(LocalDateTime desde, LocalDateTime hasta);

    @Query("select max(d.numeroGre) from Despacho d where d.serieGre = ?1")
    String ultimoNumero(String serie);
}
