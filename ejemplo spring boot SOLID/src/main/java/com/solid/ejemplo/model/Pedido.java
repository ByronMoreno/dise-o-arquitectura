package com.solid.ejemplo.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad JPA que representa la tabla 'pedidos' en la base de datos PostgreSQL.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Modela exclusivamente los datos de un Pedido
 *   y su relación de clave foránea con el Cliente correspondiente.
 */
@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pedido {

    /**
     * Identificador único autoincremental del pedido (Llave primaria).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código o número alfanumérico identificador del pedido (Atributo 1).
     */
    @Column(name = "numero_pedido", nullable = false, unique = true, length = 50)
    private String numeroPedido;

    /**
     * Fecha de emisión o creación del pedido (Atributo 2).
     */
    @Column(nullable = false)
    private LocalDate fecha;

    /**
     * Monto total del pedido monetario con precisión decimal (Atributo 3).
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    /**
     * Estado actual del pedido (ej. PENDIENTE, PAGADO, ENVIADO, CANCELADO) (Atributo 4).
     */
    @Column(nullable = false, length = 30)
    private String estado;

    /**
     * Relación N a 1: Múltiples Pedidos pertenecen a un único Cliente.
     * FetchType.LAZY retrasa la carga de datos del cliente hasta que sea explícitamente requerida.
     * JoinColumn especifica la columna de clave foránea 'cliente_id' en la tabla 'pedidos'.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
}
