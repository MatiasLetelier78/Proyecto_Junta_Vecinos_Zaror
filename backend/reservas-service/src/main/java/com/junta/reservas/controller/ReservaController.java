package com.junta.reservas.controller;

import com.junta.reservas.model.Reserva;
import com.junta.reservas.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService service;

    // GET /api/reservas            -> todas
    // GET /api/reservas?usuarioId=3 -> las de un vecino
    @GetMapping
    public List<Reserva> listar(@RequestParam(required = false) Integer usuarioId) {
        return service.listar(usuarioId);
    }

    // GET /api/reservas/ocupada?fecha=25/12/2026 -> {"ocupada": true|false}
    @GetMapping("/ocupada")
    public Map<String, Boolean> ocupada(@RequestParam String fecha) {
        return Map.of("ocupada", service.fechaOcupada(fecha));
    }

    @GetMapping("/{id}")
    public Reserva obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva crear(@Valid @RequestBody Reserva reserva) {
        return service.crear(reserva);
    }

    @PutMapping("/{id}")
    public Reserva actualizar(@PathVariable Long id, @Valid @RequestBody Reserva reserva) {
        return service.actualizar(id, reserva);
    }

    // PATCH /api/reservas/5/estado?valor=APROBADA
    @PatchMapping("/{id}/estado")
    public Reserva cambiarEstado(@PathVariable Long id, @RequestParam String valor) {
        return service.cambiarEstado(id, valor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
