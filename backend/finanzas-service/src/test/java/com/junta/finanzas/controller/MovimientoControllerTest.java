package com.junta.finanzas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.junta.finanzas.model.Movimiento;
import com.junta.finanzas.service.MovimientoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimientoService service;

    @Test
    void listar_devuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new Movimiento(1L, "INGRESO", "Cuota", 50000, "01/12/2026", null)
        ));

        mockMvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].descripcion").value("Cuota"));
    }

    @Test
    void resumen_devuelve200ConTotales() throws Exception {
        when(service.resumen()).thenReturn(Map.of("ingresos", 50000, "gastos", 10000, "saldo", 40000));

        mockMvc.perform(get("/api/movimientos/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(40000));
    }

    @Test
    void crear_validoDevuelve201() throws Exception {
        Movimiento m = new Movimiento(1L, "INGRESO", "Cuota mensual", 25000, "01/12/2026", null);
        when(service.crear(any(Movimiento.class))).thenReturn(m);

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(m)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.monto").value(25000));
    }

    @Test
    void crear_invalidoDevuelve400() throws Exception {
        Movimiento invalido = new Movimiento(null, "", "ab", 0, "", null);

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizar_validoDevuelve200() throws Exception {
        Movimiento m = new Movimiento(1L, "GASTO", "Agua potable", 12000, "01/12/2026", null);
        when(service.actualizar(eq(1L), any(Movimiento.class))).thenReturn(m);

        mockMvc.perform(put("/api/movimientos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(m)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("GASTO"));
    }

    @Test
    void eliminar_devuelve204() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/movimientos/1"))
                .andExpect(status().isNoContent());
    }
}
