package com.junta.reservas.repository;

import com.junta.reservas.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioIdOrderByIdDesc(Integer usuarioId);

    List<Reserva> findAllByOrderByIdDesc();

    boolean existsByFechaAndEstado(String fecha, String estado);
}
