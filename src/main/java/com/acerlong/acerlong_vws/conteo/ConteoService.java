package com.acerlong.acerlong_vws.conteo;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.common.SecurityUtils;
import com.acerlong.acerlong_vws.inventario.InventarioService;
import com.acerlong.acerlong_vws.inventario.Stock;
import com.acerlong.acerlong_vws.inventario.StockRepository;
import com.acerlong.acerlong_vws.maestros.Zona;
import com.acerlong.acerlong_vws.maestros.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Conteos ciclicos y aprobacion de ajustes (RF016, RF017). */
@Service
@RequiredArgsConstructor
public class ConteoService {

    private final ConteoCiclicoRepository conteos;
    private final StockRepository stocks;
    private final ZonaRepository zonas;
    private final InventarioService inventario;
    private final AuditoriaService auditoria;

    public ConteoCiclico buscar(Long id) {
        return conteos.findById(id).orElseThrow(() -> new BusinessException("El conteo no existe"));
    }

    @Transactional
    public ConteoCiclico programar(CriterioConteo criterio, Long zonaId, int cantidadAleatoria, LocalDate fecha) {
        List<Stock> base;
        Zona zona = null;
        switch (criterio) {
            case CLASE_A -> base = stocks.findConSaldoClaseA();
            case ZONA -> {
                if (zonaId == null) throw new BusinessException("Seleccione la zona");
                zona = zonas.findById(zonaId).orElseThrow();
                base = stocks.findConSaldoPorZona(zona);
            }
            default -> {
                base = new ArrayList<>(stocks.findConSaldo());
                Collections.shuffle(base);
                base = base.subList(0, Math.min(Math.max(cantidadAleatoria, 1), base.size()));
            }
        }
        if (base.isEmpty()) throw new BusinessException("No hay stock que contar con ese criterio");
        ConteoCiclico c = new ConteoCiclico();
        c.setCriterio(criterio);
        c.setZona(zona);
        c.setFechaProgramada(fecha != null ? fecha : LocalDate.now());
        c.setResponsable(SecurityUtils.usuarioActual());
        for (Stock s : base) {
            DetalleConteo d = new DetalleConteo();
            d.setConteo(c);
            d.setStock(s);
            d.setCantidadSistema(s.getCantidad());
            c.getDetalles().add(d);
        }
        conteos.save(c);
        c.setNumero(String.format("CC-%d-%04d", LocalDate.now().getYear(), c.getId()));
        auditoria.registrar("CREAR", "conteo_ciclico", c.getNumero() + " " + criterio + " con " + base.size() + " ubicaciones");
        return c;
    }

    @Transactional
    public void registrarConteo(Long conteoId, Long detalleId, int cantidadFisica) {
        ConteoCiclico c = buscar(conteoId);
        if (c.getEstado() == EstadoConteo.CERRADO) throw new BusinessException("El conteo está cerrado");
        if (cantidadFisica < 0) throw new BusinessException("La cantidad no puede ser negativa");
        DetalleConteo d = detalle(c, detalleId);
        if (d.getEstado() == EstadoDetalleConteo.AJUSTADO) throw new BusinessException("Esta línea ya fue ajustada");
        d.setCantidadFisica(cantidadFisica);
        d.setContadoPor(SecurityUtils.usuarioActual());
        d.setEstado(d.getDiferencia() == 0 ? EstadoDetalleConteo.OK : EstadoDetalleConteo.DIFERENCIA);
        c.setEstado(EstadoConteo.EN_CURSO);
    }

    /** Solo el jefe de almacen aprueba (se valida en SecurityConfig y en el controlador). */
    @Transactional
    public void aprobarAjuste(Long conteoId, Long detalleId) {
        ConteoCiclico c = buscar(conteoId);
        DetalleConteo d = detalle(c, detalleId);
        if (d.getEstado() != EstadoDetalleConteo.DIFERENCIA) throw new BusinessException("La línea no tiene diferencia por aprobar");
        inventario.ajustar(d.getStock(), d.getCantidadFisica(), c.getNumero());
        d.setEstado(EstadoDetalleConteo.AJUSTADO);
        d.setAprobadoPor(SecurityUtils.usuarioActual());
        auditoria.registrar("AJUSTE", "stock", c.getNumero() + " " + d.getStock().getUbicacion().getCodigo() + " lote "
                + d.getStock().getLote().getCodigoLote() + ": " + d.getCantidadSistema() + " -> " + d.getCantidadFisica());
    }

    @Transactional
    public void rechazarAjuste(Long conteoId, Long detalleId) {
        ConteoCiclico c = buscar(conteoId);
        DetalleConteo d = detalle(c, detalleId);
        if (d.getEstado() != EstadoDetalleConteo.DIFERENCIA) throw new BusinessException("La línea no tiene diferencia por revisar");
        d.setEstado(EstadoDetalleConteo.RECHAZADO);
        d.setAprobadoPor(SecurityUtils.usuarioActual());
        auditoria.registrar("RECHAZO", "conteo_ciclico", c.getNumero() + " línea " + detalleId + " (reconteo solicitado)");
    }

    @Transactional
    public void cerrar(Long conteoId) {
        ConteoCiclico c = buscar(conteoId);
        if (c.getDetalles().stream().anyMatch(d -> d.getCantidadFisica() == null)) {
            throw new BusinessException("Hay ubicaciones sin contar");
        }
        if (c.getDetalles().stream().anyMatch(d -> d.getEstado() == EstadoDetalleConteo.DIFERENCIA)) {
            throw new BusinessException("Hay diferencias pendientes de aprobación");
        }
        c.setEstado(EstadoConteo.CERRADO);
        auditoria.registrar("CERRAR", "conteo_ciclico", c.getNumero() + " exactitud " + String.format("%.1f", c.getExactitudPct()) + " %");
    }

    private DetalleConteo detalle(ConteoCiclico c, Long detalleId) {
        return c.getDetalles().stream().filter(x -> x.getId().equals(detalleId)).findFirst()
                .orElseThrow(() -> new BusinessException("Línea no encontrada"));
    }
}
