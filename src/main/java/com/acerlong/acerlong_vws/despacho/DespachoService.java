package com.acerlong.acerlong_vws.despacho;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.common.SecurityUtils;
import com.acerlong.acerlong_vws.inventario.InventarioService;
import com.acerlong.acerlong_vws.maestros.TransportistaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Despacho y emision de guia de remision (RF012, RF013). */
@Service
@RequiredArgsConstructor
public class DespachoService {

    private final PedidoService pedidoService;
    private final OrdenPickingRepository ordenes;
    private final DespachoRepository despachos;
    private final TransportistaRepository transportistas;
    private final InventarioService inventario;
    private final AuditoriaService auditoria;

    @Value("${acerlong.serie-guia:T001}")
    private String serie;

    @Value("${acerlong.punto-partida:CD Arequipa}")
    private String puntoPartida;

    @Value("${acerlong.tolerancia-peso-pct:0.50}")
    private BigDecimal toleranciaPct;

    public String getPuntoPartida() {
        return puntoPartida;
    }

    public Despacho buscar(Long id) {
        return despachos.findById(id).orElseThrow(() -> new BusinessException("El despacho no existe"));
    }

    @Transactional
    public Despacho emitir(Long pedidoId, DespachoForm f) {
        Pedido pedido = pedidoService.buscar(pedidoId);
        if (pedido.getEstado() != EstadoPedido.LISTO) {
            throw new BusinessException("El pedido debe tener el picking completado");
        }
        if (despachos.findByPedido(pedido).isPresent()) throw new BusinessException("El pedido ya fue despachado");

        String ultimo = despachos.ultimoNumero(serie);
        long siguiente = ultimo == null ? 1 : Long.parseLong(ultimo) + 1;
        String numero = String.format("%08d", siguiente);
        String guia = serie + "-" + numero;

        BigDecimal pesoTotal = BigDecimal.ZERO;
        for (OrdenPicking o : ordenes.findByPedido(pedido)) {
            if (o.getEstado() != EstadoPicking.COMPLETADA) continue;
            for (DetallePicking t : o.getTareas()) {
                pesoTotal = pesoTotal.add(inventario.salidaReservada(t.getStock(), t.getCantidad(), guia));
            }
        }
        Despacho d = new Despacho();
        d.setPedido(pedido);
        d.setTransportista(transportistas.findById(f.getTransportistaId())
                .orElseThrow(() -> new BusinessException("Transportista no válido")));
        d.setPlaca(f.getPlaca().toUpperCase());
        d.setLicenciaConductor(f.getLicenciaConductor().toUpperCase());
        d.setMotivo(f.getMotivo());
        d.setPuntoPartida(puntoPartida);
        d.setPuntoLlegada(f.getPuntoLlegada());
        d.setSerieGre(serie);
        d.setNumeroGre(numero);
        d.setPesoTotalKg(pesoTotal);
        d.setPesoBalanzaKg(f.getPesoBalanzaKg());
        d.setFechaTraslado(LocalDateTime.now());
        d.setUsuario(SecurityUtils.usuarioActual());
        despachos.save(d);
        pedido.setEstado(EstadoPedido.DESPACHADO);
        String obs = "";
        BigDecimal dif = d.getDiferenciaBalanzaPct();
        if (dif != null && dif.abs().compareTo(toleranciaPct) > 0) obs = " (pesaje de salida fuera de tolerancia: " + dif + " %)";
        auditoria.registrar("EMITIR", "guia_remision", guia + " pedido " + pedido.getNroPedido() + " peso " + pesoTotal + obs);
        return d;
    }
}
