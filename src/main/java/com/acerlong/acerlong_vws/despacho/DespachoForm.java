package com.acerlong.acerlong_vws.despacho;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DespachoForm {
    @NotNull(message = "Seleccione el transportista")
    private Long transportistaId;

    @NotBlank(message = "Ingrese la placa")
    @Pattern(regexp = "[A-Z0-9]{3}-?[A-Z0-9]{3}", message = "Formato de placa no válido (ej. V3K-842)")
    private String placa;

    @NotBlank(message = "Ingrese la licencia del conductor")
    @Size(max = 15)
    private String licenciaConductor;

    @NotBlank
    private String motivo = "VENTA";

    @NotBlank(message = "Ingrese el punto de llegada")
    @Size(max = 200)
    private String puntoLlegada;

    /** Peso del camion cargado menos tara (opcional) */
    @DecimalMin(value = "0", message = "No puede ser negativo")
    private BigDecimal pesoBalanzaKg;
}
