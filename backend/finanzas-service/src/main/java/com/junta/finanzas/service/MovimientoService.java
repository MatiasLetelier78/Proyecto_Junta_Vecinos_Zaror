package com.junta.finanzas.service;

import com.junta.finanzas.model.Movimiento;
import com.junta.finanzas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private static final Set<String> TIPOS = Set.of("INGRESO", "GASTO");

    private final MovimientoRepository repository;

    public List<Movimiento> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    public Movimiento obtener(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimiento " + id + " no existe"));
    }

    public Movimiento crear(Movimiento m) {
        validarTipo(m.getTipo());
        m.setId(null);
        return repository.save(m);
    }

    public Movimiento actualizar(Long id, Movimiento datos) {
        validarTipo(datos.getTipo());
        Movimiento existente = obtener(id);
        existente.setTipo(datos.getTipo());
        existente.setDescripcion(datos.getDescripcion());
        existente.setMonto(datos.getMonto());
        existente.setFecha(datos.getFecha());
        existente.setComprobante(datos.getComprobante());
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimiento " + id + " no existe");
        }
        repository.deleteById(id);
    }

    public Map<String, Integer> resumen() {
        int ingresos = 0;
        int gastos = 0;
        for (Movimiento m : repository.findAll()) {
            if ("INGRESO".equals(m.getTipo())) ingresos += m.getMonto();
            else gastos += m.getMonto();
        }
        return Map.of("ingresos", ingresos, "gastos", gastos, "saldo", ingresos - gastos);
    }

    private void validarTipo(String tipo) {
        if (!TIPOS.contains(tipo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido: " + tipo);
        }
    }
}
