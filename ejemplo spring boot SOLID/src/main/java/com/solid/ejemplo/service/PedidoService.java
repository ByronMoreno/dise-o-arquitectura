package com.solid.ejemplo.service;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;

import java.util.List;

/**
 * Contrato de servicio para las operaciones de negocio relacionadas con la entidad Pedido.
 *
 * Principios SOLID aplicados:
 * - Interface Segregation Principle (ISP): Expone exclusivamente las operaciones
 *   asociadas a la gestión del ciclo de vida de los pedidos.
 * - Open/Closed Principle (OCP): Abierto a extensión mediante nuevas implementaciones
 *   y cerrado a modificaciones destructivas en los consumidores.
 * - Dependency Inversion Principle (DIP): Desacopla a los controladores REST de la implementación concreta.
 */
public interface PedidoService {

    /**
     * Obtiene el listado completo de pedidos registrados en el sistema.
     *
     * @return Lista de DTOs con los pedidos.
     */
    List<PedidoResponseDto> obtenerTodos();

    /**
     * Busca un pedido a partir de su ID único.
     *
     * @param id Identificador único del pedido.
     * @return DTO del pedido recuperado.
     */
    PedidoResponseDto obtenerPorId(Long id);

    /**
     * Obtiene todos los pedidos asociados a un cliente en particular.
     *
     * @param clienteId Identificador del cliente.
     * @return Lista de pedidos pertenecientes al cliente indicado.
     */
    List<PedidoResponseDto> obtenerPorCliente(Long clienteId);

    /**
     * Registra un nuevo pedido verificando la existencia del cliente y la unicidad del número de pedido.
     *
     * @param request Datos del pedido a registrar.
     * @return DTO del pedido creado.
     */
    PedidoResponseDto crear(PedidoRequestDto request);

    /**
     * Actualiza un pedido existente.
     *
     * @param id      Identificador del pedido a actualizar.
     * @param request Nuevos datos del pedido.
     * @return DTO del pedido actualizado.
     */
    PedidoResponseDto actualizar(Long id, PedidoRequestDto request);

    /**
     * Elimina un pedido existente de la base de datos por su ID.
     *
     * @param id Identificador del pedido a eliminar.
     */
    void eliminar(Long id);
}
