package com.solid.ejemplo.service.impl;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.mapper.ClienteMapper;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.repository.ClienteRepository;
import com.solid.ejemplo.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación concreta del servicio de negocio para Clientes.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Orquesta únicamente las reglas de negocio de Clientes
 *   (validación de unicidad de email, coordinación con el repositorio y el mapper).
 * - Open/Closed Principle (OCP): Implementa la interfaz ClienteService sin modificar su contrato.
 * - Liskov Substitution Principle (LSP): Esta clase puede sustituir a ClienteService en cualquier lugar
 *   donde se requiera dicha abstracción sin alterar el comportamiento esperado del sistema.
 * - Dependency Inversion Principle (DIP): Se inyectan dependencias mediante la abstracción del repositorio
 *   y mapper utilizando campos 'final' y la anotación '@RequiredArgsConstructor' de Lombok.
 */
@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    /**
     * Inyección de dependencia de ClienteRepository declarada como 'final'.
     * Lombok (@RequiredArgsConstructor) genera el constructor para la inyección por constructor recomendada por Spring.
     */
    private final ClienteRepository clienteRepository;

    /**
     * Inyección de dependencia de ClienteMapper declarada como 'final'.
     */
    private final ClienteMapper clienteMapper;

    /**
     * Consulta y retorna todos los clientes en modo de solo lectura para optimizar rendimiento de JPA.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDto> obtenerTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponseDto)
                .toList();
    }

    /**
     * Obtiene un cliente por su identificador único.
     * Si no se encuentra, arroja ResourceNotFoundException.
     */
    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDto obtenerPorId(Long id) {
        Cliente cliente = buscarEntidadPorId(id);
        return clienteMapper.toResponseDto(cliente);
    }

    /**
     * Registra un nuevo cliente aplicando validación de regla de negocio:
     * El email no puede estar previamente registrado.
     */
    @Override
    @Transactional
    public ClienteResponseDto crear(ClienteRequestDto request) {
        // Regla de negocio: Verificar unicidad del email
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Ya existe un cliente registrado con el correo: " + request.getEmail());
        }

        // Mapeo de DTO a Entidad
        Cliente nuevoCliente = clienteMapper.toEntity(request);

        // Persistencia en base de datos PostgreSQL
        Cliente clienteGuardado = clienteRepository.save(nuevoCliente);

        // Retorno de respuesta DTO
        return clienteMapper.toResponseDto(clienteGuardado);
    }

    /**
     * Actualiza la información de un cliente existente.
     * Si el email cambia, verifica que no colisione con el de otro cliente.
     */
    @Override
    @Transactional
    public ClienteResponseDto actualizar(Long id, ClienteRequestDto request) {
        Cliente clienteExistente = buscarEntidadPorId(id);

        // Si el correo fue modificado, validar que el nuevo correo no esté en uso por otro registro
        if (!clienteExistente.getEmail().equalsIgnoreCase(request.getEmail())
                && clienteRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El correo " + request.getEmail() + " ya está en uso por otro cliente.");
        }

        // Actualizar valores en la entidad existente
        clienteMapper.updateEntityFromDto(clienteExistente, request);

        // Guardar cambios (dirty checking de JPA o save explícito)
        Cliente clienteActualizado = clienteRepository.save(clienteExistente);

        return clienteMapper.toResponseDto(clienteActualizado);
    }

    /**
     * Elimina el cliente por su ID. Primero valida su existencia.
     */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscarEntidadPorId(id);
        clienteRepository.delete(cliente);
    }

    /**
     * Método auxiliar privado para buscar la entidad o lanzar la excepción 404 correspondiente.
     * Cumple con SRP al centralizar la recuperación de la entidad para uso interno.
     */
    private Cliente buscarEntidadPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con el id: " + id));
    }
}
