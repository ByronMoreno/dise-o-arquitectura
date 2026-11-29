package com.solid.ejemplo.mapper;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.model.Pedido;
import com.solid.ejemplo.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias para PedidoMapper")
class PedidoMapperTest {

    private PedidoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PedidoMapper();
    }

    @Test
    @DisplayName("toEntity() transforma correctamente un DTO y un Cliente en una Entidad Pedido")
    void toEntity_DeberiaMapearCorrectamente() {
        Cliente cliente = TestDataFactory.crearClienteEntidad(10L, "Asociado");
        PedidoRequestDto dto = TestDataFactory.crearPedidoRequestDto("PED-999", 10L);

        Pedido entity = mapper.toEntity(dto, cliente);

        assertNotNull(entity);
        assertEquals(dto.getNumeroPedido(), entity.getNumeroPedido());
        assertEquals(dto.getFecha(), entity.getFecha());
        assertEquals(dto.getTotal(), entity.getTotal());
        assertEquals(dto.getEstado(), entity.getEstado());
        assertEquals(cliente, entity.getCliente());
    }

    @Test
    @DisplayName("toEntity() retorna null si el DTO es null")
    void toEntity_DeberiaRetornarNullSiDtoEsNull() {
        Cliente cliente = TestDataFactory.crearClienteEntidad(10L, "Asociado");
        assertNull(mapper.toEntity(null, cliente));
    }

    @Test
    @DisplayName("toResponseDto() transforma correctamente una Entidad Pedido con Cliente")
    void toResponseDto_DeberiaMapearConCliente() {
        Cliente cliente = TestDataFactory.crearClienteEntidad(15L, "Juan");
        Pedido entity = TestDataFactory.crearPedidoEntidad(1L, "PED-123", cliente);

        PedidoResponseDto responseDto = mapper.toResponseDto(entity);

        assertNotNull(responseDto);
        assertEquals(entity.getId(), responseDto.getId());
        assertEquals(entity.getNumeroPedido(), responseDto.getNumeroPedido());
        assertEquals(entity.getFecha(), responseDto.getFecha());
        assertEquals(entity.getTotal(), responseDto.getTotal());
        assertEquals(entity.getEstado(), responseDto.getEstado());
        assertEquals(15L, responseDto.getClienteId());
        assertEquals("Juan Perez Juan", responseDto.getClienteNombre());
    }

    @Test
    @DisplayName("toResponseDto() maneja correctamente una Entidad Pedido con Cliente nulo")
    void toResponseDto_DeberiaMapearSinCliente() {
        Pedido entity = TestDataFactory.crearPedidoEntidad(1L, "PED-123", null);

        PedidoResponseDto responseDto = mapper.toResponseDto(entity);

        assertNotNull(responseDto);
        assertNull(responseDto.getClienteId());
        assertNull(responseDto.getClienteNombre());
    }

    @Test
    @DisplayName("toResponseDto() retorna null si la entidad es nula")
    void toResponseDto_DeberiaRetornarNullSiEntidadEsNull() {
        assertNull(mapper.toResponseDto(null));
    }

    @Test
    @DisplayName("updateEntityFromDto() actualiza campos del pedido y reasigna el cliente")
    void updateEntityFromDto_DeberiaActualizarCampos() {
        Cliente clienteOriginal = TestDataFactory.crearClienteEntidad(1L, "Original");
        Cliente clienteNuevo = TestDataFactory.crearClienteEntidad(2L, "Nuevo");

        Pedido entity = TestDataFactory.crearPedidoEntidad(100L, "PED-OLD", clienteOriginal);
        PedidoRequestDto dtoNuevo = PedidoRequestDto.builder()
                .numeroPedido("PED-NEW")
                .fecha(LocalDate.now().plusDays(1))
                .total(new BigDecimal("999.99"))
                .estado("COMPLETADO")
                .clienteId(2L)
                .build();

        mapper.updateEntityFromDto(entity, dtoNuevo, clienteNuevo);

        assertEquals("PED-NEW", entity.getNumeroPedido());
        assertEquals(dtoNuevo.getFecha(), entity.getFecha());
        assertEquals(new BigDecimal("999.99"), entity.getTotal());
        assertEquals("COMPLETADO", entity.getEstado());
        assertEquals(clienteNuevo, entity.getCliente());
    }

    @Test
    @DisplayName("updateEntityFromDto() no falla cuando entity o dto son nulos")
    void updateEntityFromDto_ConNullNoFalla() {
        Pedido entity = TestDataFactory.crearPedidoEntidad(100L, "PED-OLD", null);
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(null, null, null));
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(entity, null, null));
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(null, new PedidoRequestDto(), null));
    }
}
