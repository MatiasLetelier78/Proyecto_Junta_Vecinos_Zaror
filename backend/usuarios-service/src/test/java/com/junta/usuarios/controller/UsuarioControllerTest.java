package com.junta.usuarios.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.junta.usuarios.dto.ActualizarRequest;
import com.junta.usuarios.dto.LoginRequest;
import com.junta.usuarios.dto.RegistroRequest;
import com.junta.usuarios.dto.UsuarioResponse;
import com.junta.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService service;

    @Test
    void registro_validoDevuelve201() throws Exception {
        UsuarioResponse esperado = new UsuarioResponse(4L, "Carlos", "carlos@junta.cl", "VECINO");
        when(service.registrar(any(RegistroRequest.class))).thenReturn(esperado);

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistroRequest("Carlos", "carlos@junta.cl", "Password123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.rol").value("VECINO"));
    }

    @Test
    void registro_invalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistroRequest("ab", "", "123"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_validoDevuelve200() throws Exception {
        UsuarioResponse esperado = new UsuarioResponse(1L, "Vecino Demo", "vecino@junta.cl", "VECINO");
        when(service.login(any(LoginRequest.class))).thenReturn(esperado);

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("vecino@junta.cl", "Junta1234"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("vecino@junta.cl"));
    }

    @Test
    void login_credencialesInvalidasDevuelve401() throws Exception {
        when(service.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("vecino@junta.cl", "mal"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listar_devuelve200YLista() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new UsuarioResponse(1L, "Vecino", "vecino@junta.cl", "VECINO")
        ));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Vecino"));
    }

    @Test
    void actualizar_validoDevuelve200() throws Exception {
        when(service.actualizar(eq(1L), any(ActualizarRequest.class)))
                .thenReturn(new UsuarioResponse(1L, "Nuevo", "vecino@junta.cl", "VECINO"));

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActualizarRequest("Nuevo"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nuevo"));
    }

    @Test
    void eliminar_devuelve204() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());
    }
}
