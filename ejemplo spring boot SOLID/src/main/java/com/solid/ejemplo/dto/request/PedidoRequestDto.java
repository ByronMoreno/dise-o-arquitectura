package com.solid.ejemplo.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para la solicitud de creación y actualización de un Pedido.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Transporta y valida los datos de entrada
 *   para operaciones sobre pedidos, asegurando que los valores requeridos (total, estado, clienteId)
 *   cumplan las restricciones del negocio antes de procesarse.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoRequestDto {

    /**
     * Número o código de identificación único para el pedido.
     */
    @NotBlank(message = "El número de pedido es obligatorio")
    @Size(max = 50, message = "El número de pedido no debe exceder 50 caracteres")
    private String numeroPedido;

    /**
     * Fecha de creación del pedido.
     */
    @NotNull(message = "La fecha del pedido es obligatoria")
    private LocalDate fecha;

    /**
     * Monto total monetario del pedido, debe ser positivo.
     */
    @NotNull(message = "El monto total es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto total debe ser mayor a 0")
    private BigDecimal total;

    /**
     * Estado del pedido (ej. PENDIENTE, EN_PROCESO, COMPLETADO, CANCELADO).
     */
    @NotBlank(message = "El estado del pedido es obligatorio")
    @Size(max = 30, message = "El estado no debe exceder 30 caracteres")
    private String estado;

    /**
     * Identificador del Cliente al cual pertenece este pedido (Clave foránea en la solicitud).
     */
    @NotNull(message = "El id del cliente es obligatorio")
    @Positive(message = "El id del cliente debe ser un número positivo")
    private Long clienteId;
}
