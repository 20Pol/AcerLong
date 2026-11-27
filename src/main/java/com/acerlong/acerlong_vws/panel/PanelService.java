package com.acerlong.acerlong_vws.panel;

import com.acerlong.acerlong_vws.conteo.ConteoCiclico;
import com.acerlong.acerlong_vws.conteo.ConteoCiclicoRepository;
import com.acerlong.acerlong_vws.conteo.EstadoConteo;
import com.acerlong.acerlong_vws.despacho.*;
import com.acerlong.acerlong_vws.inventario.Stock;
import com.acerlong.acerlong_vws.inventario.StockRepository;
import com.acerlong.acerlong_vws.maestros.*;
import com.acerlong.acerlong_vws.recepcion.EstadoRecepcion;
import com.acerlong.acerlong_vws.recepcion.Recepcion;
import com.acerlong.acerlong_vws.recepcion.RecepcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/** Indicadores del panel (RF019 - RF021). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PanelService {

    private final StockRepository stocks;
    private final UbicacionRepository ubicaciones;
    private final ZonaRepository zonas;
    private final ProductoRepository productos;
    private final DespachoRepository despachos;
    private final PedidoRepository pedidos;
    private final ConteoCiclicoRepository conteos;
    private final RecepcionRepository recepciones;

    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class OcupacionZona {
        private final Zona zona;
        private final BigDecimal ocupadoKg;
        private final BigDecimal capacidadKg;
        private final int pct;
    }

    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class StockCritico {
        private final Producto producto;
        private final BigDecimal stockTn;
        private final String nivel;
    }

    public BigDecimal stockTotalTn() {
        return stocks.findConSaldo().stream().map(Stock::getPesoKg).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(1000), 1, RoundingMode.HALF_UP);
    }

    public List<OcupacionZona> ocupacionPorZona() {
        List<OcupacionZona> res = new ArrayList<>();
        for (Zona z : zonas.findAllByOrderByCodigoAsc()) {
            BigDecimal oc = BigDecimal.ZERO, cap = BigDecimal.ZERO;
            for (Ubicacion u : ubicaciones.findByZonaOrderByCodigoAsc(z)) {
                if (u.isBloqueada()) continue;
                oc = oc.add(u.getOcupadoKg());
                cap = cap.add(u.getCapacidadKg());
            }
            res.add(new OcupacionZona(z, oc, cap, pct(oc, cap)));
        }
        return res;
    }

    public int ocupacionGlobal(List<OcupacionZona> zonasOc) {
        BigDecimal oc = zonasOc.stream().map(OcupacionZona::getOcupadoKg).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cap = zonasOc.stream().map(OcupacionZona::getCapacidadKg).reduce(BigDecimal.ZERO, BigDecimal::add);
        return pct(oc, cap);
    }

    private int pct(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) return 0;
        return a.multiply(BigDecimal.valueOf(100)).divide(b, 0, RoundingMode.HALF_UP).intValue();
    }

    public List<StockCritico> stockCritico() {
        Map<Long, BigDecimal> porProducto = new HashMap<>();
        for (Stock s : stocks.findConSaldo()) {
            porProducto.merge(s.getLote().getProducto().getId(), s.getPesoKg(), BigDecimal::add);
        }
        List<StockCritico> res = new ArrayList<>();
        for (Producto p : productos.findAllByOrderBySkuAsc()) {
            BigDecimal tn = porProducto.getOrDefault(p.getId(), BigDecimal.ZERO)
                    .divide(BigDecimal.valueOf(1000), 1, RoundingMode.HALF_UP);
            BigDecimal min = p.getStockMinimoTn();
            if (min == null || min.signum() == 0) continue;
            if (tn.compareTo(min.multiply(new BigDecimal("0.6"))) < 0) res.add(new StockCritico(p, tn, "Crítico"));
            else if (tn.compareTo(min) < 0) res.add(new StockCritico(p, tn, "Bajo"));
        }
        res.sort(Comparator.comparing(StockCritico::getNivel));
        return res;
    }

    public List<Despacho> despachosDe(LocalDate dia) {
        return despachos.findByFechaTrasladoBetweenOrderByIdAsc(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());
    }

    public List<Pedido> pedidosParaHoy() {
        return pedidos.findByFechaEntregaOrderByIdAsc(LocalDate.now());
    }

    public long pedidosEnPicking() {
        return pedidos.findByEstadoOrderByFechaEntregaAsc(EstadoPedido.EN_PICKING).size();
    }

    /** Exactitud de inventario de los ultimos conteos cerrados. */
    public Double exactitudInventario() {
        long contados = 0, sinDif = 0;
        for (ConteoCiclico c : conteos.findTop10ByEstadoOrderByIdDesc(EstadoConteo.CERRADO)) {
            contados += c.getContados();
            sinDif += c.getContados() - c.getConDiferencia();
        }
        return contados == 0 ? null : 100.0 * sinDif / contados;
    }

    /** Toneladas despachadas por dia en los ultimos 7 dias (grafico del panel). */
    public Map<String, BigDecimal> despachosUltimos7Dias() {
        Map<String, BigDecimal> res = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            BigDecimal tn = despachosDe(d).stream().map(Despacho::getPesoTotalKg).reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(1000), 1, RoundingMode.HALF_UP);
            res.put(String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue()), tn);
        }
        return res;
    }

    public List<Recepcion> recepcionesObservadas() {
        return recepciones.findTop100ByOrderByIdDesc().stream()
                .filter(r -> r.getEstado() == EstadoRecepcion.OBSERVADA
                        || (r.getEstado() == EstadoRecepcion.CERRADA && r.getObservacion() != null && !r.getObservacion().isBlank()))
                .toList();
    }
}
