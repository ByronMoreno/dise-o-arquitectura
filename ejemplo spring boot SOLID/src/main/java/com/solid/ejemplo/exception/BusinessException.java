package com.solid.ejemplo.exception;

/**
 * Excepción personalizada para violaciones de reglas de negocio (HTTP 400).
 * Ejemplo: Duplicidad de email en clientes o duplicidad de número de pedido.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Encapsula errores ocasionados por incumplimiento
 *   de invariantes de negocio.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
