package com.acerlong.acerlong_vws.panel;

import lombok.Getter;
import lombok.Setter;

/** Contadores de tareas pendientes que se muestran en la barra superior y en el menu. */
@Getter
@Setter
public class Pendientes {
    private long camionesEnPatio;
    private long recepcionesPorCerrar;
    private long lotesPorUbicar;
    private long pedidosSinPicking;
    private long pickingAbiertos;
    private long pedidosPorDespachar;
    private long ajustesPorAprobar;
    private long conteosAbiertos;

    public long getRecepcion() {
        return camionesEnPatio + recepcionesPorCerrar;
    }

    public long getTotal() {
        return camionesEnPatio + recepcionesPorCerrar + lotesPorUbicar + pedidosSinPicking + pickingAbiertos
                + pedidosPorDespachar + ajustesPorAprobar + conteosAbiertos;
    }
}
