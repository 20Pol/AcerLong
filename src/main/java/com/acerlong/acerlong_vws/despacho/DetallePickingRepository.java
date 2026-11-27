package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.recepcion.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DetallePickingRepository extends JpaRepository<DetallePicking, Long> {
    @Query("select d from DetallePicking d where d.stock.lote = :lote order by d.id")
    List<DetallePicking> findByLote(@Param("lote") Lote lote);
}
