package com.acerlong.acerlong_vws.recepcion;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/** Datos del arribo del camion y de la guia del remitente. */
@Data
public class RecepcionForm {
    @NotNull(message = "Seleccione el transportista")
    private Long transportistaId;

    @NotBlank(message = "Ingrese la placa")
    @Pattern(regexp = "[A-Z0-9]{3}-?[A-Z0-9]{3}", message = "Formato de placa no válido (ej. V3K-842)")
    private String placa;

    @Size(max = 100)
    private String conductor;

    @NotBlank(message = "Ingrese la serie de la guía")
    @Size(max = 4)
    private String serieGuia;

    @NotBlank(message = "Ingrese el número de la guía")
    @Pattern(regexp = "\\d{1,10}", message = "Solo dígitos")
    private String numeroGuia;

    @NotNull(message = "Ingrese el peso de la guía")
    @DecimalMin(value = "1", message = "Debe ser mayor a 0")
    private BigDecimal pesoGuiaKg;

    @Min(value = 1, message = "Debe ser mayor a 0")
    private Integer paquetesGuia;
}
