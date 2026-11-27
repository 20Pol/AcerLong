package com.acerlong.acerlong_vws.config;

import com.acerlong.acerlong_vws.despacho.*;
import com.acerlong.acerlong_vws.inventario.InventarioService;
import com.acerlong.acerlong_vws.inventario.SugerenciaUbicacionService;
import com.acerlong.acerlong_vws.maestros.*;
import com.acerlong.acerlong_vws.recepcion.*;
import com.acerlong.acerlong_vws.seguridad.Rol;
import com.acerlong.acerlong_vws.seguridad.Usuario;
import com.acerlong.acerlong_vws.seguridad.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos de demostracion la primera vez que se inicia la aplicacion (tabla usuario vacia).
 * Se desactiva con acerlong.datos-demo=false.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    public static final String PASSWORD_DEMO = "acerlong123";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ProductoRepository productos;
    private final ZonaRepository zonas;
    private final UbicacionRepository ubicaciones;
    private final ClienteRepository clientes;
    private final TransportistaRepository transportistas;
    private final RecepcionService recepcionService;
    private final InventarioService inventarioService;
    private final SugerenciaUbicacionService sugerencias;
    private final PedidoService pedidoService;
    private final PickingService pickingService;
    private final DespachoService despachoService;

    @Value("${acerlong.datos-demo:true}")
    private boolean datosDemo;

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        crearUsuarios();
        if (!datosDemo) return;
        log.info("Cargando datos de demostración de AcerLong VWS...");
        crearMaestros();
        crearMovimientosDemo();
        log.info("Datos de demostración cargados. Usuario: admin / {}", PASSWORD_DEMO);
    }

    private void crearUsuarios() {
        String pwd = encoder.encode(PASSWORD_DEMO);
        usuarios.saveAll(List.of(
                new Usuario("admin", pwd, "Administrador del sistema", Rol.ADMIN),
                new Usuario("jefe", pwd, "Carlos Medina (Jefe de almacén)", Rol.JEFE),
                new Usuario("jperez", pwd, "Juan Pérez (Recepción)", Rol.RECEPCIONISTA),
                new Usuario("lquispe", pwd, "Luis Quispe (Operador)", Rol.OPERADOR),
                new Usuario("mrojas", pwd, "María Rojas (Despacho)", Rol.DESPACHO),
                new Usuario("controller", pwd, "Ana Flores (Controller)", Rol.CONTROLLER)));
    }

    private void crearMaestros() {
        productos.saveAll(List.of(
                new Producto("BC-38-9", "Barra corrugada G60 3/8\" x 9 m", "BARRAS", new BigDecimal("2105.000"), "PQT", new BigDecimal("80"), "A"),
                new Producto("BC-12-9", "Barra corrugada G60 1/2\" x 9 m", "BARRAS", new BigDecimal("2122.500"), "PQT", new BigDecimal("120"), "A"),
                new Producto("BC-58-9", "Barra corrugada G60 5/8\" x 9 m", "BARRAS", new BigDecimal("2190.000"), "PQT", new BigDecimal("80"), "A"),
                new Producto("BC-1-9", "Barra corrugada G60 1\" x 9 m", "BARRAS", new BigDecimal("2250.000"), "PQT", new BigDecimal("40"), "B"),
                new Producto("AL-55", "Alambrón 5.5 mm (rollo)", "ALAMBRON", new BigDecimal("2000.000"), "RLL", new BigDecimal("30"), "B"),
                new Producto("PA-2-316", "Perfil angular 2\" x 3/16\" x 6 m", "PERFILES", new BigDecimal("1050.000"), "PQT", new BigDecimal("15"), "B"),
                new Producto("PL-14", "Plancha LAC 1/4\" 1.2 x 2.4 m", "PLANCHAS", new BigDecimal("1150.000"), "PQT", new BigDecimal("10"), "C"),
                new Producto("AR-16", "Alambre recocido N.° 16", "CLAVOS_ALAMBRES", new BigDecimal("500.000"), "CJA", new BigDecimal("8"), "C")));

        Zona za = zonas.save(new Zona("Z-A", "Barras corrugadas", "RACK_CANTILEVER", "BARRAS"));
        Zona zb = zonas.save(new Zona("Z-B", "Alambrón", "PISO", "ALAMBRON"));
        Zona zc = zonas.save(new Zona("Z-C", "Perfiles", "RACK_CANTILEVER", "PERFILES"));
        Zona zd = zonas.save(new Zona("Z-D", "Planchas", "PISO", "PLANCHAS"));
        Zona ze = zonas.save(new Zona("Z-E", "Clavos y alambres", "RACK_SELECTIVO", "CLAVOS_ALAMBRES"));
        generar(za, 6, 3, 3, new BigDecimal("40000"), 20);
        generar(zb, 3, 1, 4, new BigDecimal("30000"), 40);
        generar(zc, 3, 2, 3, new BigDecimal("15000"), 50);
        generar(zd, 2, 1, 3, new BigDecimal("20000"), 60);
        generar(ze, 2, 3, 3, new BigDecimal("5000"), 30);

        transportistas.saveAll(List.of(
                new Transportista("20512345671", "Transportes del Sur S.A.C."),
                new Transportista("20498765432", "Logística Andina E.I.R.L."),
                new Transportista("20601122334", "Carga Pesada Misti S.R.L.")));

        clientes.saveAll(List.of(
                new Cliente("20455667781", "Constructora Misti S.A.C.", "Av. Ejército 1200, Yanahuara, Arequipa"),
                new Cliente("20411223344", "Ferretería El Volcán E.I.R.L.", "Calle Mercaderes 410, Cercado, Arequipa"),
                new Cliente("20533445566", "Inmobiliaria Chachani S.A.", "Av. Parra 255, Cercado, Arequipa"),
                new Cliente("20566778899", "Distribuidora Sur Andino S.R.L.", "Parque Industrial Mz. B Lt. 4, Cerro Colorado"),
                new Cliente("20477889900", "Minera Quebrada Honda S.A.", "Km 48 Carretera Arequipa - Yura")));
    }

    private void generar(Zona z, int racks, int niveles, int posiciones, BigDecimal capacidad, int distanciaBase) {
        String pref = z.getCodigo().replace("Z-", "");
        for (int r = 1; r <= racks; r++)
            for (int n = 1; n <= niveles; n++)
                for (int p = 1; p <= posiciones; p++)
                    ubicaciones.save(new Ubicacion(z, String.format("%s-R%02d-N%d-P%02d", pref, r, n, p),
                            capacidad, distanciaBase + r * 8 + p * 2));
    }

    /** Simula recepciones, put-away y un despacho para que el panel tenga datos. */
    private void crearMovimientosDemo() {
        Long transp = transportistas.findAllByOrderByRazonSocialAsc().get(2).getId();
        // Recepcion 1 (cerrada y ubicada)
        Recepcion r1 = arribo(transp, "V3K-842", "31201", new BigDecimal("42300"), 18);
        pesaje(r1.getId(), "58420", "15980");
        lote(r1.getId(), "BC-12-9", 8, "16980", LocalDate.now().minusDays(12));
        lote(r1.getId(), "BC-38-9", 6, "12630", LocalDate.now().minusDays(12));
        lote(r1.getId(), "AL-55", 4, "12830", LocalDate.now().minusDays(11));
        recepcionService.cerrar(r1.getId());
        ubicarTodo(r1.getId());

        // Recepcion 2 (cerrada y ubicada)
        Recepcion r2 = arribo(transp, "VAB-903", "31244", new BigDecimal("38400"), 20);
        pesaje(r2.getId(), "54390", "16050");
        lote(r2.getId(), "BC-12-9", 6, "12735", LocalDate.now().minusDays(5));
        lote(r2.getId(), "BC-58-9", 6, "13140", LocalDate.now().minusDays(5));
        lote(r2.getId(), "PA-2-316", 6, "6300", LocalDate.now().minusDays(4));
        lote(r2.getId(), "AR-16", 12, "6000", LocalDate.now().minusDays(4));
        recepcionService.cerrar(r2.getId());
        ubicarTodo(r2.getId());

        // Recepcion 3 (en patio, pendiente de pesaje)
        arribo(transportistas.findAllByOrderByRazonSocialAsc().get(1).getId(), "V4L-551", "31290", new BigDecimal("40100"), 19);

        // Pedido despachado
        Long cli = clientes.findAllByOrderByRazonSocialAsc().get(0).getId();
        Pedido p1 = pedido("PED-458812", cli);
        pedidoService.agregarLinea(p1.getId(), productos.findBySku("BC-12-9").orElseThrow().getId(), 3);
        OrdenPicking o = pickingService.generar(p1.getId(), "lquispe");
        for (DetallePicking t : o.getTareas()) {
            pickingService.confirmarEscaneo(o.getId(), t.getId(), t.getStock().getUbicacion().getCodigo(),
                    t.getStock().getLote().getCodigoLote());
        }
        DespachoForm df = new DespachoForm();
        df.setTransportistaId(transp);
        df.setPlaca("V3K-842");
        df.setLicenciaConductor("Q40871233");
        df.setMotivo("VENTA");
        df.setPuntoLlegada("Av. Ejército 1200, Yanahuara, Arequipa");
        df.setPesoBalanzaKg(new BigDecimal("6395"));
        despachoService.emitir(p1.getId(), df);

        // Pedido pendiente
        Pedido p2 = pedido("PED-458830", clientes.findAllByOrderByRazonSocialAsc().get(1).getId());
        pedidoService.agregarLinea(p2.getId(), productos.findBySku("BC-38-9").orElseThrow().getId(), 2);
        pedidoService.agregarLinea(p2.getId(), productos.findBySku("AR-16").orElseThrow().getId(), 4);
    }

    private Recepcion arribo(Long transp, String placa, String guia, BigDecimal pesoGuia, int paquetes) {
        RecepcionForm f = new RecepcionForm();
        f.setTransportistaId(transp);
        f.setPlaca(placa);
        f.setConductor("Conductor demo");
        f.setSerieGuia("EG07");
        f.setNumeroGuia(guia);
        f.setPesoGuiaKg(pesoGuia);
        f.setPaquetesGuia(paquetes);
        return recepcionService.registrarArribo(f);
    }

    private void pesaje(Long id, String bruto, String tara) {
        PesajeForm p = new PesajeForm();
        p.setPesoBrutoKg(new BigDecimal(bruto));
        p.setTaraKg(new BigDecimal(tara));
        recepcionService.registrarPesaje(id, p);
    }

    private void lote(Long recepcionId, String sku, int cantidad, String peso, LocalDate fecha) {
        LoteForm f = new LoteForm();
        f.setProductoId(productos.findBySku(sku).orElseThrow().getId());
        f.setCantidad(cantidad);
        f.setPesoKg(new BigDecimal(peso));
        f.setFechaProduccion(fecha);
        recepcionService.agregarLote(recepcionId, f);
    }

    private void ubicarTodo(Long recepcionId) {
        for (Lote l : recepcionService.buscarLotes(recepcionId)) {
            var s = sugerencias.sugerir(l);
            if (!s.isEmpty()) inventarioService.ubicarLote(l.getCodigoLote(), s.get(0).getUbicacion().getCodigo(), null);
        }
    }

    private Pedido pedido(String nro, Long clienteId) {
        PedidoForm f = new PedidoForm();
        f.setNroPedido(nro);
        f.setClienteId(clienteId);
        f.setFechaEntrega(LocalDate.now());
        return pedidoService.crear(f);
    }
}
