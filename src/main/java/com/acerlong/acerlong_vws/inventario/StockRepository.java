package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.maestros.EstadoUbicacion;
import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.maestros.Zona;
import com.acerlong.acerlong_vws.recepcion.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByLoteAndUbicacion(Lote lote, Ubicacion ubicacion);

    List<Stock> findByLote(Lote lote);

    List<Stock> findByLoteOrderByIdAsc(Lote lote);

    @Query("select s from Stock s where s.cantidad > 0 order by s.lote.producto.sku, s.ubicacion.codigo")
    List<Stock> findConSaldo();

    @Query("select s from Stock s where s.cantidad > 0 and s.ubicacion.zona = :zona order by s.ubicacion.codigo")
    List<Stock> findConSaldoPorZona(@Param("zona") Zona zona);

    @Query("select s from Stock s where s.cantidad > 0 and s.lote.producto = :producto order by s.ubicacion.codigo")
    List<Stock> findConSaldoPorProducto(@Param("producto") Producto producto);

    /** Stock disponible de un producto ordenado FIFO (lote mas antiguo primero) y por recorrido. */
    @Query("select s from Stock s where s.lote.producto = :producto and s.cantidad > s.cantidadReservada "
            + "and s.ubicacion.estado <> :bloqueada "
            + "order by s.lote.fechaProduccion asc, s.lote.id asc, s.ubicacion.distanciaDespachoM asc")
    List<Stock> findDisponibleFifo(@Param("producto") Producto producto, @Param("bloqueada") EstadoUbicacion bloqueada);

    default List<Stock> findDisponibleFifo(Producto producto) {
        return findDisponibleFifo(producto, EstadoUbicacion.BLOQUEADA);
    }

    @Query("select s from Stock s where s.cantidad > 0 and s.lote.producto = :producto")
    List<Stock> findByProducto(@Param("producto") Producto producto);

    @Query("select s from Stock s where s.cantidad > 0 and s.lote.producto.claseAbc = 'A' order by s.ubicacion.codigo")
    List<Stock> findConSaldoClaseA();
}
