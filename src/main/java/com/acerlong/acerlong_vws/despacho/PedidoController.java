package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.ClienteRepository;
import com.acerlong.acerlong_vws.maestros.ProductoRepository;
import com.acerlong.acerlong_vws.seguridad.Rol;
import com.acerlong.acerlong_vws.seguridad.UsuarioRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService service;
    private final PickingService pickingService;
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final OrdenPickingRepository ordenes;
    private final DespachoRepository despachos;
    private final UsuarioRepository usuarios;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("pedidos", pedidos.findTop200ByOrderByIdDesc());
        return "pedido/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        PedidoForm f = new PedidoForm();
        f.setFechaEntrega(LocalDate.now());
        model.addAttribute("form", f);
        model.addAttribute("clientes", clientes.findAllByOrderByRazonSocialAsc());
        return "pedido/form";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") PedidoForm form, BindingResult br, Model model,
                        RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                Pedido p = service.crear(form);
                ra.addFlashAttribute("ok", "Pedido " + p.getNroPedido() + " creado. Agregue los productos.");
                return "redirect:/pedidos/" + p.getId();
            } catch (BusinessException e) {
                br.rejectValue("nroPedido", "dup", e.getMessage());
            }
        }
        model.addAttribute("clientes", clientes.findAllByOrderByRazonSocialAsc());
        return "pedido/form";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Pedido p = service.buscar(id);
        model.addAttribute("p", p);
        model.addAttribute("productos", productos.findAllByOrderBySkuAsc());
        model.addAttribute("ordenes", ordenes.findByPedido(p));
        model.addAttribute("despacho", despachos.findByPedido(p).orElse(null));
        model.addAttribute("operadores", usuarios.findByRolAndActivoTrueOrderByNombres(Rol.OPERADOR));
        return "pedido/detalle";
    }

    @PostMapping("/{id}/lineas")
    public String agregarLinea(@PathVariable Long id, @RequestParam Long productoId, @RequestParam int cantidad,
                               RedirectAttributes ra) {
        try {
            service.agregarLinea(id, productoId, cantidad);
            ra.addFlashAttribute("ok", "Línea agregada");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/lineas/{detalleId}/eliminar")
    public String eliminarLinea(@PathVariable Long id, @PathVariable Long detalleId, RedirectAttributes ra) {
        try {
            service.eliminarLinea(id, detalleId);
            ra.addFlashAttribute("ok", "Línea eliminada");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/picking")
    public String generarPicking(@PathVariable Long id, @RequestParam(required = false) String operador,
                                 RedirectAttributes ra) {
        try {
            OrdenPicking o = pickingService.generar(id, operador);
            ra.addFlashAttribute("ok", "Orden de picking " + o.getNumero() + " generada con "
                    + o.getTareas().size() + " tarea(s)");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @GetMapping("/importar")
    public String importarForm() {
        return "pedido/importar";
    }

    @PostMapping("/importar")
    public String importar(@RequestParam("archivo") MultipartFile archivo, RedirectAttributes ra) {
        try {
            List<String> res = service.importarCsv(archivo);
            ra.addFlashAttribute("ok", res.get(0));
            ra.addFlashAttribute("detalles", res.subList(1, res.size()));
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/importar";
    }
}
