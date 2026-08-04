package com.foodstore.dto;

public record DetallePedidoDto(
        Long id,
        int cantidad,
        Double subtotal,
        ProductoDto producto
) {}
