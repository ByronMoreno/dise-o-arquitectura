package com.solid.ejemplo.controller;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar las operaciones sobre Pedidos.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Actúa exclusivamente como punto de entrada HTTP
 *   para la gestión de pedidos, delegando las reglas de negocio a la capa de servicio.
 * - Dependency Inversion Principle (DIP): Inyecta la interfaz abstracta 'PedidoService'
 *   usando modificador 'final' y Lombok '@RequiredArgsConstructor'.
 */
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    /**
     * Inyección por constructor de la abstracción PedidoService (DIP) usando 'final' y Lombok.
     */
    private final PedidoService pedidoService;

    /**
     * Endpoint GET: Retorna todos los pedidos registrados.
     * URL: GET /api/pedidos
     *
     * @return Lista de PedidoResponseDto con código HTTP 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<PedidoResponseDto>> listarTodos() {
        List<PedidoResponseDto> pedidos = pedidoService.obtenerTodos();
        return ResponseEntity.ok(pedidos);
    }

    /**
     * Endpoint GET por ID: Retorna el pedido correspondiente al ID solicitado.
     * URL: GET /api/pedidos/{id}
     *
     * @param id Identificador del pedido.
     * @return PedidoResponseDto con código HTTP 200 (OK).
     */
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> obtenerPorId(@PathVariable Long id) {
        PedidoResponseDto pedido = pedidoService.obtenerPorId(id);
        return ResponseEntity.ok(pedido);
    }

    /**
     * Endpoint GET por Cliente: Retorna todos los pedidos asociados a un cliente específico.
     * URL: GET /api/pedidos/cliente/{clienteId}
     *
     * @param clienteId Identificador del cliente.
     * @return Lista de PedidoResponseDto con código HTTP 200 (OK).
     */
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PedidoResponseDto>> obtenerPorCliente(@PathVariable Long clienteId) {
        List<PedidoResponseDto> pedidos = pedidoService.obtenerPorCliente(clienteId);
        return ResponseEntity.ok(pedidos);
    }

    /**
     * Endpoint POST: Crea un nuevo pedido asociado a un cliente.
     * URL: POST /api/pedidos
     *
     * @param request Datos del pedido validados mediante @Valid.
     * @return PedidoResponseDto creado con código HTTP 201 (CREATED).
     */
    @PostMapping
    public ResponseEntity<PedidoResponseDto> crear(@Valid @RequestBody PedidoRequestDto request) {
        PedidoResponseDto nuevoPedido = pedidoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
    }

    /**
     * Endpoint PUT: Actualiza un pedido existente.
     * URL: PUT /api/pedidos/{id}
     *
     * @param id      Identificador del pedido a modificar.
     * @param request Nuevos datos del pedido validados.
     * @return PedidoResponseDto actualizado con código HTTP 200 (OK).
     */
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PedidoRequestDto request) {
        PedidoResponseDto pedidoActualizado = pedidoService.actualizar(id, request);
        return ResponseEntity.ok(pedidoActualizado);
    }

    /**
     * Endpoint DELETE: Elimina un pedido por su ID.
     * URL: DELETE /api/pedidos/{id}
     *
     * @param id Identificador del pedido a eliminar.
     * @return Respuesta vacía con código HTTP 204 (NO CONTENT).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
