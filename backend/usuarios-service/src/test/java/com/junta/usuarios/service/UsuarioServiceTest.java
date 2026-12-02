package com.junta.usuarios.service;

import com.junta.usuarios.dto.ActualizarRequest;
import com.junta.usuarios.dto.LoginRequest;
import com.junta.usuarios.dto.RegistroRequest;
import com.junta.usuarios.dto.UsuarioResponse;
import com.junta.usuarios.model.Usuario;
import com.junta.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    @Test
    void registrar_creaVecinoConEmailNormalizadoYClaveHasheada() {
        when(repository.existsByEmail("ana@junta.cl")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UsuarioResponse res = service.registrar(new RegistroRequest("  Ana Perez  ", "  ANA@JUNTA.CL ", "Clave1234"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        Usuario guardado = captor.getValue();

        assertThat(guardado.getNombre()).isEqualTo("Ana Perez");
        assertThat(guardado.getEmail()).isEqualTo("ana@junta.cl");
        assertThat(guardado.getRol()).isEqualTo("VECINO");
        assertThat(guardado.getPasswordHash()).isNotEqualTo("Clave1234");
        assertThat(new BCryptPasswordEncoder().matches("Clave1234", guardado.getPasswordHash())).isTrue();

        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.email()).isEqualTo("ana@junta.cl");
        assertThat(res.rol()).isEqualTo("VECINO");
    }

    @Test
    void registrar_correoDuplicadoLanza409() {
        when(repository.existsByEmail("ana@junta.cl")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ana@junta.cl", "Clave1234")))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(repository, never()).save(any());
    }

    @Test
    void login_credencialesCorrectasDevuelveUsuario() {
        String hash = new BCryptPasswordEncoder().encode("Junta1234");
        Usuario u = new Usuario(1L, "Vecino Demo", "vecino@junta.cl", hash, "VECINO");
        when(repository.findByEmail("vecino@junta.cl")).thenReturn(Optional.of(u));

        UsuarioResponse res = service.login(new LoginRequest(" VECINO@JUNTA.CL ", "Junta1234"));

        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.nombre()).isEqualTo("Vecino Demo");
        assertThat(res.rol()).isEqualTo("VECINO");
    }

    @Test
    void login_claveIncorrectaLanza401() {
        String hash = new BCryptPasswordEncoder().encode("Junta1234");
        Usuario u = new Usuario(1L, "Vecino Demo", "vecino@junta.cl", hash, "VECINO");
        when(repository.findByEmail("vecino@junta.cl")).thenReturn(Optional.of(u));

        assertThatThrownBy(() -> service.login(new LoginRequest("vecino@junta.cl", "OtraClave")))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void login_correoInexistenteLanza401() {
        when(repository.findByEmail("noexiste@junta.cl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("noexiste@junta.cl", "Junta1234")))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void listar_devuelveUsuariosMapeados() {
        when(repository.findAll()).thenReturn(List.of(
                new Usuario(1L, "Uno", "uno@junta.cl", "hash1", "VECINO"),
                new Usuario(2L, "Dos", "dos@junta.cl", "hash2", "SECRETARIA")
        ));

        List<UsuarioResponse> lista = service.listar();

        assertThat(lista).hasSize(2);
        assertThat(lista).extracting(UsuarioResponse::rol).containsExactly("VECINO", "SECRETARIA");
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
    void actualizar_actualizaNombreRecortado() {
        Usuario u = new Usuario(1L, "Viejo", "vecino@junta.cl", "hash", "VECINO");
        when(repository.findById(1L)).thenReturn(Optional.of(u));
        when(repository.save(u)).thenReturn(u);

        UsuarioResponse res = service.actualizar(1L, new ActualizarRequest("  Nuevo Nombre  "));

        assertThat(res.nombre()).isEqualTo("Nuevo Nombre");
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
    void sembrarDemo_creaTresCuentasCuandoEstaVacio() {
        when(repository.count()).thenReturn(0L);

        service.sembrarDemo();

        verify(repository, times(3)).save(any(Usuario.class));
    }

    @Test
    void sembrarDemo_noCreaNadaSiYaHayUsuarios() {
        when(repository.count()).thenReturn(3L);

        service.sembrarDemo();

        verify(repository, never()).save(any());
    }
}
