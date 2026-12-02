package com.junta.reservas.service;

import com.junta.reservas.model.Reserva;
import com.junta.reservas.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final Set<String> ESTADOS = Set.of("PENDIENTE", "APROBADA", "RECHAZADA");

    private final ReservaRepository repository;

    public List<Reserva> listar(Integer usuarioId) {
        return usuarioId == null
                ? repository.findAllByOrderByIdDesc()
                : repository.findByUsuarioIdOrderByIdDesc(usuarioId);
    }

    public Reserva obtener(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva " + id + " no existe"));
    }

    public Reserva crear(Reserva reserva) {
        reserva.setId(null);              // el id lo genera la BD
        reserva.setEstado("PENDIENTE");   // toda reserva nueva parte pendiente
        return repository.save(reserva);
    }

    public Reserva actualizar(Long id, Reserva datos) {
        Reserva existente = obtener(id);
        existente.setFecha(datos.getFecha());
        existente.setHoraInicio(datos.getHoraInicio());
        existente.setCantidadPersonas(datos.getCantidadPersonas());
        existente.setMotivo(datos.getMotivo());
        existente.setUsaCocina(datos.isUsaCocina());
        existente.setRequireRecordatorio(datos.isRequireRecordatorio());
        return repository.save(existente);
    }

    public Reserva cambiarEstado(Long id, String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido: " + estado);
        }
        Reserva existente = obtener(id);
        // Regla de negocio: no se aprueban dos reservas el mismo día
        if ("APROBADA".equals(estado) && repository.existsByFechaAndEstado(existente.getFecha(), "APROBADA")
                && !"APROBADA".equals(existente.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esa fecha ya tiene una reserva aprobada");
        }
        existente.setEstado(estado);
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva " + id + " no existe");
        }
        repository.deleteById(id);
    }

    public boolean fechaOcupada(String fecha) {
        return repository.existsByFechaAndEstado(fecha, "APROBADA");
    }
}
