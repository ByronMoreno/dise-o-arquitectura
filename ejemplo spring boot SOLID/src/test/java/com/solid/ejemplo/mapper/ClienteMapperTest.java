package com.solid.ejemplo.mapper;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas unitarias para ClienteMapper")
class ClienteMapperTest {

    private ClienteMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ClienteMapper();
    }

    @Test
    @DisplayName("toEntity() transforma correctamente un DTO con datos generados en una Entidad")
    void toEntity_DeberiaMapearCorrectamente() {
        ClienteRequestDto dto = TestDataFactory.crearClienteRequestDto("01");

        Cliente entity = mapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals(dto.getNombre(), entity.getNombre());
        assertEquals(dto.getEmail(), entity.getEmail());
        assertEquals(dto.getTelefono(), entity.getTelefono());
        assertEquals(dto.getDireccion(), entity.getDireccion());
    }

    @Test
    @DisplayName("toEntity() retorna null si el DTO de entrada es nulo")
    void toEntity_DeberiaRetornarNullSiDtoEsNull() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    @DisplayName("toResponseDto() transforma correctamente una Entidad a Response DTO")
    void toResponseDto_DeberiaMapearCorrectamente() {
        Cliente entity = TestDataFactory.crearClienteEntidad(1L, "01");

        ClienteResponseDto responseDto = mapper.toResponseDto(entity);

        assertNotNull(responseDto);
        assertEquals(entity.getId(), responseDto.getId());
        assertEquals(entity.getNombre(), responseDto.getNombre());
        assertEquals(entity.getEmail(), responseDto.getEmail());
        assertEquals(entity.getTelefono(), responseDto.getTelefono());
        assertEquals(entity.getDireccion(), responseDto.getDireccion());
    }

    @Test
    @DisplayName("toResponseDto() retorna null si la entidad es nula")
    void toResponseDto_DeberiaRetornarNullSiEntidadEsNull() {
        assertNull(mapper.toResponseDto(null));
    }

    @Test
    @DisplayName("updateEntityFromDto() actualiza los atributos de la entidad existente")
    void updateEntityFromDto_DeberiaActualizarCampos() {
        Cliente entity = TestDataFactory.crearClienteEntidad(1L, "Original");
        ClienteRequestDto dtoModificado = TestDataFactory.crearClienteRequestDto("Modificado");

        mapper.updateEntityFromDto(entity, dtoModificado);

        assertEquals(dtoModificado.getNombre(), entity.getNombre());
        assertEquals(dtoModificado.getEmail(), entity.getEmail());
        assertEquals(dtoModificado.getTelefono(), entity.getTelefono());
        assertEquals(dtoModificado.getDireccion(), entity.getDireccion());
    }

    @Test
    @DisplayName("updateEntityFromDto() no falla cuando recibe parámetros nulos")
    void updateEntityFromDto_ConNullNoFalla() {
        Cliente entity = TestDataFactory.crearClienteEntidad(1L, "Original");
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(null, null));
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(entity, null));
        assertDoesNotThrow(() -> mapper.updateEntityFromDto(null, new ClienteRequestDto()));
    }
}
