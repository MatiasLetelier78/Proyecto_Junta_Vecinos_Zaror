package com.junta.usuarios.config;

import com.junta.usuarios.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, crea las cuentas de prueba si la base de datos está vacía. */
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioService service;

    @Override
    public void run(String... args) {
        service.sembrarDemo();
    }
}
