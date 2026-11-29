package com.solid.ejemplo.exception;

/**
 * Excepción personalizada para recursos no encontrados en la base de datos (HTTP 404).
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Representa específicamente el error
 *   semántico de búsqueda infructuosa de un recurso por su identificador o clave.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
