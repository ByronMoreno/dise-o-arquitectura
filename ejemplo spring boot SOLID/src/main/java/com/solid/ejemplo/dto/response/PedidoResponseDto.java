package com.solid.ejemplo.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para la respuesta con los datos de un Pedido.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Otorga una representación limpia y aplanada
 *   del Pedido para el consumidor de la API, incluyendo datos contextuales del Cliente
 *   (como su nombre) sin incurrir en recursión infinita JSON al serializar relaciones bidireccionales.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponseDto {

    /**
     * Identificador único del pedido.
     */
    private Long id;

    /**
     * Código alfanumérico identificador del pedido.
     */
    private String numeroPedido;

    /**
     * Fecha de emisión del pedido.
     */
    private LocalDate fecha;

    /**
     * Monto total del pedido.
     */
    private BigDecimal total;

    /**
     * Estado del pedido.
     */
    private String estado;

    /**
     * Identificador del cliente asociado.
     */
    private Long clienteId;

    /**
     * Nombre del cliente asociado (proporciona contexto sin exponer toda la entidad cliente).
     */
    private String clienteNombre;
}
