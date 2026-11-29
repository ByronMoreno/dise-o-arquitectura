package com.solid.ejemplo.mapper;

import com.solid.ejemplo.dto.request.PedidoRequestDto;
import com.solid.ejemplo.dto.response.PedidoResponseDto;
import com.solid.ejemplo.model.Cliente;
import com.solid.ejemplo.model.Pedido;
import org.springframework.stereotype.Component;

/**
 * Componente encargado del mapeo y conversión entre la entidad Pedido y sus DTOs.
 *
 * Principio SOLID aplicado:
 * - Single Responsibility Principle (SRP): Aísla la lógica de transformación
 *   y asociación entre Pedido, Cliente y DTOs en una única clase especializada.
 */
@Component
public class PedidoMapper {

    /**
     * Convierte un PedidoRequestDto y su entidad Cliente asociada en una entidad Pedido.
     *
     * @param dto     Datos recibidos en la petición HTTP.
     * @param cliente Entidad Cliente validada que será propietaria de este pedido.
     * @return Nueva entidad Pedido vinculada a su Cliente.
     */
    public Pedido toEntity(PedidoRequestDto dto, Cliente cliente) {
        if (dto == null) {
            return null;
        }
        return Pedido.builder()
                .numeroPedido(dto.getNumeroPedido())
                .fecha(dto.getFecha())
                .total(dto.getTotal())
                .estado(dto.getEstado())
                .cliente(cliente)
                .build();
    }

    /**
     * Convierte una entidad Pedido en un PedidoResponseDto.
     *
     * @param entity Entidad Pedido recuperada de la base de datos.
     * @return DTO de respuesta con información del pedido y datos resumidos del cliente.
     */
    public PedidoResponseDto toResponseDto(Pedido entity) {
        if (entity == null) {
            return null;
        }
        return PedidoResponseDto.builder()
                .id(entity.getId())
                .numeroPedido(entity.getNumeroPedido())
                .fecha(entity.getFecha())
                .total(entity.getTotal())
                .estado(entity.getEstado())
                .clienteId(entity.getCliente() != null ? entity.getCliente().getId() : null)
                .clienteNombre(entity.getCliente() != null ? entity.getCliente().getNombre() : null)
                .build();
    }

    /**
     * Actualiza los campos de un Pedido existente a partir de un DTO y un Cliente nuevo/existente.
     *
     * @param entity  Entidad Pedido existente a modificar.
     * @param dto     Nuevos valores enviados en la petición.
     * @param cliente Nuevo o actual Cliente asociado al pedido.
     */
    public void updateEntityFromDto(Pedido entity, PedidoRequestDto dto, Cliente cliente) {
        if (entity != null && dto != null) {
            entity.setNumeroPedido(dto.getNumeroPedido());
            entity.setFecha(dto.getFecha());
            entity.setTotal(dto.getTotal());
            entity.setEstado(dto.getEstado());
            entity.setCliente(cliente);
        }
    }
}
