package com.acerlong.acerlong_vws.despacho;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrdenPickingRepository extends JpaRepository<OrdenPicking, Long> {
    List<OrdenPicking> findByEstadoInOrderByIdAsc(Collection<EstadoPicking> estados);

    List<OrdenPicking> findTop50ByOrderByIdDesc();

    List<OrdenPicking> findByPedido(Pedido pedido);

    long countByEstadoIn(Collection<EstadoPicking> estados);
}
