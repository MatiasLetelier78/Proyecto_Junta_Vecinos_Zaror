package com.junta.finanzas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movimientos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // INGRESO | GASTO
    @NotBlank
    private String tipo;

    @NotBlank
    @Size(min = 3)
    private String descripcion;

    @Min(1)
    private int monto;

    @NotBlank
    private String fecha;          // dd/MM/yyyy

    @Column(length = 1000)
    private String comprobante;    // URI de la foto de la boleta (opcional)
}
