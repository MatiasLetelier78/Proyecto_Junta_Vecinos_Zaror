package com.junta.finanzas.controller;

import com.junta.finanzas.model.Movimiento;
import com.junta.finanzas.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService service;

    @GetMapping
    public List<Movimiento> listar() {
        return service.listar();
    }

    // GET /api/movimientos/resumen -> {"ingresos":..., "gastos":..., "saldo":...}
    @GetMapping("/resumen")
    public Map<String, Integer> resumen() {
        return service.resumen();
    }

    @GetMapping("/{id}")
    public Movimiento obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movimiento crear(@Valid @RequestBody Movimiento movimiento) {
        return service.crear(movimiento);
    }

    @PutMapping("/{id}")
    public Movimiento actualizar(@PathVariable Long id, @Valid @RequestBody Movimiento movimiento) {
        return service.actualizar(id, movimiento);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
