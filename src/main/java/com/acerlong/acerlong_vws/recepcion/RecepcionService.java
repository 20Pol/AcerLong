package com.acerlong.acerlong_vws.recepcion;

import com.acerlong.acerlong_vws.auditoria.AuditoriaService;
import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.common.SecurityUtils;
import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.ProductoRepository;
import com.acerlong.acerlong_vws.maestros.TransportistaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Logica del modulo de recepcion (RF001 - RF004). */
@Service
@RequiredArgsConstructor
public class RecepcionService {

    private final RecepcionRepository recepciones;
    private final LoteRepository lotes;
    private final TransportistaRepository transportistas;
    private final ProductoRepository productos;
    private final AuditoriaService auditoria;

    @Value("${acerlong.tolerancia-peso-pct:0.50}")
    private BigDecimal toleranciaPct;

    public BigDecimal getToleranciaPct() {
        return toleranciaPct;
    }

    public Recepcion buscar(Long id) {
        return recepciones.findById(id).orElseThrow(() -> new BusinessException("La recepción no existe"));
    }

    @Transactional(readOnly = true)
    public java.util.List<Lote> buscarLotes(Long recepcionId) {
        return new java.util.ArrayList<>(buscar(recepcionId).getLotes());
    }

    @Transactional
    public Recepcion registrarArribo(RecepcionForm f) {
        Recepcion r = new Recepcion();
        r.setTransportista(transportistas.findById(f.getTransportistaId())
                .orElseThrow(() -> new BusinessException("Transportista no válido")));
        r.setPlaca(f.getPlaca().toUpperCase());
        r.setConductor(f.getConductor());
        r.setSerieGuia(f.getSerieGuia().toUpperCase());
        r.setNumeroGuia(f.getNumeroGuia());
        r.setPesoGuiaKg(f.getPesoGuiaKg());
        r.setPaquetesGuia(f.getPaquetesGuia());
        r.setFechaArribo(LocalDateTime.now());
        r.setRegistradoPor(SecurityUtils.usuarioActual());
        r.setEstado(EstadoRecepcion.EN_PATIO);
        recepciones.save(r);
        r.setNumero(String.format("REC-%d-%05d", LocalDate.now().getYear(), r.getId()));
        auditoria.registrar("CREAR", "recepcion", r.getNumero() + " placa " + r.getPlaca() + " guía " + r.getGuia());
        return r;
    }

    /** Registra el pesaje y concilia contra la guia (RF003). */
    @Transactional
    public Recepcion registrarPesaje(Long id, PesajeForm f) {
        Recepcion r = buscar(id);
        if (r.isCerrada()) throw new BusinessException("La recepción ya está cerrada");
        if (f.getTaraKg().compareTo(f.getPesoBrutoKg()) >= 0) {
            throw new BusinessException("La tara debe ser menor que el peso bruto");
        }
        r.setPesoBrutoKg(f.getPesoBrutoKg());
        r.setTaraKg(f.getTaraKg());
        boolean ok = r.conciliar(toleranciaPct);
        auditoria.registrar("PESAJE", "recepcion", r.getNumero() + " neto " + r.getPesoNetoKg() + " kg, dif "
                + r.getDiferenciaPct() + " % -> " + (ok ? "CONCILIADA" : "OBSERVADA"));
        return r;
    }

    @Transactional
    public void registrarObservacion(Long id, String observacion) {
        Recepcion r = buscar(id);
        if (observacion == null || observacion.isBlank()) throw new BusinessException("Ingrese la observación");
        r.setObservacion(observacion.trim());
        auditoria.registrar("OBSERVACION", "recepcion", r.getNumero() + ": " + observacion);
    }

    /** Registra un lote recibido (RF004). */
    @Transactional
    public Lote agregarLote(Long id, LoteForm f) {
        Recepcion r = buscar(id);
        if (r.isCerrada()) throw new BusinessException("La recepción ya está cerrada");
        Producto p = productos.findById(f.getProductoId()).orElseThrow(() -> new BusinessException("Producto no válido"));
        String codigo = f.getCodigoLote() == null || f.getCodigoLote().isBlank()
                ? generarCodigoLote() : f.getCodigoLote().trim().toUpperCase();
        if (lotes.existsByCodigoLote(codigo)) throw new BusinessException("El código de lote " + codigo + " ya existe");
        Lote l = new Lote();
        l.setRecepcion(r);
        l.setProducto(p);
        l.setCodigoLote(codigo);
        l.setCantidad(f.getCantidad());
        l.setPesoKg(f.getPesoKg());
        l.setFechaProduccion(f.getFechaProduccion() != null ? f.getFechaProduccion() : LocalDate.now());
        l.setEstado(EstadoLote.RECIBIDO);
        r.getLotes().add(l);
        lotes.save(l);
        auditoria.registrar("CREAR", "lote", codigo + " en " + r.getNumero());
        return l;
    }

    @Transactional
    public void eliminarLote(Long recepcionId, Long loteId) {
        Recepcion r = buscar(recepcionId);
        if (r.isCerrada()) throw new BusinessException("La recepción ya está cerrada");
        r.getLotes().removeIf(l -> l.getId().equals(loteId) && l.getEstado() == EstadoLote.RECIBIDO);
    }

    private String generarCodigoLote() {
        String pref = "P" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-";
        long n = lotes.countByCodigoLoteStartingWith(pref) + 1;
        String cod = pref + String.format("%04d", n);
        while (lotes.existsByCodigoLote(cod)) {
            n++;
            cod = pref + String.format("%04d", n);
        }
        return cod;
    }

    /** Cierra la recepcion: exige pesaje, lotes y observacion si hubo diferencia. */
    @Transactional
    public void cerrar(Long id) {
        Recepcion r = buscar(id);
        if (r.getEstado() == EstadoRecepcion.EN_PATIO) throw new BusinessException("Registre primero el pesaje");
        if (r.getLotes().isEmpty()) throw new BusinessException("Registre al menos un lote");
        if (r.getEstado() == EstadoRecepcion.OBSERVADA && (r.getObservacion() == null || r.getObservacion().isBlank())) {
            throw new BusinessException("La recepción está fuera de tolerancia: registre una observación antes de cerrar");
        }
        r.setEstado(EstadoRecepcion.CERRADA);
        r.setFechaCierre(LocalDateTime.now());
        auditoria.registrar("CERRAR", "recepcion", r.getNumero());
    }
}
