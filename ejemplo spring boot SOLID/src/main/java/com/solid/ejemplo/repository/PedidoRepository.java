package com.solid.ejemplo.repository;

import com.solid.ejemplo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para la entidad 'Pedido'.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Responsable exclusivamente del acceso
 *   y operaciones sobre la tabla 'pedidos' en la base de datos PostgreSQL.
 * - Interface Segregation Principle (ISP): Expone únicamente los métodos pertinentes
 *   a la entidad Pedido sin forzar métodos innecesarios.
 * - Dependency Inversion Principle (DIP): Los servicios de aplicación dependen de esta
 *   abstracción para interactuar con la base de datos.
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Busca y retorna todos los pedidos asociados al ID de un cliente específico.
     *
     * @param clienteId Identificador único del cliente.
     * @return Lista de pedidos pertenecientes al cliente.
     */
    List<Pedido> findByClienteId(Long clienteId);

    /**
     * Verifica si ya existe un pedido registrado con el número de pedido proporcionado.
     *
     * @param numeroPedido Código alfanumérico a validar.
     * @return true si ya existe, false en caso contrario.
     */
    boolean existsByNumeroPedido(String numeroPedido);
}
