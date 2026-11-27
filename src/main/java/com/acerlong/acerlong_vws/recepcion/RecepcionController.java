package com.acerlong.acerlong_vws.recepcion;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.MaestrosController.Etiqueta;
import com.acerlong.acerlong_vws.maestros.ProductoRepository;
import com.acerlong.acerlong_vws.maestros.TransportistaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recepciones")
@RequiredArgsConstructor
public class RecepcionController {

    private final RecepcionService service;
    private final RecepcionRepository recepciones;
    private final TransportistaRepository transportistas;
    private final ProductoRepository productos;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("recepciones", recepciones.findTop100ByOrderByIdDesc());
        return "recepcion/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        RecepcionForm f = new RecepcionForm();
        f.setSerieGuia("EG07");
        model.addAttribute("form", f);
        model.addAttribute("transportistas", transportistas.findAllByOrderByRazonSocialAsc());
        return "recepcion/form";
    }

    @PostMapping("/nueva")
    public String crear(@Valid @ModelAttribute("form") RecepcionForm form, BindingResult br, Model model,
                        RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("transportistas", transportistas.findAllByOrderByRazonSocialAsc());
            return "recepcion/form";
        }
        Recepcion r = service.registrarArribo(form);
        ra.addFlashAttribute("ok", "Recepción " + r.getNumero() + " registrada. Registre ahora el pesaje.");
        return "redirect:/recepciones/" + r.getId();
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        prepararDetalle(id, model);
        if (!model.containsAttribute("pesaje")) model.addAttribute("pesaje", new PesajeForm());
        if (!model.containsAttribute("lote")) model.addAttribute("lote", new LoteForm());
        return "recepcion/detalle";
    }

    private void prepararDetalle(Long id, Model model) {
        model.addAttribute("r", service.buscar(id));
        model.addAttribute("tolerancia", service.getToleranciaPct());
        model.addAttribute("productos", productos.findAllByOrderBySkuAsc());
    }

    @PostMapping("/{id}/pesaje")
    public String pesaje(@PathVariable Long id, @Valid @ModelAttribute("pesaje") PesajeForm pesaje, BindingResult br,
                         Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            prepararDetalle(id, model);
            model.addAttribute("lote", new LoteForm());
            return "recepcion/detalle";
        }
        try {
            Recepcion r = service.registrarPesaje(id, pesaje);
            if (r.getEstado() == EstadoRecepcion.CONCILIADA) {
                ra.addFlashAttribute("ok", "Pesaje conciliado: diferencia " + r.getDiferenciaPct() + " % (dentro de tolerancia)");
            } else {
                ra.addFlashAttribute("error", "Diferencia " + r.getDiferenciaPct()
                        + " % fuera de tolerancia. Registre una observación.");
            }
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recepciones/" + id;
    }

    @PostMapping("/{id}/observacion")
    public String observacion(@PathVariable Long id, @RequestParam String observacion, RedirectAttributes ra) {
        try {
            service.registrarObservacion(id, observacion);
            ra.addFlashAttribute("ok", "Observación registrada");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recepciones/" + id;
    }

    @PostMapping("/{id}/lotes")
    public String agregarLote(@PathVariable Long id, @Valid @ModelAttribute("lote") LoteForm lote, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            prepararDetalle(id, model);
            model.addAttribute("pesaje", new PesajeForm());
            return "recepcion/detalle";
        }
        try {
            Lote l = service.agregarLote(id, lote);
            ra.addFlashAttribute("ok", "Lote " + l.getCodigoLote() + " registrado");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recepciones/" + id;
    }

    @PostMapping("/{id}/lotes/{loteId}/eliminar")
    public String eliminarLote(@PathVariable Long id, @PathVariable Long loteId, RedirectAttributes ra) {
        try {
            service.eliminarLote(id, loteId);
            ra.addFlashAttribute("ok", "Lote eliminado");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recepciones/" + id;
    }

    @PostMapping("/{id}/cerrar")
    public String cerrar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.cerrar(id);
            ra.addFlashAttribute("ok", "Recepción cerrada. Los lotes quedan listos para ubicar.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/recepciones/" + id;
    }

    /** Etiquetas QR imprimibles de los lotes de la recepcion. */
    @GetMapping("/{id}/etiquetas")
    public String etiquetas(@PathVariable Long id, Model model) {
        Recepcion r = service.buscar(id);
        model.addAttribute("titulo", "Etiquetas de lotes – " + r.getNumero());
        model.addAttribute("etiquetas", r.getLotes().stream()
                .map(l -> new Etiqueta(l.getCodigoLote(), l.getCodigoLote(), l.getProducto().getDescripcion(),
                        l.getCantidad() + " " + l.getProducto().getUnidad() + " · " + l.getPesoKg() + " kg"))
                .toList());
        return "etiquetas";
    }
}
