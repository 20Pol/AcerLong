package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/picking")
@RequiredArgsConstructor
public class PickingController {

    private final PickingService service;
    private final OrdenPickingRepository ordenes;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("ordenesPendientes", ordenes.findByEstadoInOrderByIdAsc(
                List.of(EstadoPicking.GENERADA, EstadoPicking.EN_CURSO)));
        model.addAttribute("recientes", ordenes.findTop50ByOrderByIdDesc());
        return "picking/lista";
    }

    /** Vista movil: muestra la siguiente tarea y el lector QR. */
    @GetMapping("/{id}")
    public String ejecutar(@PathVariable Long id, Model model) {
        OrdenPicking o = service.buscar(id);
        model.addAttribute("o", o);
        model.addAttribute("tarea", o.getSiguienteTarea());
        return "picking/ejecutar";
    }

    @PostMapping("/{id}/escaneo")
    public String escaneo(@PathVariable Long id, @RequestParam Long tareaId, @RequestParam String qrUbicacion,
                          @RequestParam String qrLote, RedirectAttributes ra) {
        try {
            OrdenPicking o = service.confirmarEscaneo(id, tareaId, qrUbicacion, qrLote);
            ra.addFlashAttribute("ok", o.getEstado() == EstadoPicking.COMPLETADA
                    ? "Picking completado. El pedido está listo para despacho." : "Tarea confirmada");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/picking/" + id;
    }

    @PostMapping("/{id}/faltante")
    public String faltante(@PathVariable Long id, @RequestParam Long tareaId, RedirectAttributes ra) {
        try {
            service.reportarFaltante(id, tareaId);
            ra.addFlashAttribute("ok", "Faltante registrado: se asignó otro lote");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/picking/" + id;
    }
}
