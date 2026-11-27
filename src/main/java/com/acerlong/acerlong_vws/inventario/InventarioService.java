package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.common.Num;
import com.acerlong.acerlong_vws.common.SecurityUtils;
import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.maestros.UbicacionRepository;
import com.acerlong.acerlong_vws.recepcion.EstadoLote;
import com.acerlong.acerlong_vws.recepcion.EstadoRecepcion;
import com.acerlong.acerlong_vws.recepcion.Lote;
import com.acerlong.acerlong_vws.recepcion.LoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Unico punto que modifica el stock. Cada cambio de stock genera su movimiento de kardex
 * en la misma transaccion (RNF006).
 */
@Service
@RequiredArgsConstructor
public class InventarioService {

    private final StockRepository stocks;
    private final MovimientoKardexRepository kardex;
    private final LoteRepository lotes;
    private final UbicacionRepository ubicaciones;
    private final AuditoriaService auditoria;

    public Lote buscarLote(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new BusinessException("Ingrese o escanee el código del lote");
        return lotes.findByCodigoLote(codigo.trim().toUpperCase())
                .orElseThrow(() -> new BusinessException("No existe el lote " + codigo));
    }

    public Ubicacion buscarUbicacion(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new BusinessException("Ingrese o escanee el código de la ubicación");
        return ubicaciones.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new BusinessException("No existe la ubicación " + codigo));
    }

    /** Registra un movimiento y calcula el saldo del producto. Rechaza saldos negativos. */
    MovimientoKardex registrarMovimiento(Lote lote, Ubicacion ubicacion, TipoMovimiento tipo, int cantidad,
                                         BigDecimal pesoKg, String documento, String detalle) {
        BigDecimal saldoAnterior = Num.nz(kardex.saldoProducto(lote.getProducto()));
        BigDecimal saldo = saldoAnterior.add(pesoKg);
        if (saldo.signum() < 0) throw new BusinessException("Saldo negativo no permitido para " + lote.getProducto().getSku());
        MovimientoKardex m = new MovimientoKardex();
        m.setProducto(lote.getProducto());
        m.setLote(lote);
        m.setUbicacion(ubicacion);
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setPesoKg(pesoKg);
        m.setSaldoPesoKg(saldo);
        m.setDocumentoRef(documento);
        m.setDetalle(detalle);
        m.setUsuario(SecurityUtils.usuarioActual());
        m.setFecha(LocalDateTime.now());
        return kardex.save(m);
    }

    /** Put-away: almacena el lote completo en la ubicacion escaneada (RF007). */
    @Transactional
    public Stock ubicarLote(String codigoLote, String codigoUbicacion, String motivo) {
        Lote lote = buscarLote(codigoLote);
        Ubicacion u = buscarUbicacion(codigoUbicacion);
        if (lote.getEstado() != EstadoLote.RECIBIDO) {
            throw new BusinessException("El lote " + lote.getCodigoLote() + " ya fue ubicado (" + lote.getEstado() + ")");
        }
        if (lote.getRecepcion().getEstado() == EstadoRecepcion.EN_PATIO) {
            throw new BusinessException("La recepción del lote aún no tiene pesaje registrado");
        }
        if (!u.getZona().admite(lote.getProducto())) {
            throw new BusinessException("La zona " + u.getZona().getCodigo() + " no admite la familia "
                    + lote.getProducto().getFamilia());
        }
        u.ocupar(lote.getPesoKg());
        Stock s = stocks.findByLoteAndUbicacion(lote, u).orElseGet(() -> new Stock(lote, u));
        s.setCantidad(s.getCantidad() + lote.getCantidad());
        s.setPesoKg(s.getPesoKg().add(lote.getPesoKg()));
        stocks.save(s);
        lote.setEstado(EstadoLote.UBICADO);
        registrarMovimiento(lote, u, TipoMovimiento.INGRESO, lote.getCantidad(), lote.getPesoKg(),
                lote.getRecepcion().getNumero(), "Ingreso a " + u.getCodigo());
        if (motivo != null && !motivo.isBlank()) {
            auditoria.registrar("PUTAWAY", "lote", lote.getCodigoLote() + " en " + u.getCodigo()
                    + " (distinta a la sugerida): " + motivo);
        }
        return s;
    }

    /** Traslado interno de paquetes entre ubicaciones (RF008). */
    @Transactional
    public void trasladar(Long stockId, String codigoDestino, int cantidad) {
        Stock origen = stocks.findById(stockId).orElseThrow(() -> new BusinessException("Stock no encontrado"));
        Ubicacion destino = buscarUbicacion(codigoDestino);
        if (destino.getId().equals(origen.getUbicacion().getId())) throw new BusinessException("La ubicación destino es la misma");
        if (cantidad <= 0 || cantidad > origen.getDisponible()) {
            throw new BusinessException("Cantidad no válida (disponible: " + origen.getDisponible() + ")");
        }
        Lote lote = origen.getLote();
        if (!destino.getZona().admite(lote.getProducto())) {
            throw new BusinessException("La zona destino no admite la familia " + lote.getProducto().getFamilia());
        }
        BigDecimal peso = cantidad == origen.getCantidad() ? origen.getPesoKg() : lote.pesoDe(cantidad);
        destino.ocupar(peso);
        origen.getUbicacion().liberar(peso);
        origen.setCantidad(origen.getCantidad() - cantidad);
        origen.setPesoKg(origen.getPesoKg().subtract(peso));
        Stock d = stocks.findByLoteAndUbicacion(lote, destino).orElseGet(() -> new Stock(lote, destino));
        d.setCantidad(d.getCantidad() + cantidad);
        d.setPesoKg(d.getPesoKg().add(peso));
        stocks.save(d);
        String doc = "TRF-" + System.currentTimeMillis() % 1000000;
        registrarMovimiento(lote, destino, TipoMovimiento.TRASLADO, cantidad, BigDecimal.ZERO, doc,
                origen.getUbicacion().getCodigo() + " → " + destino.getCodigo() + " (" + peso + " kg)");
    }

    /** Salida por despacho de una cantidad previamente reservada. */
    @Transactional
    public BigDecimal salidaReservada(Stock s, int cantidad, String documento) {
        if (cantidad > s.getCantidad() || cantidad > s.getCantidadReservada()) {
            throw new BusinessException("Cantidad reservada inconsistente en " + s.getUbicacion().getCodigo());
        }
        Lote lote = s.getLote();
        BigDecimal peso = cantidad == s.getCantidad() ? s.getPesoKg() : lote.pesoDe(cantidad);
        s.setCantidad(s.getCantidad() - cantidad);
        s.setCantidadReservada(s.getCantidadReservada() - cantidad);
        s.setPesoKg(s.getPesoKg().subtract(peso));
        s.getUbicacion().liberar(peso);
        registrarMovimiento(lote, s.getUbicacion(), TipoMovimiento.SALIDA, -cantidad, peso.negate(), documento,
                "Despacho desde " + s.getUbicacion().getCodigo());
        if (stocks.findByLote(lote).stream().mapToInt(Stock::getCantidad).sum() == 0) {
            lote.setEstado(EstadoLote.DESPACHADO);
        }
        return peso;
    }

    /** Ajuste de inventario aprobado (RF017). */
    @Transactional
    public void ajustar(Stock s, int cantidadFisica, String documento) {
        int dif = cantidadFisica - s.getCantidad();
        if (dif == 0) return;
        if (cantidadFisica < s.getCantidadReservada()) {
            throw new BusinessException("No se puede ajustar por debajo de lo reservado para picking ("
                    + s.getCantidadReservada() + ")");
        }
        Lote lote = s.getLote();
        BigDecimal peso = lote.pesoDe(Math.abs(dif));
        if (dif > 0) {
            s.getUbicacion().ocupar(peso);
            s.setPesoKg(s.getPesoKg().add(peso));
        } else {
            peso = cantidadFisica == 0 ? s.getPesoKg() : peso;
            s.getUbicacion().liberar(peso);
            s.setPesoKg(s.getPesoKg().subtract(peso));
            peso = peso.negate();
        }
        s.setCantidad(cantidadFisica);
        registrarMovimiento(lote, s.getUbicacion(), TipoMovimiento.AJUSTE, dif, peso, documento,
                "Ajuste por conteo en " + s.getUbicacion().getCodigo());
    }
}
