package com.junta.reservas.service;

import com.junta.reservas.model.Reserva;
import com.junta.reservas.repository.ReservaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository repository;

    @InjectMocks
    private ReservaService service;

    private Reserva reservaBase() {
        return new Reserva(1L, 1, "25/12/2026", "18:00", 20, "Reunion vecinal", true, false, "PENDIENTE");
    }

    @Test
    void listar_sinUsuarioDevuelveTodas() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(reservaBase()));

        List<Reserva> res = service.listar(null);

        assertThat(res).hasSize(1);
        verify(repository).findAllByOrderByIdDesc();
    }

    @Test
    void listar_conUsuarioFiltraPorUsuario() {
        when(repository.findByUsuarioIdOrderByIdDesc(1)).thenReturn(List.of(reservaBase()));

        List<Reserva> res = service.listar(1);

        assertThat(res).hasSize(1);
        verify(repository).findByUsuarioIdOrderByIdDesc(1);
    }

    @Test
    void obtener_inexistenteLanza404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void crear_fuerzaIdNuloYEstadoPendiente() {
        Reserva entrada = new Reserva(55L, 1, "25/12/2026", "18:00", 15, "Cumple", false, true, "APROBADA");
        when(repository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva guardada = service.crear(entrada);

        assertThat(guardada.getId()).isNull();
        assertThat(guardada.getEstado()).isEqualTo("PENDIENTE");
    }

    @Test
    void actualizar_modificaCamposExistentes() {
        Reserva existente = reservaBase();
        Reserva nuevos = new Reserva(null, 1, "26/12/2026", "20:00", 30, "Bingo", false, true, "PENDIENTE");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Reserva res = service.actualizar(1L, nuevos);

        assertThat(res.getFecha()).isEqualTo("26/12/2026");
        assertThat(res.getHoraInicio()).isEqualTo("20:00");
        assertThat(res.getCantidadPersonas()).isEqualTo(30);
        assertThat(res.getMotivo()).isEqualTo("Bingo");
    }

    @Test
    void cambiarEstado_apruebaCuandoFechaEstaLibre() {
        Reserva existente = reservaBase();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByFechaAndEstado("25/12/2026", "APROBADA")).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        Reserva res = service.cambiarEstado(1L, "APROBADA");

        assertThat(res.getEstado()).isEqualTo("APROBADA");
    }

    @Test
    void cambiarEstado_lanza409SiFechaYaTieneReservaAprobada() {
        Reserva existente = reservaBase();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByFechaAndEstado("25/12/2026", "APROBADA")).thenReturn(true);

        assertThatThrownBy(() -> service.cambiarEstado(1L, "APROBADA"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(repository, never()).save(any());
    }

    @Test
    void cambiarEstado_estadoInvalidoLanza400() {
        assertThatThrownBy(() -> service.cambiarEstado(1L, "OTRO"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void eliminar_eliminaCuandoExiste() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminar(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_inexistenteLanza404() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.eliminar(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void fechaOcupada_devuelveResultadoDelRepositorio() {
        when(repository.existsByFechaAndEstado("25/12/2026", "APROBADA")).thenReturn(true);

        assertThat(service.fechaOcupada("25/12/2026")).isTrue();
    }
}
