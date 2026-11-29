package com.solid.ejemplo.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa la tabla 'clientes' en la base de datos PostgreSQL.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Esta clase representa únicamente el modelo de datos
 *   de un Cliente en la capa de persistencia y su mapeo relacional. No contiene lógica de negocio
 *   ni lógica de presentación.
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    /**
     * Identificador único autoincremental de la entidad (Llave primaria).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre completo del cliente (Atributo 1).
     */
    @Column(nullable = false, length = 100)
    private String nombre;

    /**
     * Correo electrónico único del cliente (Atributo 2).
     */
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /**
     * Número de teléfono de contacto (Atributo 3).
     */
    @Column(length = 20)
    private String telefono;

    /**
     * Dirección física o domicilio del cliente (Atributo 4).
     */
    @Column(length = 200)
    private String direccion;

    /**
     * Relación 1 a N: Un Cliente puede tener múltiples Pedidos.
     * mappedBy indica el campo en la entidad 'Pedido' que es dueño de la relación.
     * cascade = CascadeType.ALL propaga operaciones (persist, remove, etc.) a los pedidos asociados.
     * orphanRemoval = true elimina pedidos que se desasocien del cliente.
     */
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Pedido> pedidos = new ArrayList<>();
}
