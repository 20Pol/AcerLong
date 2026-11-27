package com.acerlong.acerlong_vws.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Paso de un flujo de trabajo (para las barras de progreso). */
@Getter
@AllArgsConstructor
public class Paso {
    private final String nombre;
    private final boolean hecho;
}
