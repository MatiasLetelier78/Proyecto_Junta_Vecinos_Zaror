package com.junta.reservas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.junta.reservas.model.Reserva;
import com.junta.reservas.service.ReservaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReservaService service;

    private Reserva reservaDemo() {
        return new Reserva(1L, 1, "25/12/2026", "18:00", 20, "Reunion vecinal", true, false, "PENDIENTE");
    }

    @Test
    void listar_devuelve200YLista() throws Exception {
        when(service.listar(null)).thenReturn(List.of(reservaDemo()));

        mockMvc.perform(get("/api/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].motivo").value("Reunion vecinal"));
    }

    @Test
    void ocupada_devuelveJsonOcupada() throws Exception {
        when(service.fechaOcupada("25/12/2026")).thenReturn(true);

        mockMvc.perform(get("/api/reservas/ocupada").param("fecha", "25/12/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ocupada").value(true));
    }

    @Test
    void crear_validaDevuelve201() throws Exception {
        Reserva r = reservaDemo();
        when(service.crear(any(Reserva.class))).thenReturn(r);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void crear_invalidaDevuelve400() throws Exception {
        Reserva invalida = new Reserva(null, null, "", "", 0, "", false, false, "PENDIENTE");

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalida)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cambiarEstado_devuelve200() throws Exception {
        Reserva aprobada = reservaDemo();
        aprobada.setEstado("APROBADA");
        when(service.cambiarEstado(1L, "APROBADA")).thenReturn(aprobada);

        mockMvc.perform(patch("/api/reservas/1/estado").param("valor", "APROBADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }

    @Test
    void eliminar_devuelve204() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/reservas/1"))
                .andExpect(status().isNoContent());
    }
}
