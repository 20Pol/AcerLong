package com.acerlong.acerlong_vws.panel;

import com.acerlong.acerlong_vws.conteo.ConteoCiclicoRepository;
import com.acerlong.acerlong_vws.conteo.DetalleConteoRepository;
import com.acerlong.acerlong_vws.conteo.EstadoConteo;
import com.acerlong.acerlong_vws.conteo.EstadoDetalleConteo;
import com.acerlong.acerlong_vws.despacho.EstadoPedido;
import com.acerlong.acerlong_vws.despacho.EstadoPicking;
import com.acerlong.acerlong_vws.despacho.OrdenPickingRepository;
import com.acerlong.acerlong_vws.despacho.PedidoRepository;
import com.acerlong.acerlong_vws.recepcion.EstadoLote;
import com.acerlong.acerlong_vws.recepcion.EstadoRecepcion;
import com.acerlong.acerlong_vws.recepcion.LoteRepository;
import com.acerlong.acerlong_vws.recepcion.RecepcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Calcula lo que falta por hacer en cada etapa del flujo del almacen. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PendientesService {

    private final RecepcionRepository recepciones;
    private final LoteRepository lotes;
    private final PedidoRepository pedidos;
    private final OrdenPickingRepository ordenes;
    private final DetalleConteoRepository detallesConteo;
    private final ConteoCiclicoRepository conteos;

    public Pendientes calcular() {
        Pendientes p = new Pendientes();
        p.setCamionesEnPatio(recepciones.countByEstado(EstadoRecepcion.EN_PATIO));
        p.setRecepcionesPorCerrar(recepciones.countByEstadoIn(List.of(EstadoRecepcion.CONCILIADA, EstadoRecepcion.OBSERVADA)));
        p.setLotesPorUbicar(lotes.contarPorUbicar(EstadoLote.RECIBIDO, EstadoRecepcion.EN_PATIO));
        p.setPedidosSinPicking(pedidos.countByEstado(EstadoPedido.PENDIENTE));
        p.setPickingAbiertos(ordenes.countByEstadoIn(List.of(EstadoPicking.GENERADA, EstadoPicking.EN_CURSO)));
        p.setPedidosPorDespachar(pedidos.countByEstado(EstadoPedido.LISTO));
        p.setAjustesPorAprobar(detallesConteo.countByEstado(EstadoDetalleConteo.DIFERENCIA));
        p.setConteosAbiertos(conteos.countByEstadoNot(EstadoConteo.CERRADO));
        return p;
    }
}
