package com.acerlong.acerlong_vws.recepcion;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LoteForm {
    @NotNull(message = "Seleccione el producto")
    private Long productoId;

    /** Opcional: si se deja vacio el sistema genera el codigo. */
    @Size(max = 25)
    private String codigoLote;

    @NotNull(message = "Ingrese la cantidad")
    @Min(value = 1, message = "Debe ser mayor a 0")
    private Integer cantidad;

    @NotNull(message = "Ingrese el peso")
    @DecimalMin(value = "1", message = "Debe ser mayor a 0")
    private BigDecimal pesoKg;

    @PastOrPresent(message = "La fecha no puede ser futura")
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    private LocalDate fechaProduccion;
}
