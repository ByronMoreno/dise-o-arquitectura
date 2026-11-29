package com.solid.ejemplo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO (Data Transfer Object) para la solicitud de creación y actualización de un Cliente.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Su única responsabilidad es encapsular y validar
 *   los datos recibidos desde el cliente HTTP en el cuerpo de la petición (Request Body),
 *   evitando exponer directamente la entidad de base de datos 'Cliente'.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteRequestDto {

    /**
     * Nombre completo del cliente, obligatorio.
     */
    @NotBlank(message = "El nombre del cliente no puede estar vacío")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    /**
     * Correo electrónico del cliente, obligatorio y con formato válido.
     */
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser una dirección de correo válida")
    private String email;

    /**
     * Número de teléfono de contacto.
     */
    @Size(max = 20, message = "El teléfono no debe exceder 20 caracteres")
    private String telefono;

    /**
     * Dirección física del cliente.
     */
    @Size(max = 200, message = "La dirección no debe exceder 200 caracteres")
    private String direccion;
}
