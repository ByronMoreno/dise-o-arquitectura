package com.solid.ejemplo.mapper;

import com.solid.ejemplo.dto.request.ClienteRequestDto;
import com.solid.ejemplo.dto.response.ClienteResponseDto;
import com.solid.ejemplo.model.Cliente;
import org.springframework.stereotype.Component;

/**
 * Componente encargado de transformar datos entre la entidad Cliente y sus respectivos DTOs.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Su única responsabilidad es la conversión/mapeo
 *   de objetos entre la capa de dominio (Entity) y la capa de transferencia (DTO).
 *   Esto mantiene limpios los controladores y servicios.
 */
@Component
public class ClienteMapper {

    /**
     * Convierte un ClienteRequestDto en una entidad Cliente.
     *
     * @param dto Datos recibidos en la petición HTTP.
     * @return Nueva entidad Cliente lista para ser procesada y persistida.
     */
    public Cliente toEntity(ClienteRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return Cliente.builder()
                .nombre(dto.getNombre())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .build();
    }

    /**
     * Convierte una entidad Cliente en un ClienteResponseDto para la salida de la API.
     *
     * @param entity Entidad obtenida de la base de datos.
     * @return DTO de respuesta con los datos formateados para el cliente HTTP.
     */
    public ClienteResponseDto toResponseDto(Cliente entity) {
        if (entity == null) {
            return null;
        }
        return ClienteResponseDto.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .telefono(entity.getTelefono())
                .direccion(entity.getDireccion())
                .build();
    }

    /**
     * Actualiza el estado de una entidad Cliente existente con los datos provenientes de un DTO.
     *
     * @param entity Entidad existente a modificar.
     * @param dto    Nuevos datos recibidos en la petición de actualización.
     */
    public void updateEntityFromDto(Cliente entity, ClienteRequestDto dto) {
        if (entity != null && dto != null) {
            entity.setNombre(dto.getNombre());
            entity.setEmail(dto.getEmail());
            entity.setTelefono(dto.getTelefono());
            entity.setDireccion(dto.getDireccion());
        }
    }
}
