package com.acerlong.acerlong_vws.despacho;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class PedidoForm {
    @NotBlank(message = "Ingrese el número de pedido")
    @Size(max = 20)
    private String nroPedido;

    @NotNull(message = "Seleccione el cliente")
    private Long clienteId;

    @NotNull(message = "Ingrese la fecha de entrega")
    @FutureOrPresent(message = "La fecha no puede ser pasada")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaEntrega;
}
