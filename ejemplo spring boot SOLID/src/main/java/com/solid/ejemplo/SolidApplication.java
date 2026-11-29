package com.solid.ejemplo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de inicio de la aplicación Spring Boot.
 *
 * Configura el escaneo de componentes, auto-configuración y arranque del servidor embebido Tomcat.
 */
@SpringBootApplication
public class SolidApplication {

    public static void main(String[] args) {
        // Punto de entrada que inicializa el contexto de Spring Boot
        SpringApplication.run(SolidApplication.class, args);
    }
}
