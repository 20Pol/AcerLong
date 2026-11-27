package com.acerlong.acerlong_vws.inventario;

import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.maestros.UbicacionRepository;
import com.acerlong.acerlong_vws.recepcion.Lote;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sugerencia de ubicacion (put-away, RF006). Reglas:
 * 1) zona compatible con la familia, 2) capacidad libre suficiente,
 * 3) consolidar con el mismo producto, 4) clase A cerca de despacho; resto: mejor ajuste.
 */
@Service
@RequiredArgsConstructor
public class SugerenciaUbicacionService {

    private final UbicacionRepository ubicaciones;
    private final StockRepository stocks;

    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class Sugerencia {
        private final Ubicacion ubicacion;
        private final boolean mismoProducto;
        private final String razon;
    }

    public List<Sugerencia> sugerir(Lote lote) {
        Set<Long> conMismoProducto = stocks.findByProducto(lote.getProducto()).stream()
                .map(s -> s.getUbicacion().getId()).collect(Collectors.toSet());
        boolean claseA = "A".equals(lote.getProducto().getClaseAbc());

        Comparator<Ubicacion> orden = Comparator
                .comparing((Ubicacion u) -> conMismoProducto.contains(u.getId()) ? 0 : 1);
        orden = claseA
                ? orden.thenComparingInt(Ubicacion::getDistanciaDespachoM)
                : orden.thenComparing(Ubicacion::getLibreKg).thenComparingInt(Ubicacion::getDistanciaDespachoM);

        return ubicaciones.findDisponibles().stream()
                .filter(u -> u.getZona().admite(lote.getProducto()))
                .filter(u -> u.getLibreKg().compareTo(lote.getPesoKg()) >= 0)
                .sorted(orden)
                .limit(3)
                .map(u -> new Sugerencia(u, conMismoProducto.contains(u.getId()), razon(u, conMismoProducto, claseA)))
                .toList();
    }

    private String razon(Ubicacion u, Set<Long> mismo, boolean claseA) {
        if (mismo.contains(u.getId())) return "Consolida con el mismo producto";
        if (claseA) return "Clase A: cercana a despacho";
        return "Mejor ajuste de capacidad";
    }
}
