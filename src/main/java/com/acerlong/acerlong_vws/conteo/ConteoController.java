package com.acerlong.acerlong_vws.conteo;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/conteos")
@RequiredArgsConstructor
public class ConteoController {

    private final ConteoService service;
    private final ConteoCiclicoRepository conteos;
    private final ZonaRepository zonas;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("conteos", conteos.findTop50ByOrderByIdDesc());
        model.addAttribute("zonas", zonas.findAllByOrderByCodigoAsc());
        model.addAttribute("criterios", CriterioConteo.values());
        model.addAttribute("hoy", LocalDate.now());
        return "conteo/lista";
    }

    @PostMapping
    public String programar(@RequestParam CriterioConteo criterio, @RequestParam(required = false) Long zonaId,
                            @RequestParam(defaultValue = "10") int cantidad,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            RedirectAttributes ra) {
        try {
            ConteoCiclico c = service.programar(criterio, zonaId, cantidad, fecha);
            ra.addFlashAttribute("ok", "Conteo " + c.getNumero() + " programado");
            return "redirect:/conteos/" + c.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/conteos";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("c", service.buscar(id));
        return "conteo/detalle";
    }

    @PostMapping("/{id}/lineas/{detalleId}")
    public String registrar(@PathVariable Long id, @PathVariable Long detalleId, @RequestParam int cantidadFisica,
                            RedirectAttributes ra) {
        try {
            service.registrarConteo(id, detalleId, cantidadFisica);
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/conteos/" + id;
    }

    @PreAuthorize("hasAnyRole('JEFE','ADMIN')")
    @PostMapping("/{id}/lineas/{detalleId}/aprobar")
    public String aprobar(@PathVariable Long id, @PathVariable Long detalleId, RedirectAttributes ra) {
        try {
            service.aprobarAjuste(id, detalleId);
            ra.addFlashAttribute("ok", "Ajuste aprobado y registrado en el kárdex");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/conteos/" + id;
    }

    @PreAuthorize("hasAnyRole('JEFE','ADMIN')")
    @PostMapping("/{id}/lineas/{detalleId}/rechazar")
    public String rechazar(@PathVariable Long id, @PathVariable Long detalleId, RedirectAttributes ra) {
        try {
            service.rechazarAjuste(id, detalleId);
            ra.addFlashAttribute("ok", "Diferencia rechazada: corresponde reconteo");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/conteos/" + id;
    }

    @PostMapping("/{id}/cerrar")
    public String cerrar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.cerrar(id);
            ra.addFlashAttribute("ok", "Conteo cerrado");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/conteos/" + id;
    }
}
