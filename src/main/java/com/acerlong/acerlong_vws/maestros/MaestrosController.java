package com.acerlong.acerlong_vws.maestros;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/** Mantenimiento de maestros (RF005, RF024). */
@Controller
@RequestMapping("/maestros")
@RequiredArgsConstructor
public class MaestrosController {

    public static final List<String> FAMILIAS = List.of("BARRAS", "ALAMBRON", "PERFILES", "PLANCHAS", "CLAVOS_ALAMBRES");

    private final ProductoRepository productos;
    private final ZonaRepository zonas;
    private final UbicacionRepository ubicaciones;
    private final ClienteRepository clientes;
    private final TransportistaRepository transportistas;
    private final AuditoriaService auditoria;

    // ---------------- Productos ----------------
    @GetMapping("/productos")
    public String productos(@RequestParam(required = false) Long id, Model model) {
        Producto form = id != null ? productos.findById(id).orElseThrow() : new Producto();
        if (id == null) {
            form.setUnidad("PQT");
            form.setClaseAbc("B");
            form.setStockMinimoTn(BigDecimal.ZERO);
        }
        model.addAttribute("producto", form);
        return vistaProductos(model);
    }

    private String vistaProductos(Model model) {
        model.addAttribute("productos", productos.findAllByOrderBySkuAsc());
        model.addAttribute("familias", FAMILIAS);
        return "maestros/productos";
    }

    @PostMapping("/productos")
    public String guardarProducto(@Valid @ModelAttribute("producto") Producto producto, BindingResult br,
                                  Model model, RedirectAttributes ra) {
        if (producto.getId() == null && productos.existsBySku(producto.getSku())) {
            br.rejectValue("sku", "dup", "Ya existe un producto con ese SKU");
        }
        if (br.hasErrors()) return vistaProductos(model);
        productos.save(producto);
        auditoria.registrar("GUARDAR", "producto", producto.getSku());
        ra.addFlashAttribute("ok", "Producto guardado");
        return "redirect:/maestros/productos";
    }

    // ---------------- Zonas ----------------
    @GetMapping("/zonas")
    public String zonas(Model model) {
        model.addAttribute("zona", new Zona());
        return vistaZonas(model);
    }

    private String vistaZonas(Model model) {
        model.addAttribute("zonas", zonas.findAllByOrderByCodigoAsc());
        model.addAttribute("familias", FAMILIAS);
        return "maestros/zonas";
    }

    @PostMapping("/zonas")
    public String guardarZona(@Valid @ModelAttribute("zona") Zona zona, BindingResult br, Model model,
                              RedirectAttributes ra) {
        if (zona.getId() == null && zonas.existsByCodigo(zona.getCodigo())) {
            br.rejectValue("codigo", "dup", "Ya existe una zona con ese código");
        }
        if (br.hasErrors()) return vistaZonas(model);
        if (zona.getFamiliaPermitida() != null && zona.getFamiliaPermitida().isBlank()) zona.setFamiliaPermitida(null);
        zonas.save(zona);
        auditoria.registrar("GUARDAR", "zona", zona.getCodigo());
        ra.addFlashAttribute("ok", "Zona guardada");
        return "redirect:/maestros/zonas";
    }

    // ---------------- Ubicaciones ----------------
    @GetMapping("/ubicaciones")
    public String ubicaciones(@RequestParam(required = false) Long zonaId, Model model) {
        List<Zona> lista = zonas.findAllByOrderByCodigoAsc();
        Zona sel = zonaId != null ? zonas.findById(zonaId).orElse(null) : (lista.isEmpty() ? null : lista.get(0));
        model.addAttribute("zonas", lista);
        model.addAttribute("zonaSel", sel);
        model.addAttribute("ubicaciones", sel == null ? List.of() : ubicaciones.findByZonaOrderByCodigoAsc(sel));
        return "maestros/ubicaciones";
    }

    /** Genera ubicaciones en bloque: racks x niveles x posiciones. */
    @PostMapping("/ubicaciones/generar")
    public String generarUbicaciones(@RequestParam Long zonaId, @RequestParam int racks, @RequestParam int niveles,
                                     @RequestParam int posiciones, @RequestParam BigDecimal capacidadKg,
                                     @RequestParam(defaultValue = "30") int distanciaBaseM, RedirectAttributes ra) {
        Zona z = zonas.findById(zonaId).orElseThrow();
        int creadas = generar(z, racks, niveles, posiciones, capacidadKg, distanciaBaseM);
        auditoria.registrar("GENERAR", "ubicacion", creadas + " ubicaciones en zona " + z.getCodigo());
        ra.addFlashAttribute("ok", creadas + " ubicaciones creadas en " + z.getCodigo());
        return "redirect:/maestros/ubicaciones?zonaId=" + zonaId;
    }

