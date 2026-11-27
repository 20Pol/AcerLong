package com.acerlong.acerlong_vws.maestros;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "Ingrese DNI (8) o RUC (11 dígitos)")
    @Column(nullable = false, unique = true, length = 11)
    private String ruc;

    @NotBlank
    @Size(max = 150)
    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @NotBlank
    @Size(max = 200)
    @Column(name = "direccion_entrega", length = 200)
    private String direccionEntrega;

    public Cliente(String ruc, String razonSocial, String direccionEntrega) {
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.direccionEntrega = direccionEntrega;
    }
}
