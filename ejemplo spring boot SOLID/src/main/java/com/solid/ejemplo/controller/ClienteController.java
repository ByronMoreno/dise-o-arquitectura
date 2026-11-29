package com.solid.ejemplo.controller;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar las operaciones sobre Clientes.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Su única responsabilidad es recibir las solicitudes HTTP,
 *   activar la validación sintáctica (@Valid), delegar la lógica de negocio al servicio y retornar
 *   la respuesta con el código de estado HTTP apropiado (200, 201, 204, etc.).
 * - Dependency Inversion Principle (DIP): Depende de la interfaz abstracta 'ClienteService',
 *   NO de su clase de implementación 'ClienteServiceImpl'.
 *   La inyección de dependencias se realiza mediante 'final' y '@RequiredArgsConstructor' de Lombok.
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    /**
     * Inyección por constructor de la abstracción ClienteService (DIP) usando 'final' y Lombok.
     */
    private final ClienteService clienteService;

    /**
     * Endpoint GET: Obtiene la lista de todos los clientes registrados.
     * URL: GET /api/clientes
     *
     * @return ResponseEntity con lista de ClienteResponseDto y código HTTP 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<ClienteResponseDto>> listarTodos() {
        List<ClienteResponseDto> clientes = clienteService.obtenerTodos();
        return ResponseEntity.ok(clientes);
    }

    /**
     * Endpoint GET por ID: Obtiene la información de un cliente específico.
     * URL: GET /api/clientes/{id}
     *
     * @param id Identificador único del cliente.
     * @return ResponseEntity con ClienteResponseDto y código HTTP 200 (OK).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> obtenerPorId(@PathVariable Long id) {
        ClienteResponseDto cliente = clienteService.obtenerPorId(id);
        return ResponseEntity.ok(cliente);
    }

    /**
     * Endpoint POST: Registra un nuevo cliente.
     * URL: POST /api/clientes
     *
     * @param request Cuerpo de la solicitud validado con las restricciones del DTO.
     * @return ResponseEntity con ClienteResponseDto creado y código HTTP 201 (CREATED).
     */
    @PostMapping
    public ResponseEntity<ClienteResponseDto> crear(@Valid @RequestBody ClienteRequestDto request) {
        ClienteResponseDto nuevoCliente = clienteService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCliente);
    }

    /**
     * Endpoint PUT: Actualiza un cliente existente por su ID.
     * URL: PUT /api/clientes/{id}
     *
     * @param id      Identificador del cliente a modificar.
     * @param request Datos actualizados validados con @Valid.
     * @return ResponseEntity con ClienteResponseDto actualizado y código HTTP 200 (OK).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequestDto request) {
        ClienteResponseDto clienteActualizado = clienteService.actualizar(id, request);
        return ResponseEntity.ok(clienteActualizado);
    }

    /**
     * Endpoint DELETE: Elimina un cliente por su ID.
     * URL: DELETE /api/clientes/{id}
     *
     * @param id Identificador del cliente a eliminar.
     * @return ResponseEntity vacío con código HTTP 204 (NO CONTENT).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
