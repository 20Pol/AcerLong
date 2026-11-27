package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.inventario.Stock;
import com.acerlong.acerlong_vws.inventario.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Generacion y ejecucion del picking con escaneo QR (RF010, RF011). */
@Service
@RequiredArgsConstructor
public class PickingService {

    private final PedidoService pedidoService;
    private final OrdenPickingRepository ordenes;
    private final StockRepository stocks;
    private final AuditoriaService auditoria;

    public OrdenPicking buscar(Long id) {
        return ordenes.findById(id).orElseThrow(() -> new BusinessException("La orden de picking no existe"));
    }

    /** Asigna lotes por FIFO (fecha de produccion mas antigua) y reserva el stock. */
    @Transactional
    public OrdenPicking generar(Long pedidoId, String operador) {
        Pedido pedido = pedidoService.buscar(pedidoId);
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) throw new BusinessException("El pedido no está pendiente");
        if (pedido.getDetalles().isEmpty()) throw new BusinessException("El pedido no tiene líneas");
        OrdenPicking o = new OrdenPicking();
        o.setPedido(pedido);
        o.setOperador(operador == null || operador.isBlank() ? null : operador);
        o.setFechaGeneracion(LocalDateTime.now());
        for (DetallePedido d : pedido.getDetalles()) {
            int falta = d.getPendiente();
            for (Stock s : stocks.findDisponibleFifo(d.getProducto())) {
                if (falta == 0) break;
                int tomar = Math.min(falta, s.getDisponible());
                s.setCantidadReservada(s.getCantidadReservada() + tomar);
                DetallePicking t = new DetallePicking();
                t.setOrden(o);
                t.setStock(s);
                t.setCantidad(tomar);
                t.setPesoKg(s.getLote().pesoDe(tomar));
                o.getTareas().add(t);
                falta -= tomar;
            }
            if (falta > 0) {
                throw new BusinessException("Stock insuficiente de " + d.getProducto().getSku() + ": faltan " + falta
                        + " " + d.getProducto().getUnidad());
            }
        }
        // recorrido: ordenar por ubicacion
        o.getTareas().sort(Comparator.comparing(t -> t.getStock().getUbicacion().getCodigo()));
        for (int i = 0; i < o.getTareas().size(); i++) o.getTareas().get(i).setSecuencia(i + 1);
        ordenes.save(o);
        o.setNumero(String.format("OP-%d-%05d", LocalDate.now().getYear(), o.getId()));
        pedido.setEstado(EstadoPedido.EN_PICKING);
        auditoria.registrar("CREAR", "orden_picking", o.getNumero() + " para " + pedido.getNroPedido());
        return o;
    }

    /** Valida el escaneo de ubicacion y lote de la tarea actual. */
    @Transactional
    public OrdenPicking confirmarEscaneo(Long ordenId, Long tareaId, String qrUbicacion, String qrLote) {
        OrdenPicking o = buscar(ordenId);
        if (o.getEstado() == EstadoPicking.COMPLETADA) throw new BusinessException("La orden ya está completada");
        DetallePicking t = o.getTareas().stream().filter(x -> x.getId().equals(tareaId)).findFirst()
                .orElseThrow(() -> new BusinessException("Tarea no encontrada"));
        if (t.isEscaneado()) throw new BusinessException("La tarea ya fue confirmada");
        String ubi = t.getStock().getUbicacion().getCodigo();
        String lote = t.getStock().getLote().getCodigoLote();
        if (qrUbicacion == null || !ubi.equalsIgnoreCase(qrUbicacion.trim())) {
            throw new BusinessException("Ubicación incorrecta: se esperaba " + ubi);
        }
        if (qrLote == null || !lote.equalsIgnoreCase(qrLote.trim())) {
            throw new BusinessException("Lote incorrecto: se esperaba " + lote + ". No recoja este material.");
        }
        t.setEscaneado(true);
        t.setFechaEscaneo(LocalDateTime.now());
        if (o.getEstado() == EstadoPicking.GENERADA) {
            o.setEstado(EstadoPicking.EN_CURSO);
            o.setFechaInicio(LocalDateTime.now());
        }
        for (DetallePedido d : o.getPedido().getDetalles()) {
            if (d.getProducto().getId().equals(t.getStock().getLote().getProducto().getId())) {
                d.setCantidadAtendida(d.getCantidadAtendida() + t.getCantidad());
            }
        }
        if (o.getTareas().stream().allMatch(DetallePicking::isEscaneado)) {
            o.setEstado(EstadoPicking.COMPLETADA);
            o.setFechaFin(LocalDateTime.now());
            o.getPedido().setEstado(EstadoPedido.LISTO);
            auditoria.registrar("COMPLETAR", "orden_picking", o.getNumero());
        }
        return o;
    }

    /** Faltante en la ubicacion: libera la reserva y busca otro lote FIFO. */
    @Transactional
    public void reportarFaltante(Long ordenId, Long tareaId) {
        OrdenPicking o = buscar(ordenId);
        DetallePicking t = o.getTareas().stream().filter(x -> x.getId().equals(tareaId)).findFirst()
                .orElseThrow(() -> new BusinessException("Tarea no encontrada"));
        if (t.isEscaneado()) throw new BusinessException("La tarea ya fue confirmada");
        Stock actual = t.getStock();
        List<Stock> alternativas = stocks.findDisponibleFifo(actual.getLote().getProducto()).stream()
                .filter(s -> !s.getId().equals(actual.getId()) && s.getDisponible() >= t.getCantidad())
                .toList();
        if (alternativas.isEmpty()) {
            throw new BusinessException("No hay otro lote con stock suficiente. Informe al jefe de almacén.");
        }
        Stock nuevo = alternativas.get(0);
        actual.setCantidadReservada(actual.getCantidadReservada() - t.getCantidad());
        nuevo.setCantidadReservada(nuevo.getCantidadReservada() + t.getCantidad());
        t.setStock(nuevo);
        t.setPesoKg(nuevo.getLote().pesoDe(t.getCantidad()));
        auditoria.registrar("FALTANTE", "orden_picking", o.getNumero() + ": faltante en "
                + actual.getUbicacion().getCodigo() + " lote " + actual.getLote().getCodigoLote()
                + "; reasignado a " + nuevo.getUbicacion().getCodigo());
    }
}
