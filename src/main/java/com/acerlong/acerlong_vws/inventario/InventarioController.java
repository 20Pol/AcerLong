package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.despacho.DespachoRepository;
import com.acerlong.acerlong_vws.despacho.DetallePicking;
import com.acerlong.acerlong_vws.despacho.DetallePickingRepository;
import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.ProductoRepository;
import com.acerlong.acerlong_vws.maestros.Zona;
import com.acerlong.acerlong_vws.maestros.ZonaRepository;
import com.acerlong.acerlong_vws.recepcion.Lote;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/** Stock en tiempo real, kardex y trazabilidad (RF014, RF015, RF018). */
@Controller
@RequestMapping("/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final StockRepository stocks;
    private final MovimientoKardexRepository kardex;
    private final ProductoRepository productos;
    private final ZonaRepository zonas;
    private final InventarioService inventario;
    private final DetallePickingRepository detallesPicking;
    private final DespachoRepository despachos;

    @GetMapping("/stock")
    public String stock(@RequestParam(required = false) Long productoId, @RequestParam(required = false) Long zonaId,
                        Model model) {
        List<Stock> lista;
        if (productoId != null) {
            Producto p = productos.findById(productoId).orElseThrow();
            lista = stocks.findConSaldoPorProducto(p);
        } else if (zonaId != null) {
            Zona z = zonas.findById(zonaId).orElseThrow();
            lista = stocks.findConSaldoPorZona(z);
        } else {
            lista = stocks.findConSaldo();
        }
        model.addAttribute("stocks", lista);
        model.addAttribute("totalKg", lista.stream().map(Stock::getPesoKg).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("productos", productos.findAllByOrderBySkuAsc());
        model.addAttribute("zonas", zonas.findAllByOrderByCodigoAsc());
        model.addAttribute("productoId", productoId);
        model.addAttribute("zonaId", zonaId);
        return "inventario/stock";
    }

    @GetMapping("/kardex")
    public String kardex(@RequestParam(required = false) Long productoId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        LocalDate d = desde != null ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate h = hasta != null ? hasta : LocalDate.now();
        model.addAttribute("productos", productos.findAllByOrderBySkuAsc());
        model.addAttribute("desde", d);
        model.addAttribute("hasta", h);
        model.addAttribute("productoId", productoId);
        if (productoId != null) {
            Producto p = productos.findById(productoId).orElseThrow();
            model.addAttribute("producto", p);
            model.addAttribute("saldoInicial", kardex.findTopByProductoAndFechaBeforeOrderByIdDesc(p, d.atStartOfDay())
                    .map(MovimientoKardex::getSaldoPesoKg).orElse(BigDecimal.ZERO));
            model.addAttribute("pagina", kardex.findByProductoAndFechaBetweenOrderByIdAsc(p, d.atStartOfDay(),
                    h.plusDays(1).atStartOfDay(), PageRequest.of(page, 50)));
        }
        return "inventario/kardex";
    }

    /** Exporta el kardex a CSV (se abre con Excel). */
    @GetMapping("/kardex.csv")
    public void kardexCsv(@RequestParam Long productoId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                          HttpServletResponse resp) throws IOException {
        Producto p = productos.findById(productoId).orElseThrow();
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=kardex_" + p.getSku() + ".csv");
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        PrintWriter w = resp.getWriter();
        w.write('﻿');
        w.println("Fecha;Tipo;Documento;Lote;Ubicacion;Cantidad;Peso kg;Saldo kg;Usuario;Detalle");
        for (MovimientoKardex m : kardex.findByProductoAndFechaBetweenOrderByIdAsc(p, desde.atStartOfDay(),
                hasta.plusDays(1).atStartOfDay())) {
            w.println(String.join(";", m.getFecha().format(f), m.getTipo().name(), nn(m.getDocumentoRef()),
                    m.getLote().getCodigoLote(), m.getUbicacion() != null ? m.getUbicacion().getCodigo() : "",
                    String.valueOf(m.getCantidad()), m.getPesoKg().toPlainString(), m.getSaldoPesoKg().toPlainString(),
                    nn(m.getUsuario()), nn(m.getDetalle())));
        }
        w.flush();
    }

    private static String nn(String s) {
        return s == null ? "" : s.replace(";", ",");
    }

    @GetMapping("/trazabilidad")
    public String trazabilidad(@RequestParam(required = false) String lote, Model model) {
        if (lote != null && !lote.isBlank()) {
            try {
                Lote l = inventario.buscarLote(lote);
                model.addAttribute("lote", l);
                model.addAttribute("movimientos", kardex.findByLoteOrderByIdAsc(l));
                model.addAttribute("ubicacionesActuales", stocks.findByLoteOrderByIdAsc(l).stream()
                        .filter(s -> s.getCantidad() > 0).toList());
                List<DetallePicking> dp = detallesPicking.findByLote(l);
                model.addAttribute("despachos", dp.stream()
                        .map(t -> t.getOrden().getPedido())
                        .distinct()
                        .map(p -> despachos.findByPedido(p).orElse(null))
                        .filter(Objects::nonNull)
                        .toList());
            } catch (BusinessException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("loteBuscado", lote);
        return "inventario/trazabilidad";
    }

    public static LocalDateTime inicio(LocalDate d) {
        return d.atStartOfDay();
    }
}
