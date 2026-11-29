package com.solid.ejemplo.util;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Clase utilitaria para generar datos de prueba consistentes y parametrizados.
 */
public final class TestDataFactory {

    private TestDataFactory() {
        // Constructor privado para clase utilitaria
    }

    public static ClienteRequestDto crearClienteRequestDto(String sufijo) {
        return ClienteRequestDto.builder()
                .nombre("Juan Perez " + sufijo)
                .email("juan.perez." + sufijo + "@example.com")
                .telefono("099123456" + (sufijo.hashCode() % 10))
                .direccion("Av. Amazonas y Naciones Unidas " + sufijo)
                .build();
    }

    public static Cliente crearClienteEntidad(Long id, String sufijo) {
        return Cliente.builder()
                .id(id)
                .nombre("Juan Perez " + sufijo)
                .email("juan.perez." + sufijo + "@example.com")
                .telefono("099123456" + (sufijo.hashCode() % 10))
                .direccion("Av. Amazonas y Naciones Unidas " + sufijo)
                .pedidos(new ArrayList<>())
                .build();
    }

    public static ClienteResponseDto crearClienteResponseDto(Long id, String sufijo) {
        return ClienteResponseDto.builder()
                .id(id)
                .nombre("Juan Perez " + sufijo)
                .email("juan.perez." + sufijo + "@example.com")
                .telefono("099123456" + (sufijo.hashCode() % 10))
                .direccion("Av. Amazonas y Naciones Unidas " + sufijo)
                .build();
    }

    public static PedidoRequestDto crearPedidoRequestDto(String numeroPedido, Long clienteId) {
        return PedidoRequestDto.builder()
                .numeroPedido(numeroPedido)
                .fecha(LocalDate.now())
                .total(new BigDecimal("150.75"))
                .estado("PENDIENTE")
                .clienteId(clienteId)
                .build();
    }

    public static Pedido crearPedidoEntidad(Long id, String numeroPedido, Cliente cliente) {
        return Pedido.builder()
                .id(id)
                .numeroPedido(numeroPedido)
                .fecha(LocalDate.now())
                .total(new BigDecimal("150.75"))
                .estado("PENDIENTE")
                .cliente(cliente)
                .build();
    }

    public static PedidoResponseDto crearPedidoResponseDto(Long id, String numeroPedido, Cliente cliente) {
        return PedidoResponseDto.builder()
                .id(id)
                .numeroPedido(numeroPedido)
                .fecha(LocalDate.now())
                .total(new BigDecimal("150.75"))
                .estado("PENDIENTE")
                .clienteId(cliente != null ? cliente.getId() : null)
                .clienteNombre(cliente != null ? cliente.getNombre() : null)
                .build();
    }
}
