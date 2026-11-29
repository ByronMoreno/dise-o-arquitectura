package com.solid.ejemplo.dto.response;

import lombok.*;

/**
 * DTO (Data Transfer Object) para la respuesta con los datos de un Cliente.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Encapsula únicamente la información que debe
 *   ser retornada al cliente HTTP en las respuestas, ocultando detalles internos
 *   de persistencia (como proxies de Hibernate o relaciones ciclicas).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponseDto {

    /**
     * Identificador único asignado al cliente.
     */
    private Long id;

    /**
     * Nombre del cliente.
     */
    private String nombre;

    /**
     * Correo electrónico del cliente.
     */
    private String email;

    /**
     * Teléfono de contacto.
     */
    private String telefono;

    /**
     * Dirección registrada del cliente.
     */
    private String direccion;
}
