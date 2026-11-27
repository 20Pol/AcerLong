package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.recepcion.EstadoLote;
import com.acerlong.acerlong_vws.recepcion.EstadoRecepcion;
import com.acerlong.acerlong_vws.recepcion.Lote;
import com.acerlong.acerlong_vws.recepcion.LoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Put-away (RF006, RF007) y traslados (RF008). */
@Controller
@RequestMapping("/ubicaciones")
@RequiredArgsConstructor
public class UbicacionController {

    private final InventarioService inventario;
    private final SugerenciaUbicacionService sugerencias;
    private final LoteRepository lotes;
    private final StockRepository stocks;

    @GetMapping
    public String porUbicar(Model model) {
        model.addAttribute("lotes", lotes.findByEstadoOrderByIdAsc(EstadoLote.RECIBIDO).stream()
                .filter(l -> l.getRecepcion().getEstado() != EstadoRecepcion.EN_PATIO).toList());
        return "ubicacion/lista";
    }

    @GetMapping("/sugerir")
    public String sugerir(@RequestParam String lote, Model model, RedirectAttributes ra) {
        try {
            Lote l = inventario.buscarLote(lote);
            if (l.getEstado() != EstadoLote.RECIBIDO) {
                throw new BusinessException("El lote " + l.getCodigoLote() + " ya está " + l.getEstado());
            }
            model.addAttribute("lote", l);
            model.addAttribute("sugerencias", sugerencias.sugerir(l));
            return "ubicacion/sugerencias";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/ubicaciones";
        }
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam String lote, @RequestParam String ubicacion,
                            @RequestParam(required = false) String sugerida,
                            @RequestParam(required = false) String motivo, RedirectAttributes ra) {
        try {
            boolean distinta = sugerida != null && !sugerida.isBlank() && !sugerida.equalsIgnoreCase(ubicacion.trim());
            if (distinta && (motivo == null || motivo.isBlank())) {
                throw new BusinessException("Usó una ubicación distinta a la sugerida: indique el motivo");
            }
            Stock s = inventario.ubicarLote(lote, ubicacion, distinta ? motivo : null);
            ra.addFlashAttribute("ok", "Lote " + s.getLote().getCodigoLote() + " ubicado en " + s.getUbicacion().getCodigo());
            return "redirect:/ubicaciones";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/ubicaciones/sugerir?lote=" + lote;
        }
    }

    @GetMapping("/traslado")
    public String trasladoForm(@RequestParam(required = false) String lote, Model model) {
        if (lote != null && !lote.isBlank()) {
            try {
                Lote l = inventario.buscarLote(lote);
                model.addAttribute("lote", l);
                model.addAttribute("stocks", stocks.findByLoteOrderByIdAsc(l).stream().filter(s -> s.getCantidad() > 0).toList());
            } catch (BusinessException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "ubicacion/traslado";
    }

    @PostMapping("/traslado")
    public String trasladar(@RequestParam Long stockId, @RequestParam String destino, @RequestParam int cantidad,
                            @RequestParam String lote, RedirectAttributes ra) {
        try {
            inventario.trasladar(stockId, destino, cantidad);
            ra.addFlashAttribute("ok", "Traslado registrado");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ubicaciones/traslado?lote=" + lote;
    }
}
