package com.solid.ejemplo.service;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;

import java.util.List;

/**
 * Contrato de servicio para las operaciones de negocio relacionadas con la entidad Cliente.
 *
 * Principios SOLID aplicados:
 * - Interface Segregation Principle (ISP): Define únicamente los métodos necesarios para
 *   la gestión de clientes sin forzar a clientes de esta interfaz a depender de operaciones que no usan.
 * - Open/Closed Principle (OCP): Permite extender la funcionalidad o proveer implementaciones
 *   alternativas (ej. ClienteServiceMock, ClienteServiceCachedImpl) sin alterar el código que consume el servicio.
 * - Dependency Inversion Principle (DIP): Los controladores dependen de esta interfaz abstracta,
 *   no de su implementación concreta.
 */
public interface ClienteService {

    /**
     * Obtiene el listado completo de clientes registrados.
     *
     * @return Lista de DTOs con la información de todos los clientes.
     */
    List<ClienteResponseDto> obtenerTodos();

    /**
     * Busca un cliente a partir de su ID único.
     *
     * @param id Identificador del cliente.
     * @return DTO del cliente encontrado.
     * @throws com.solid.ejemplo.exception.ResourceNotFoundException si el cliente no existe.
     */
    ClienteResponseDto obtenerPorId(Long id);

    /**
     * Registra un nuevo cliente validando las reglas de negocio (ej. unicidad de email).
     *
     * @param request Datos del nuevo cliente a registrar.
     * @return DTO del cliente recién persistido con su ID asignado.
     */
    ClienteResponseDto crear(ClienteRequestDto request);

    /**
     * Actualiza la información de un cliente existente.
     *
     * @param id      Identificador del cliente a modificar.
     * @param request Nuevos datos del cliente.
     * @return DTO del cliente con los cambios aplicados.
     */
    ClienteResponseDto actualizar(Long id, ClienteRequestDto request);

    /**
     * Elimina un cliente existente de la base de datos por su ID.
     *
     * @param id Identificador del cliente a remover.
     */
    void eliminar(Long id);
}
