package com.acerlong.acerlong_vws.despacho;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByNroPedido(String nroPedido);

    boolean existsByNroPedido(String nroPedido);

    List<Pedido> findTop200ByOrderByIdDesc();

    List<Pedido> findByFechaEntregaOrderByIdAsc(LocalDate fecha);

    List<Pedido> findByEstadoOrderByFechaEntregaAsc(EstadoPedido estado);

    long countByEstado(EstadoPedido estado);
}
