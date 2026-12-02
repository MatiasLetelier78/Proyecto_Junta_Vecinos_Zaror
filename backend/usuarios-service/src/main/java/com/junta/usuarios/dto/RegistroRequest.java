package com.junta.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank @Size(min = 3) String nombre,
        @NotBlank String email,
        @NotBlank @Size(min = 8) String clave
) {}
