package com.acerlong.acerlong_vws.recepcion;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PesajeForm {
    @NotNull(message = "Ingrese el peso bruto")
    @DecimalMin(value = "1", message = "Debe ser mayor a 0")
    private BigDecimal pesoBrutoKg;

    @NotNull(message = "Ingrese la tara")
    @DecimalMin(value = "1", message = "Debe ser mayor a 0")
    private BigDecimal taraKg;
}
