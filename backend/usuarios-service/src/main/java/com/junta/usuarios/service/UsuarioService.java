package com.junta.usuarios.service;

import com.junta.usuarios.dto.ActualizarRequest;
import com.junta.usuarios.dto.LoginRequest;
import com.junta.usuarios.dto.RegistroRequest;
import com.junta.usuarios.dto.UsuarioResponse;
import com.junta.usuarios.model.Usuario;
import com.junta.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    public static final String CLAVE_DEMO = "Junta1234";

    private final UsuarioRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /** El registro público solo crea vecinos. */
    public UsuarioResponse registrar(RegistroRequest req) {
        String email = normalizar(req.email());
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        }
        Usuario u = new Usuario(null, req.nombre().trim(), email, encoder.encode(req.clave()), "VECINO");
        return UsuarioResponse.de(repository.save(u));
    }

    public UsuarioResponse login(LoginRequest req) {
        Usuario u = repository.findByEmail(normalizar(req.email()))
                .filter(x -> encoder.matches(req.clave(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));
        return UsuarioResponse.de(u);
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    public UsuarioResponse actualizar(Long id, ActualizarRequest req) {
        Usuario u = buscar(id);
        u.setNombre(req.nombre().trim());
        return UsuarioResponse.de(repository.save(u));
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe");
        }
        repository.deleteById(id);
    }

    /** Crea una cuenta de prueba por perfil si la tabla está vacía (IDs 1, 2 y 3). */
    public void sembrarDemo() {
        if (repository.count() > 0) return;
        crearDemo("Vecino Demo", "vecino@junta.cl", "VECINO");
        crearDemo("Secretaria Demo", "secretaria@junta.cl", "SECRETARIA");
        crearDemo("Tesorero Demo", "tesoreria@junta.cl", "TESORERIA");
    }

    private void crearDemo(String nombre, String email, String rol) {
        repository.save(new Usuario(null, nombre, email, encoder.encode(CLAVE_DEMO), rol));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe"));
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
