package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.TransportistaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/despachos")
@RequiredArgsConstructor
public class DespachoController {

    private final DespachoService service;
    private final PedidoService pedidoService;
    private final DespachoRepository despachos;
    private final PedidoRepository pedidos;
    private final OrdenPickingRepository ordenes;
    private final TransportistaRepository transportistas;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("listos", pedidos.findByEstadoOrderByFechaEntregaAsc(EstadoPedido.LISTO));
        model.addAttribute("despachos", despachos.findTop100ByOrderByIdDesc());
        return "despacho/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam Long pedidoId, Model model) {
        Pedido p = pedidoService.buscar(pedidoId);
        DespachoForm f = new DespachoForm();
        f.setPuntoLlegada(p.getCliente().getDireccionEntrega());
        model.addAttribute("form", f);
        prepararForm(p, model);
        return "despacho/form";
    }

    private void prepararForm(Pedido p, Model model) {
        model.addAttribute("p", p);
        model.addAttribute("ordenes", ordenes.findByPedido(p));
        model.addAttribute("transportistas", transportistas.findAllByOrderByRazonSocialAsc());
        model.addAttribute("puntoPartida", service.getPuntoPartida());
    }

    @PostMapping("/nuevo")
    public String emitir(@RequestParam Long pedidoId, @Valid @ModelAttribute("form") DespachoForm form,
                         BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            prepararForm(pedidoService.buscar(pedidoId), model);
            return "despacho/form";
        }
        try {
            Despacho d = service.emitir(pedidoId, form);
            ra.addFlashAttribute("ok", "Guía de remisión " + d.getGuia() + " emitida");
            return "redirect:/despachos/" + d.getId() + "/guia";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/despachos/nuevo?pedidoId=" + pedidoId;
        }
    }

    /** Guia de remision imprimible (el navegador la guarda como PDF). */
    @GetMapping("/{id}/guia")
    public String guia(@PathVariable Long id, Model model) {
        Despacho d = service.buscar(id);
        model.addAttribute("d", d);
        model.addAttribute("ordenes", ordenes.findByPedido(d.getPedido()));
        return "despacho/guia";
    }
}
