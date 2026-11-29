package com.solid.ejemplo.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Modelo estructurado para las respuestas de error de la API REST.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Encapsula exclusivamente el formato estándar
 *   de respuesta en casos de error HTTP para los clientes de la API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    /**
     * Marca de tiempo cuando ocurrió el error.
     */
    private LocalDateTime timestamp;

    /**
     * Código de estado HTTP (ej. 400, 404, 500).
     */
    private int status;

    /**
     * Nombre textual del error HTTP (ej. Not Found, Bad Request).
     */
    private String error;

    /**
     * Mensaje descriptivo del error o causa raíz.
     */
    private String message;

    /**
     * Ruta o endpoint URI que originó la excepción.
     */
    private String path;

    /**
     * Mapa opcional de errores por campo para validaciones de DTOs.
     */
    private Map<String, String> validaciones;
}
