package com.junta.reservas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Integer usuarioId;

    @NotBlank
    private String fecha;          // dd/MM/yyyy (mismo formato que la app)

    @NotBlank
    private String horaInicio;     // HH:mm

    @Min(1)
    @Max(100)
    private int cantidadPersonas;

    @NotBlank
    private String motivo;

    private boolean usaCocina;

    private boolean requireRecordatorio;

    // PENDIENTE | APROBADA | RECHAZADA
    private String estado = "PENDIENTE";
}
