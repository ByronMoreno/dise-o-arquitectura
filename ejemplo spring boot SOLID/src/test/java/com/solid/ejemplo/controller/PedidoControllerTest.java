package com.solid.ejemplo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.GlobalExceptionHandler;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.service.PedidoService;
import com.solid.ejemplo.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de endpoints REST para PedidoController")
class PedidoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController pedidoController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(pedidoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/pedidos - Retorna 200 OK y la lista de pedidos")
    void listarTodos_DeberiaRetornar200YLista() throws Exception {
        Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
        PedidoResponseDto p1 = TestDataFactory.crearPedidoResponseDto(1L, "PED-001", cliente);
        PedidoResponseDto p2 = TestDataFactory.crearPedidoResponseDto(2L, "PED-002", cliente);

        when(pedidoService.obtenerTodos()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numeroPedido", is("PED-001")))
                .andExpect(jsonPath("$[1].numeroPedido", is("PED-002")));

        verify(pedidoService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - Retorna 200 OK cuando existe el pedido")
    void obtenerPorId_Existe_DeberiaRetornar200() throws Exception {
        Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
        PedidoResponseDto response = TestDataFactory.crearPedidoResponseDto(10L, "PED-010", cliente);

        when(pedidoService.obtenerPorId(10L)).thenReturn(response);

        mockMvc.perform(get("/api/pedidos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.numeroPedido", is("PED-010")))
                .andExpect(jsonPath("$.clienteId", is(1)));

        verify(pedidoService, times(1)).obtenerPorId(10L);
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} - Retorna 404 NOT FOUND cuando el pedido no existe")
    void obtenerPorId_NoExiste_DeberiaRetornar404() throws Exception {
        when(pedidoService.obtenerPorId(999L))
                .thenThrow(new ResourceNotFoundException("Pedido no encontrado con el id: 999"));

        mockMvc.perform(get("/api/pedidos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999")));

        verify(pedidoService, times(1)).obtenerPorId(999L);
    }

    @Test
    @DisplayName("GET /api/pedidos/cliente/{clienteId} - Retorna 200 OK y pedidos del cliente")
    void obtenerPorCliente_Existe_DeberiaRetornar200() throws Exception {
        Cliente cliente = TestDataFactory.crearClienteEntidad(5L, "05");
        PedidoResponseDto p1 = TestDataFactory.crearPedidoResponseDto(1L, "PED-CLI-1", cliente);

        when(pedidoService.obtenerPorCliente(5L)).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/pedidos/cliente/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].clienteId", is(5)))
                .andExpect(jsonPath("$[0].numeroPedido", is("PED-CLI-1")));

        verify(pedidoService, times(1)).obtenerPorCliente(5L);
    }

    @Test
    @DisplayName("POST /api/pedidos - Crea pedido y retorna 201 CREATED")
    void crear_Valido_DeberiaRetornar201() throws Exception {
        Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
        PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-NUEVO", 1L);
        PedidoResponseDto response = TestDataFactory.crearPedidoResponseDto(100L, "PED-NUEVO", cliente);

        when(pedidoService.crear(any(PedidoRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(100)))
                .andExpect(jsonPath("$.numeroPedido", is("PED-NUEVO")));

        verify(pedidoService, times(1)).crear(any(PedidoRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/pedidos - Retorna 400 BAD REQUEST si el número de pedido ya existe")
    void crear_NumeroDuplicado_DeberiaRetornar400() throws Exception {
        PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-DUP", 1L);

        when(pedidoService.crear(any(PedidoRequestDto.class)))
                .thenThrow(new BusinessException("Ya existe un pedido con el número: " + request.getNumeroPedido()));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("PED-DUP")));

        verify(pedidoService, times(1)).crear(any(PedidoRequestDto.class));
    }

    @Test
    @DisplayName("PUT /api/pedidos/{id} - Actualiza pedido y retorna 200 OK")
    void actualizar_Valido_DeberiaRetornar200() throws Exception {
        Cliente cliente = TestDataFactory.crearClienteEntidad(1L, "01");
        PedidoRequestDto request = TestDataFactory.crearPedidoRequestDto("PED-ACTUALIZADO", 1L);
        PedidoResponseDto response = TestDataFactory.crearPedidoResponseDto(1L, "PED-ACTUALIZADO", cliente);

        when(pedidoService.actualizar(eq(1L), any(PedidoRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/pedidos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroPedido", is("PED-ACTUALIZADO")));

        verify(pedidoService, times(1)).actualizar(eq(1L), any(PedidoRequestDto.class));
    }

    @Test
    @DisplayName("DELETE /api/pedidos/{id} - Elimina pedido y retorna 204 NO CONTENT")
    void eliminar_DeberiaRetornar204() throws Exception {
        doNothing().when(pedidoService).eliminar(1L);

        mockMvc.perform(delete("/api/pedidos/1"))
                .andExpect(status().isNoContent());

        verify(pedidoService, times(1)).eliminar(1L);
    }
}
