package com.solid.ejemplo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.GlobalExceptionHandler;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.service.ClienteService;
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
@DisplayName("Pruebas de endpoints REST para ClienteController")
class ClienteControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clienteController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/clientes - Retorna lista con código 200 OK")
    void listarTodos_DeberiaRetornar200YLista() throws Exception {
        ClienteResponseDto c1 = TestDataFactory.crearClienteResponseDto(1L, "01");
        ClienteResponseDto c2 = TestDataFactory.crearClienteResponseDto(2L, "02");
        when(clienteService.obtenerTodos()).thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].nombre", is(c1.getNombre())))
                .andExpect(jsonPath("$[1].id", is(2)));

        verify(clienteService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Retorna cliente encontrado con código 200 OK")
    void obtenerPorId_Existe_DeberiaRetornar200() throws Exception {
        ClienteResponseDto cliente = TestDataFactory.crearClienteResponseDto(1L, "01");
        when(clienteService.obtenerPorId(1L)).thenReturn(cliente);

        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nombre", is(cliente.getNombre())))
                .andExpect(jsonPath("$.email", is(cliente.getEmail())));

        verify(clienteService, times(1)).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/clientes/{id} - Retorna 404 NOT FOUND si no existe")
    void obtenerPorId_NoExiste_DeberiaRetornar404() throws Exception {
        when(clienteService.obtenerPorId(99L))
                .thenThrow(new ResourceNotFoundException("Cliente no encontrado con el id: 99"));

        mockMvc.perform(get("/api/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("99")));

        verify(clienteService, times(1)).obtenerPorId(99L);
    }

    @Test
    @DisplayName("POST /api/clientes - Crea cliente y retorna código 201 CREATED")
    void crear_Valido_DeberiaRetornar201() throws Exception {
        ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Nuevo");
        ClienteResponseDto response = TestDataFactory.crearClienteResponseDto(1L, "Nuevo");

        when(clienteService.crear(any(ClienteRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nombre", is(response.getNombre())))
                .andExpect(jsonPath("$.email", is(response.getEmail())));

        verify(clienteService, times(1)).crear(any(ClienteRequestDto.class));
    }

    @Test
    @DisplayName("POST /api/clientes - Retorna 400 BAD REQUEST por regla de negocio (email duplicado)")
    void crear_EmailDuplicado_DeberiaRetornar400() throws Exception {
        ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Duplicado");

        when(clienteService.crear(any(ClienteRequestDto.class)))
                .thenThrow(new BusinessException("Ya existe un cliente registrado con el correo: " + request.getEmail()));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("correo")));

        verify(clienteService, times(1)).crear(any(ClienteRequestDto.class));
    }

    @Test
    @DisplayName("PUT /api/clientes/{id} - Actualiza cliente y retorna código 200 OK")
    void actualizar_Valido_DeberiaRetornar200() throws Exception {
        ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Actualizado");
        ClienteResponseDto response = TestDataFactory.crearClienteResponseDto(1L, "Actualizado");

        when(clienteService.actualizar(eq(1L), any(ClienteRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.nombre", is(response.getNombre())));

        verify(clienteService, times(1)).actualizar(eq(1L), any(ClienteRequestDto.class));
    }

    @Test
    @DisplayName("DELETE /api/clientes/{id} - Elimina cliente y retorna 204 NO CONTENT")
    void eliminar_DeberiaRetornar204() throws Exception {
        doNothing().when(clienteService).eliminar(1L);

        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService, times(1)).eliminar(1L);
    }
}
