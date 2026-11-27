package com.acerlong.acerlong_vws.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Num {
    private Num() {
    }

    public static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public static BigDecimal kg(BigDecimal v) {
        return nz(v).setScale(2, RoundingMode.HALF_UP);
    }
}
