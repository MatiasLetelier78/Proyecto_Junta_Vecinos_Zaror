package com.junta.usuarios.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String email;

    // Clave hasheada con BCrypt (nunca se guarda ni se devuelve en texto plano)
    @Column(nullable = false)
    private String passwordHash;

    // VECINO | SECRETARIA | TESORERIA
    @Column(nullable = false)
    private String rol;
}
