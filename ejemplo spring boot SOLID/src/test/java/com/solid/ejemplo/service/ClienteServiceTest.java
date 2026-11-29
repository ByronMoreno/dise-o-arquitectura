package com.solid.ejemplo.service;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.exception.BusinessException;
import com.solid.ejemplo.exception.ResourceNotFoundException;
import com.solid.ejemplo.mapper.ClienteMapper;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.repository.ClienteRepository;
import com.solid.ejemplo.service.impl.ClienteServiceImpl;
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
@DisplayName("Pruebas unitarias para ClienteService / ClienteServiceImpl")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Nested
    @DisplayName("Método: obtenerTodos()")
    class ObtenerTodosTests {

        @Test
        @DisplayName("Retorna la lista completa de clientes transformados a DTO")
        void obtenerTodos_RetornaListaClientes() {
            Cliente c1 = TestDataFactory.crearClienteEntidad(1L, "01");
            Cliente c2 = TestDataFactory.crearClienteEntidad(2L, "02");
            ClienteResponseDto dto1 = TestDataFactory.crearClienteResponseDto(1L, "01");
            ClienteResponseDto dto2 = TestDataFactory.crearClienteResponseDto(2L, "02");

            when(clienteRepository.findAll()).thenReturn(List.of(c1, c2));
            when(clienteMapper.toResponseDto(c1)).thenReturn(dto1);
            when(clienteMapper.toResponseDto(c2)).thenReturn(dto2);

            List<ClienteResponseDto> resultado = clienteService.obtenerTodos();

            assertNotNull(resultado);
            assertEquals(2, resultado.size());
            assertEquals(dto1.getId(), resultado.get(0).getId());
            assertEquals(dto2.getId(), resultado.get(1).getId());
            verify(clienteRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Método: obtenerPorId(Long id)")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("Retorna el DTO cuando el cliente existe")
        void obtenerPorId_Existe_RetornaDto() {
            Cliente entity = TestDataFactory.crearClienteEntidad(1L, "01");
            ClienteResponseDto responseDto = TestDataFactory.crearClienteResponseDto(1L, "01");

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(clienteMapper.toResponseDto(entity)).thenReturn(responseDto);

            ClienteResponseDto resultado = clienteService.obtenerPorId(1L);

            assertNotNull(resultado);
            assertEquals(1L, resultado.getId());
            assertEquals(entity.getNombre(), resultado.getNombre());
            verify(clienteRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException cuando el ID no existe")
        void obtenerPorId_NoExiste_LanzaExcepcion() {
            when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

            ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                    () -> clienteService.obtenerPorId(99L));

            assertTrue(ex.getMessage().contains("99"));
            verify(clienteRepository, times(1)).findById(99L);
            verify(clienteMapper, never()).toResponseDto(any());
        }
    }

    @Nested
    @DisplayName("Método: crear(ClienteRequestDto request)")
    class CrearTests {

        @Test
        @DisplayName("Registra un nuevo cliente con éxito si el email no existe")
        void crear_EmailNoDuplicado_GuardaYRetornaDto() {
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Nuevo");
            Cliente entityParaGuardar = TestDataFactory.crearClienteEntidad(null, "Nuevo");
            Cliente entityGuardada = TestDataFactory.crearClienteEntidad(1L, "Nuevo");
            ClienteResponseDto responseDto = TestDataFactory.crearClienteResponseDto(1L, "Nuevo");

            when(clienteRepository.existsByEmail(request.getEmail())).thenReturn(false);
            when(clienteMapper.toEntity(request)).thenReturn(entityParaGuardar);
            when(clienteRepository.save(entityParaGuardar)).thenReturn(entityGuardada);
            when(clienteMapper.toResponseDto(entityGuardada)).thenReturn(responseDto);

            ClienteResponseDto resultado = clienteService.crear(request);

            assertNotNull(resultado);
            assertEquals(1L, resultado.getId());
            assertEquals(request.getNombre(), resultado.getNombre());
            verify(clienteRepository, times(1)).existsByEmail(request.getEmail());
            verify(clienteRepository, times(1)).save(entityParaGuardar);
        }

        @Test
        @DisplayName("Lanza BusinessException si el email ya se encuentra registrado")
        void crear_EmailDuplicado_LanzaExcepcion() {
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Duplicado");

            when(clienteRepository.existsByEmail(request.getEmail())).thenReturn(true);

            BusinessException ex = assertThrows(BusinessException.class, () -> clienteService.crear(request));

            assertTrue(ex.getMessage().contains(request.getEmail()));
            verify(clienteRepository, times(1)).existsByEmail(request.getEmail());
            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Método: actualizar(Long id, ClienteRequestDto request)")
    class ActualizarTests {

        @Test
        @DisplayName("Actualiza exitosamente cuando el email no cambia")
        void actualizar_MismoEmail_ActualizaCorrectamente() {
            Cliente entityExistente = TestDataFactory.crearClienteEntidad(1L, "Original");
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("Original");
            request.setNombre("Nombre Modificado");
            ClienteResponseDto responseDto = TestDataFactory.crearClienteResponseDto(1L, "Modificado");

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(entityExistente));
            doNothing().when(clienteMapper).updateEntityFromDto(entityExistente, request);
            when(clienteRepository.save(entityExistente)).thenReturn(entityExistente);
            when(clienteMapper.toResponseDto(entityExistente)).thenReturn(responseDto);

            ClienteResponseDto resultado = clienteService.actualizar(1L, request);

            assertNotNull(resultado);
            verify(clienteRepository, never()).existsByEmail(any());
            verify(clienteRepository, times(1)).save(entityExistente);
        }

        @Test
        @DisplayName("Actualiza exitosamente cuando el email cambia y el nuevo email está disponible")
        void actualizar_NuevoEmailDisponible_ActualizaCorrectamente() {
            Cliente entityExistente = TestDataFactory.crearClienteEntidad(1L, "Original");
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("NuevoEmail");
            ClienteResponseDto responseDto = TestDataFactory.crearClienteResponseDto(1L, "NuevoEmail");

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(entityExistente));
            when(clienteRepository.existsByEmail(request.getEmail())).thenReturn(false);
            doNothing().when(clienteMapper).updateEntityFromDto(entityExistente, request);
            when(clienteRepository.save(entityExistente)).thenReturn(entityExistente);
            when(clienteMapper.toResponseDto(entityExistente)).thenReturn(responseDto);

            ClienteResponseDto resultado = clienteService.actualizar(1L, request);

            assertNotNull(resultado);
            verify(clienteRepository, times(1)).existsByEmail(request.getEmail());
            verify(clienteRepository, times(1)).save(entityExistente);
        }

        @Test
        @DisplayName("Lanza BusinessException cuando el nuevo email ya pertenece a otro cliente")
        void actualizar_NuevoEmailYaEnUso_LanzaExcepcion() {
            Cliente entityExistente = TestDataFactory.crearClienteEntidad(1L, "Original");
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("EnUso");

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(entityExistente));
            when(clienteRepository.existsByEmail(request.getEmail())).thenReturn(true);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> clienteService.actualizar(1L, request));

            assertTrue(ex.getMessage().contains(request.getEmail()));
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el cliente a actualizar no existe")
        void actualizar_ClienteNoExiste_LanzaExcepcion() {
            ClienteRequestDto request = TestDataFactory.crearClienteRequestDto("01");
            when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> clienteService.actualizar(99L, request));

            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Método: eliminar(Long id)")
    class EliminarTests {

        @Test
        @DisplayName("Elimina el cliente con éxito si existe")
        void eliminar_ClienteExiste_EliminaCorrectamente() {
            Cliente entity = TestDataFactory.crearClienteEntidad(1L, "01");
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(entity));
            doNothing().when(clienteRepository).delete(entity);

            assertDoesNotThrow(() -> clienteService.eliminar(1L));

            verify(clienteRepository, times(1)).findById(1L);
            verify(clienteRepository, times(1)).delete(entity);
        }

        @Test
        @DisplayName("Lanza ResourceNotFoundException si el cliente a eliminar no existe")
        void eliminar_ClienteNoExiste_LanzaExcepcion() {
            when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> clienteService.eliminar(99L));

            verify(clienteRepository, never()).delete(any());
        }
    }
}
