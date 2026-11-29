package com.solid.ejemplo.service;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.mapper.PedidoMapper;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.model.Pedido;
import com.solid.ejemplo.repository.ClienteRepository;
import com.solid.ejemplo.repository.PedidoRepository;
import com.solid.ejemplo.service.impl.PedidoServiceImpl;
import com.solid.ejemplo.util.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias para PedidoService / PedidoServiceImpl")
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PedidoMapper pedidoMapper;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    @Nested
    @DisplayName("Método: obtenerTodos()")
    class ObtenerTodosTests {

        @Test
        @DisplayName("Retorna todos los pedidos mapeados a DTO")
        void obtenerTodos_RetornaListaPedidos() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            Pedido p1 = TestDataFactory.crearPedidoEntidad(100L, "PED-001", cliente);
            Pedido p2 = TestDataFactory.crearPedidoEntidad(101L, "PED-002", cliente);
            PedidoResponseDto dto1 = TestDataFactory.crearPedidoResponseDto(100L, "PED-001", cliente);
            PedidoResponseDto dto2 = TestDataFactory.crearPedidoResponseDto(101L, "PED-002", cliente);

            when(pedidoRepository.findAll()).thenReturn(List.of(p1, p2));
            when(pedidoMapper.toResponseDto(p1)).thenReturn(dto1);
            when(pedidoMapper.toResponseDto(p2)).thenReturn(dto2);

            List<PedidoResponseDto> resultado = pedidoService.obtenerTodos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            assertEquals("PED-001", resultado.get(0).getNumeroPedido());
            assertEquals("PED-002", resultado.get(1).getNumeroPedido());
            verify(pedidoRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Método: obtenerPorId(Long id)")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("Retorna el DTO cuando el pedido existe")
        void obtenerPorId_Existe_RetornaDto() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            Pedido pedido = TestDataFactory.crearPedidoEntidad(10L, "PED-10", cliente);
            PedidoResponseDto responseDto = TestDataFactory.crearPedidoResponseDto(10L, "PED-10", cliente);

            when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));
            when(pedidoMapper.toResponseDto(pedido)).thenReturn(responseDto);

            PedidoResponseDto resultado = pedidoService.obtenerPorId(10L);

            assertNotNull(resultado);
            assertEquals(10L, resultado.getId());
            assertEquals("PED-10", resultado.getNumeroPedido());
            verify(pedidoRepository, times(1)).findById(10L);
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el pedido no existe")
        void obtenerPorId_NoExiste_LanzaExcepcion() {
            when(pedidoRepository.findById(999L)).thenReturn(Optional.empty());

            ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                    () -> pedidoService.obtenerPorId(999L));

            assertTrue(ex.getMessage().contains("999"));
            verify(pedidoRepository, times(1)).findById(999L);
        }
    }

    @Nested
    @DisplayName("Método: obtenerPorCliente(Long clienteId)")
    class ObtenerPorClienteTests {

        @Test
        @DisplayName("Retorna pedidos del cliente si este existe")
        void obtenerPorCliente_ClienteExiste_RetornaLista() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(5L, "05");
            Pedido pedido = TestDataFactory.crearPedidoEntidad(20L, "PED-20", cliente);
            PedidoResponseDto dto = TestDataFactory.crearPedidoResponseDto(20L, "PED-20", cliente);

            when(clienteRepository.existsById(5L)).thenReturn(true);
            when(pedidoRepository.findByClienteId(5L)).thenReturn(List.of(pedido));
            when(pedidoMapper.toResponseDto(pedido)).thenReturn(dto);

            List<PedidoResponseDto> resultado = pedidoService.obtenerPorCliente(5L);

            assertNotNull(resultado);
            assertEquals(1, resultado.size());
            assertEquals(5L, resultado.get(0).getClienteId());
            verify(clienteRepository, times(1)).existsById(5L);
            verify(pedidoRepository, times(1)).findByClienteId(5L);
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el cliente no existe")
        void obtenerPorCliente_ClienteNoExiste_LanzaExcepcion() {
            when(clienteRepository.existsById(888L)).thenReturn(false);

            ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                    () -> pedidoService.obtenerPorCliente(888L));

            assertTrue(ex.getMessage().contains("888"));
            verify(pedidoRepository, never()).findByClienteId(any());
        }
    }

    @Nested
    @DisplayName("Método: crear(PedidoRequestDto request)")
    class CrearTests {

        @Test
        @DisplayName("Crea pedido con éxito cuando el número es único y el cliente existe")
        void crear_DatosValidos_CreaPedido() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-900", 1L);
            Pedido pedidoParaGuardar = TestDataFactory.crearPedidoEntidad(null, "PED-900", cliente);
            Pedido pedidoGuardado = TestDataFactory.crearPedidoEntidad(50L, "PED-900", cliente);
            PedidoResponseDto responseDto = TestDataFactory.crearPedidoResponseDto(50L, "PED-900", cliente);

            when(pedidoRepository.existsByNumeroPedido("PED-900")).thenReturn(false);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(pedidoMapper.toEntity(request, cliente)).thenReturn(pedidoParaGuardar);
            when(pedidoRepository.save(pedidoParaGuardar)).thenReturn(pedidoGuardado);
            when(pedidoMapper.toResponseDto(pedidoGuardado)).thenReturn(responseDto);

            PedidoResponseDto resultado = pedidoService.crear(request);

            assertNotNull(resultado);
            assertEquals(50L, resultado.getId());
            assertEquals("PED-900", resultado.getNumeroPedido());
            verify(pedidoRepository, times(1)).save(pedidoParaGuardar);
        }

        @Test
        @DisplayName("Lanza BusinessException si el número de pedido ya existe")
        void crear_NumeroDuplicado_LanzaExcepcion() {
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-DUP", 1L);
            when(pedidoRepository.existsByNumeroPedido("PED-DUP")).thenReturn(true);

            BusinessException ex = assertThrows(BusinessException.class, () -> pedidoService.crear(request));

            assertTrue(ex.getMessage().contains("PED-DUP"));
            verify(pedidoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el cliente asociado no existe")
        void crear_ClienteNoExiste_LanzaExcepcion() {
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-901", 999L);
            when(pedidoRepository.existsByNumeroPedido("PED-901")).thenReturn(false);
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

            ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                    () -> pedidoService.crear(request));

            assertTrue(ex.getMessage().contains("999"));
            verify(pedidoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Método: actualizar(Long id, PedidoRequestDto request)")
    class ActualizarTests {

        @Test
        @DisplayName("Actualiza exitosamente el pedido")
        void actualizar_DatosValidos_ActualizaPedido() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            Pedido pedidoExistente = TestDataFactory.crearPedidoEntidad(10L, "PED-10", cliente);
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-10-MOD", 1L);
            PedidoResponseDto responseDto = TestDataFactory.crearPedidoResponseDto(10L, "PED-10-MOD", cliente);

            when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedidoExistente));
            when(pedidoRepository.existsByNumeroPedido("PED-10-MOD")).thenReturn(false);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            doNothing().when(pedidoMapper).updateEntityFromDto(pedidoExistente, request, cliente);
            when(pedidoRepository.save(pedidoExistente)).thenReturn(pedidoExistente);
            when(pedidoMapper.toResponseDto(pedidoExistente)).thenReturn(responseDto);

            PedidoResponseDto resultado = pedidoService.actualizar(10L, request);

            assertNotNull(resultado);
            assertEquals("PED-10-MOD", resultado.getNumeroPedido());
            verify(pedidoRepository, times(1)).save(pedidoExistente);
        }

        @Test
        @DisplayName("Lanza BusinessException cuando el nuevo número de pedido ya está registrado")
        void actualizar_NumeroDuplicado_LanzaExcepcion() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            Pedido pedidoExistente = TestDataFactory.crearPedidoEntidad(10L, "PED-10", cliente);
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-EN-USO", 1L);

            when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedidoExistente));
            when(pedidoRepository.existsByNumeroPedido("PED-EN-USO")).thenReturn(true);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> pedidoService.actualizar(10L, request));

            assertTrue(ex.getMessage().contains("PED-EN-USO"));
            verify(pedidoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el pedido a actualizar no existe")
        void actualizar_PedidoNoExiste_LanzaExcepcion() {
            PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-ANY", 1L);
            when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> pedidoService.actualizar(99L, request));
            verify(pedidoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Método: eliminar(Long id)")
    class EliminarTests {

        @Test
        @DisplayName("Elimina el pedido cuando existe")
        void eliminar_PedidoExiste_EliminaCorrectamente() {
            Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
            Pedido pedido = TestDataFactory.crearPedidoEntidad(10L, "PED-10", cliente);

            when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));
            doNothing().when(pedidoRepository).delete(pedido);

            assertDoesNotThrow(() -> pedidoService.eliminar(10L));

            verify(pedidoRepository, times(1)).delete(pedido);
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el pedido a eliminar no existe")
        void eliminar_PedidoNoExiste_LanzaExcepcion() {
            when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> pedidoService.eliminar(99L));

            verify(pedidoRepository, never()).delete(any());
        }
    }
}
