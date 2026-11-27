package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.Cliente;
import com.acerlong.acerlong_vws.maestros.ClienteRepository;
import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registro e importacion de pedidos (RF009). */
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProductoRepository productos;
    private final AuditoriaService auditoria;

    public Pedido buscar(Long id) {
        return pedidos.findById(id).orElseThrow(() -> new BusinessException("El pedido no existe"));
    }

    @Transactional
    public Pedido crear(PedidoForm f) {
        String nro = f.getNroPedido().trim().toUpperCase();
        if (pedidos.existsByNroPedido(nro)) throw new BusinessException("Ya existe el pedido " + nro);
        Pedido p = new Pedido();
        p.setNroPedido(nro);
        p.setCliente(clientes.findById(f.getClienteId()).orElseThrow(() -> new BusinessException("Cliente no válido")));
        p.setFechaEntrega(f.getFechaEntrega());
        p.setFechaRegistro(LocalDateTime.now());
        pedidos.save(p);
        auditoria.registrar("CREAR", "pedido", nro);
        return p;
    }

    @Transactional
    public void agregarLinea(Long pedidoId, Long productoId, int cantidad) {
        Pedido p = buscar(pedidoId);
        if (!p.isEditable()) throw new BusinessException("El pedido ya no se puede modificar");
        if (cantidad <= 0) throw new BusinessException("La cantidad debe ser mayor a 0");
        Producto prod = productos.findById(productoId).orElseThrow(() -> new BusinessException("Producto no válido"));
        agregar(p, prod, cantidad);
    }

    private void agregar(Pedido p, Producto prod, int cantidad) {
        for (DetallePedido d : p.getDetalles()) {
            if (d.getProducto().getId().equals(prod.getId())) {
                d.setCantidad(d.getCantidad() + cantidad);
                return;
            }
        }
        DetallePedido d = new DetallePedido();
        d.setPedido(p);
        d.setProducto(prod);
        d.setCantidad(cantidad);
        p.getDetalles().add(d);
    }

    @Transactional
    public void eliminarLinea(Long pedidoId, Long detalleId) {
        Pedido p = buscar(pedidoId);
        if (!p.isEditable()) throw new BusinessException("El pedido ya no se puede modificar");
        p.getDetalles().removeIf(d -> d.getId().equals(detalleId));
    }

    /**
     * Importa pedidos desde CSV exportado del ERP.
     * Formato (con cabecera): nro_pedido;ruc_cliente;sku;cantidad;fecha_entrega(yyyy-MM-dd)
     * Acepta ; o , como separador.
     */
    @Transactional
    public List<String> importarCsv(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) throw new BusinessException("Seleccione un archivo CSV");
        List<String> errores = new ArrayList<>();
        Map<String, Pedido> nuevos = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            int n = 0;
            while ((linea = br.readLine()) != null) {
                n++;
                if (n == 1 || linea.isBlank()) continue;
                String[] c = linea.split("[;,]");
                if (c.length < 5) {
                    errores.add("Línea " + n + ": se esperaban 5 columnas");
                    continue;
                }
                String nro = c[0].trim().toUpperCase();
                if (pedidos.existsByNroPedido(nro)) {
                    errores.add("Línea " + n + ": el pedido " + nro + " ya existe");
                    continue;
                }
                Cliente cli = clientes.findByRuc(c[1].trim()).orElse(null);
                Producto prod = productos.findBySku(c[2].trim().toUpperCase()).orElse(null);
                if (cli == null || prod == null) {
                    errores.add("Línea " + n + ": cliente o SKU no encontrado");
                    continue;
                }
                int cant;
                LocalDate fecha;
                try {
                    cant = Integer.parseInt(c[3].trim());
                    fecha = LocalDate.parse(c[4].trim());
                } catch (Exception e) {
                    errores.add("Línea " + n + ": cantidad o fecha no válida");
                    continue;
                }
                final Cliente cliF = cli;
                final LocalDate fechaF = fecha;
                Pedido p = nuevos.computeIfAbsent(nro, k -> {
                    Pedido x = new Pedido();
                    x.setNroPedido(k);
                    x.setCliente(cliF);
                    x.setFechaEntrega(fechaF);
                    x.setFechaRegistro(LocalDateTime.now());
                    return x;
                });
                agregar(p, prod, cant);
            }
        } catch (IOException e) {
            throw new BusinessException("No se pudo leer el archivo");
        }
        pedidos.saveAll(nuevos.values());
        auditoria.registrar("IMPORTAR", "pedido", nuevos.size() + " pedidos importados, " + errores.size() + " errores");
        errores.add(0, nuevos.size() + " pedido(s) importado(s)");
        return errores;
    }
}
