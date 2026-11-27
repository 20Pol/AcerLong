package com.acerlong.acerlong_vws.panel;

import com.acerlong.acerlong_vws.despacho.Despacho;
import com.acerlong.acerlong_vws.inventario.Stock;
import com.acerlong.acerlong_vws.inventario.StockRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class PanelController {

    private final PanelService panel;
    private final StockRepository stocks;

    @GetMapping("/")
    public String inicio() {
        return "redirect:/panel";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/panel")
    public String panel(Model model) {
        List<PanelService.OcupacionZona> zonas = panel.ocupacionPorZona();
        List<Despacho> hoy = panel.despachosDe(LocalDate.now());
        model.addAttribute("stockTn", panel.stockTotalTn());
        model.addAttribute("zonas", zonas);
        model.addAttribute("ocupacion", panel.ocupacionGlobal(zonas));
        model.addAttribute("despachosHoy", hoy);
        model.addAttribute("pedidosHoy", panel.pedidosParaHoy().size());
        model.addAttribute("enPicking", panel.pedidosEnPicking());
        model.addAttribute("exactitud", panel.exactitudInventario());
        model.addAttribute("criticos", panel.stockCritico());
        Map<String, BigDecimal> serie = panel.despachosUltimos7Dias();
        model.addAttribute("serieLabels", new java.util.ArrayList<>(serie.keySet()));
        model.addAttribute("serieValores", new java.util.ArrayList<>(serie.values()));
        return "panel/index";
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("observadas", panel.recepcionesObservadas());
        return "panel/reportes";
    }

    /** Reporte imprimible de despachos del dia. */
    @GetMapping("/reportes/despachos")
    public String reporteDespachos(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                   Model model) {
        LocalDate d = fecha != null ? fecha : LocalDate.now();
        List<Despacho> lista = panel.despachosDe(d);
        model.addAttribute("fecha", d);
        model.addAttribute("despachos", lista);
        model.addAttribute("totalKg", lista.stream().map(Despacho::getPesoTotalKg).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "panel/reporte-despachos";
    }

    @GetMapping("/reportes/stock.csv")
    public void stockCsv(HttpServletResponse resp) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=stock_" + LocalDate.now() + ".csv");
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        PrintWriter w = resp.getWriter();
        w.write('﻿');
        w.println("SKU;Producto;Lote;Fecha produccion;Zona;Ubicacion;Cantidad;Reservada;Peso kg");
        for (Stock s : stocks.findConSaldo()) {
            w.println(String.join(";", s.getLote().getProducto().getSku(), s.getLote().getProducto().getDescripcion().replace(";", ","),
                    s.getLote().getCodigoLote(), String.valueOf(s.getLote().getFechaProduccion()),
                    s.getUbicacion().getZona().getCodigo(), s.getUbicacion().getCodigo(), String.valueOf(s.getCantidad()),
                    String.valueOf(s.getCantidadReservada()), s.getPesoKg().toPlainString()));
        }
        w.flush();
    }
}