    public int generar(Zona z, int racks, int niveles, int posiciones, BigDecimal capacidadKg, int distanciaBaseM) {
        String pref = z.getCodigo().replace("Z-", "");
        int creadas = 0;
        for (int r = 1; r <= racks; r++) {
            for (int n = 1; n <= niveles; n++) {
                for (int p = 1; p <= posiciones; p++) {
                    String cod = String.format("%s-R%02d-N%d-P%02d", pref, r, n, p);
                    if (ubicaciones.existsByCodigo(cod)) continue;
                    ubicaciones.save(new Ubicacion(z, cod, capacidadKg, distanciaBaseM + r * 8 + p * 2));
                    creadas++;
                }
            }
        }
        return creadas;
    }

    @PostMapping("/ubicaciones/{id}/bloqueo")
    public String bloqueo(@PathVariable Long id, RedirectAttributes ra) {
        Ubicacion u = ubicaciones.findById(id).orElseThrow();
        if (u.isBloqueada()) {
            u.setEstado(EstadoUbicacion.LIBRE);
            u.recalcularEstado();
        } else {
            u.setEstado(EstadoUbicacion.BLOQUEADA);
        }
        ubicaciones.save(u);
        auditoria.registrar("BLOQUEO", "ubicacion", u.getCodigo() + " -> " + u.getEstado());
        ra.addFlashAttribute("ok", "Ubicación " + u.getCodigo() + ": " + u.getEstado());
        return "redirect:/maestros/ubicaciones?zonaId=" + u.getZona().getId();
    }

    @GetMapping("/ubicaciones/etiquetas")
    public String etiquetasUbicacion(@RequestParam Long zonaId, Model model) {
        Zona z = zonas.findById(zonaId).orElseThrow();
        model.addAttribute("titulo", "Etiquetas de ubicación – " + z.getCodigo());
        model.addAttribute("etiquetas", ubicaciones.findByZonaOrderByCodigoAsc(z).stream()
                .map(u -> new Etiqueta(u.getCodigo(), u.getCodigo(), z.getNombre(),
                        "Capacidad " + u.getCapacidadKg() + " kg"))
                .toList());
        return "etiquetas";
    }

    /** Datos que se imprimen en una etiqueta QR. */
    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class Etiqueta {
        private final String qr;
        private final String titulo;
        private final String linea1;
        private final String linea2;
    }

    // ---------------- Clientes ----------------
    @GetMapping("/clientes")
    public String clientes(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("cliente", id != null ? clientes.findById(id).orElseThrow() : new Cliente());
        model.addAttribute("clientes", clientes.findAllByOrderByRazonSocialAsc());
        return "maestros/clientes";
    }

    @PostMapping("/clientes")
    public String guardarCliente(@Valid @ModelAttribute("cliente") Cliente cliente, BindingResult br, Model model,
                                 RedirectAttributes ra) {
        if (cliente.getId() == null && clientes.existsByRuc(cliente.getRuc())) {
            br.rejectValue("ruc", "dup", "Ya existe un cliente con ese RUC/DNI");
        }
        if (br.hasErrors()) {
            model.addAttribute("clientes", clientes.findAllByOrderByRazonSocialAsc());
            return "maestros/clientes";
        }
        clientes.save(cliente);
        auditoria.registrar("GUARDAR", "cliente", cliente.getRuc());
        ra.addFlashAttribute("ok", "Cliente guardado");
        return "redirect:/maestros/clientes";
    }

    // ---------------- Transportistas ----------------
    @GetMapping("/transportistas")
    public String transportistas(Model model) {
        model.addAttribute("transportista", new Transportista());
        model.addAttribute("transportistas", transportistas.findAllByOrderByRazonSocialAsc());
        return "maestros/transportistas";
    }

    @PostMapping("/transportistas")
    public String guardarTransportista(@Valid @ModelAttribute("transportista") Transportista t, BindingResult br,
                                       Model model, RedirectAttributes ra) {
        if (t.getId() == null && transportistas.existsByRuc(t.getRuc())) {
            br.rejectValue("ruc", "dup", "Ya existe un transportista con ese RUC");
        }
        if (br.hasErrors()) {
            model.addAttribute("transportistas", transportistas.findAllByOrderByRazonSocialAsc());
            return "maestros/transportistas";
        }
        transportistas.save(t);
        auditoria.registrar("GUARDAR", "transportista", t.getRuc());
        ra.addFlashAttribute("ok", "Transportista guardado");
        return "redirect:/maestros/transportistas";
    }
}
