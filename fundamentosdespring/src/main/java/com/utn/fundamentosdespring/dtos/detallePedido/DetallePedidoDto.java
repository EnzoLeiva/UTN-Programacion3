package com.utn.fundamentosdespring.dtos.detallePedido;

public record DetallePedidoDto(
        Long id,
        int cantidad,
        Double subtotal,
        Long productoId,
        String productoNombre
) {}
