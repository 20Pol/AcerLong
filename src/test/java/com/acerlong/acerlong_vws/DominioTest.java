package com.acerlong.acerlong_vws;

import com.acerlong.acerlong_vws.common.BusinessException;
import com.acerlong.acerlong_vws.maestros.EstadoUbicacion;
import com.acerlong.acerlong_vws.maestros.Producto;
import com.acerlong.acerlong_vws.maestros.Ubicacion;
import com.acerlong.acerlong_vws.maestros.Zona;
import com.acerlong.acerlong_vws.recepcion.EstadoRecepcion;
import com.acerlong.acerlong_vws.recepcion.Lote;
import com.acerlong.acerlong_vws.recepcion.Recepcion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias de las reglas de negocio (sin base de datos). */
class DominioTest {

    private static final BigDecimal TOL = new BigDecimal("0.50");

    private Recepcion recepcion(String guia, String bruto, String tara) {
        Recepcion r = new Recepcion();
        r.setPesoGuiaKg(new BigDecimal(guia));
        r.setPesoBrutoKg(new BigDecimal(bruto));
        r.setTaraKg(new BigDecimal(tara));
        return r;
    }

    @Test
    void conciliaDentroDeTolerancia() {
        Recepcion r = recepcion("42300", "58420", "15980"); // neto 42440 -> +0.331 %
        assertThat(r.conciliar(TOL)).isTrue();
        assertThat(r.getEstado()).isEqualTo(EstadoRecepcion.CONCILIADA);
        assertThat(r.getDiferenciaPct()).isEqualByComparingTo("0.331");
    }

    @Test
    void observaFueraDeTolerancia() {
        Recepcion r = recepcion("42300", "57880", "15980"); // neto 41900 -> -0.946 %
        assertThat(r.conciliar(TOL)).isFalse();
        assertThat(r.getEstado()).isEqualTo(EstadoRecepcion.OBSERVADA);
    }

    private Ubicacion ubicacion() {
        return new Ubicacion(new Zona("Z-A", "Barras", "RACK_CANTILEVER", "BARRAS"), "A-R01-N1-P01",
                new BigDecimal("40000"), 30);
    }

    @Test
    void ubicacionActualizaEstadoSegunOcupacion() {
        Ubicacion u = ubicacion();
        u.ocupar(new BigDecimal("16980"));
        assertThat(u.getEstado()).isEqualTo(EstadoUbicacion.PARCIAL);
        assertThat(u.getOcupacionPct()).isEqualTo(42);
        u.ocupar(new BigDecimal("23020"));
        assertThat(u.getEstado()).isEqualTo(EstadoUbicacion.LLENA);
        u.liberar(new BigDecimal("40000"));
        assertThat(u.getEstado()).isEqualTo(EstadoUbicacion.LIBRE);
    }

    @Test
    void ubicacionRechazaExcesoDeCapacidad() {
        Ubicacion u = ubicacion();
        assertThatThrownBy(() -> u.ocupar(new BigDecimal("40001"))).isInstanceOf(BusinessException.class);
    }

    @Test
    void ubicacionBloqueadaNoAdmiteStock() {
        Ubicacion u = ubicacion();
        u.setEstado(EstadoUbicacion.BLOQUEADA);
        assertThatThrownBy(() -> u.ocupar(BigDecimal.ONE)).isInstanceOf(BusinessException.class);
    }

    @Test
    void zonaSoloAdmiteSuFamilia() {
        Zona z = new Zona("Z-A", "Barras", "RACK_CANTILEVER", "BARRAS");
        Producto barra = new Producto("BC-12-9", "Barra", "BARRAS", BigDecimal.TEN, "PQT", BigDecimal.ONE, "A");
        Producto alambron = new Producto("AL-55", "Alambrón", "ALAMBRON", BigDecimal.TEN, "RLL", BigDecimal.ONE, "B");
        assertThat(z.admite(barra)).isTrue();
        assertThat(z.admite(alambron)).isFalse();
    }

    @Test
    void pesoProporcionalDelLote() {
        Lote l = new Lote();
        l.setCantidad(8);
        l.setPesoKg(new BigDecimal("16980"));
        assertThat(l.pesoDe(3)).isEqualByComparingTo("6367.50");
        assertThat(l.pesoDe(8)).isEqualByComparingTo("16980");
    }
}
