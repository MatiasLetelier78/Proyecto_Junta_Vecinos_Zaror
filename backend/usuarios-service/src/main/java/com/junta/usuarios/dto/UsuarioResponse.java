package com.junta.usuarios.dto;

import com.junta.usuarios.model.Usuario;

/** Lo que se devuelve a la app: nunca incluye la clave. */
public record UsuarioResponse(Long id, String nombre, String email, String rol) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
}
