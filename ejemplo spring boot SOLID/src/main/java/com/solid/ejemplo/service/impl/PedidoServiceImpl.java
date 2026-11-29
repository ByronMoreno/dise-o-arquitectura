package com.solid.ejemplo.service.impl;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.mapper.PedidoMapper;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.model.Pedido;
import com.solid.ejemplo.repository.ClienteRepository;
import com.solid.ejemplo.repository.PedidoRepository;
import com.solid.ejemplo.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación concreta del servicio de negocio para Pedidos.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Orquesta únicamente las reglas de negocio de Pedidos
 *   (existencia del cliente asociado, unicidad de número de pedido, etc.).
 * - Open/Closed Principle (OCP): Se apega al contrato de la interfaz PedidoService.
 * - Liskov Substitution Principle (LSP): Implementa fidedignamente los métodos de PedidoService.
 * - Dependency Inversion Principle (DIP): Inyección de dependencias mediante interfaces abstractas
 *   utilizando campos 'final' y la anotación '@RequiredArgsConstructor' de Lombok.
 */
@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    /**
     * Inyección final del repositorio de pedidos para acceso a datos.
     */
    private final PedidoRepository pedidoRepository;

    /**
     * Inyección final del repositorio de clientes para validar la existencia del cliente asociado.
     */
    private final ClienteRepository clienteRepository;

    /**
     * Inyección final del mapper de pedidos para transformación DTO-Entidad.
     */
    private final PedidoMapper pedidoMapper;

    /**
     * Retorna todos los pedidos en modo solo lectura.
     */
    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDto> obtenerTodos() {
        return pedidoRepository.findAll()
                .stream()
                .map(pedidoMapper::toResponseDto)
                .toList();
    }

    /**
     * Busca un pedido por su identificador.
     */
    @Override
    @Transactional(readOnly = true)
    public PedidoResponseDto obtenerPorId(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        return pedidoMapper.toResponseDto(pedido);
    }

    /**
     * Obtiene todos los pedidos pertenecientes a un cliente dado.
     */
    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDto> obtenerPorCliente(Long clienteId) {
        // Valida que el cliente exista antes de consultar
        if (!clienteRepository.existsById(clienteId)) {
            throw new ResourceNotFoundException("No se pueden consultar pedidos. Cliente no encontrado con id: " + clienteId);
        }

        return pedidoRepository.findByClienteId(clienteId)
                .stream()
                .map(pedidoMapper::toResponseDto)
                .toList();
    }

    /**
     * Registra un nuevo pedido asociándolo a un cliente existente.
     * Reglas de negocio:
     * 1. El cliente debe existir en la base de datos.
     * 2. El número de pedido no debe estar duplicado.
     */
    @Override
    @Transactional
    public PedidoResponseDto crear(PedidoRequestDto request) {
        // Validación 1: Verificar unicidad del número de pedido
        if (pedidoRepository.existsByNumeroPedido(request.getNumeroPedido())) {
            throw new BusinessException("Ya existe un pedido con el número: " + request.getNumeroPedido());
        }

        // Validación 2: Recuperar cliente asociado
        Cliente cliente = buscarClientePorId(request.getClienteId());

        // Mapeo a entidad
        Pedido nuevoPedido = pedidoMapper.toEntity(request, cliente);

        // Guardado en PostgreSQL
        Pedido pedidoGuardado = pedidoRepository.save(nuevoPedido);

        return pedidoMapper.toResponseDto(pedidoGuardado);
    }

    /**
     * Actualiza la información de un pedido existente.
     */
    @Override
    @Transactional
    public PedidoResponseDto actualizar(Long id, PedidoRequestDto request) {
        Pedido pedidoExistente = buscarPedidoPorId(id);

        // Si se cambia el número de pedido, validar que no colisione con otro
        if (!pedidoExistente.getNumeroPedido().equalsIgnoreCase(request.getNumeroPedido())
                && pedidoRepository.existsByNumeroPedido(request.getNumeroPedido())) {
            throw new BusinessException("El número de pedido " + request.getNumeroPedido() + " ya está registrado.");
        }

        // Buscar el cliente (puede ser el mismo o uno reasignado)
        Cliente cliente = buscarClientePorId(request.getClienteId());

        // Actualizar datos
        pedidoMapper.updateEntityFromDto(pedidoExistente, request, cliente);

        Pedido pedidoActualizado = pedidoRepository.save(pedidoExistente);

        return pedidoMapper.toResponseDto(pedidoActualizado);
    }

    /**
     * Elimina un pedido por su ID.
     */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscarPedidoPorId(id);
        pedidoRepository.delete(pedido);
    }

    /**
     * Método auxiliar privado para buscar pedido o lanzar excepción 404.
     */
    private Pedido buscarPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));
    }

    /**
     * Método auxiliar privado para buscar cliente o lanzar excepción 404.
     */
    private Cliente buscarClientePorId(Long clienteId) {
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente asociado no encontrado con el id: " + clienteId));
    }
}
