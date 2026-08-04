package com.utn.fundamentosdespring.dtos.detallePedido;

public record DetallePedidoCreate(
        Long productoId,
        int cantidad
) {}
