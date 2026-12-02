package com.junta.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarRequest(
        @NotBlank @Size(min = 3) String nombre
) {}
