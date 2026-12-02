package com.junta.finanzas.service;

import com.junta.finanzas.model.Movimiento;
import com.junta.finanzas.repository.MovimientoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository repository;

    @InjectMocks
    private MovimientoService service;

    @Test
    void listar_devuelveMovimientosOrdenados() {
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(
                new Movimiento(2L, "GASTO", "Luz sede", 10000, "01/12/2026", null),
                new Movimiento(1L, "INGRESO", "Cuota", 50000, "01/12/2026", null)
        ));

        List<Movimiento> lista = service.listar();

        assertThat(lista).hasSize(2);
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
    void crear_ingresoValidoLimpiaIdYGuarda() {
        Movimiento entrada = new Movimiento(88L, "INGRESO", "Cuota vecinos", 30000, "01/12/2026", null);
        when(repository.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        Movimiento guardado = service.crear(entrada);

        assertThat(guardado.getId()).isNull();
        assertThat(guardado.getTipo()).isEqualTo("INGRESO");
    }

    @Test
    void crear_tipoInvalidoLanza400() {
        Movimiento entrada = new Movimiento(null, "OTRO", "Prueba", 1000, "01/12/2026", null);

        assertThatThrownBy(() -> service.crear(entrada))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        verify(repository, never()).save(any());
    }

    @Test
    void actualizar_actualizaCamposExistentes() {
        Movimiento existente = new Movimiento(1L, "INGRESO", "Cuota", 10000, "01/12/2026", null);
        Movimiento nuevos = new Movimiento(null, "GASTO", "Compra aseo", 15000, "02/12/2026", "uri://foto");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Movimiento res = service.actualizar(1L, nuevos);

        assertThat(res.getTipo()).isEqualTo("GASTO");
        assertThat(res.getDescripcion()).isEqualTo("Compra aseo");
        assertThat(res.getMonto()).isEqualTo(15000);
        assertThat(res.getComprobante()).isEqualTo("uri://foto");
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
    void resumen_calculaIngresosGastosYSaldo() {
        when(repository.findAll()).thenReturn(List.of(
                new Movimiento(1L, "INGRESO", "Cuota 1", 50000, "01/12/2026", null),
                new Movimiento(2L, "INGRESO", "Cuota 2", 20000, "01/12/2026", null),
                new Movimiento(3L, "GASTO", "Agua", 15000, "01/12/2026", null)
        ));

        Map<String, Integer> res = service.resumen();

        assertThat(res.get("ingresos")).isEqualTo(70000);
        assertThat(res.get("gastos")).isEqualTo(15000);
        assertThat(res.get("saldo")).isEqualTo(55000);
    }
}
