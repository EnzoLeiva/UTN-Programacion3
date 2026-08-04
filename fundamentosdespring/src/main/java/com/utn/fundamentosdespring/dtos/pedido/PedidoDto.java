package com.utn.fundamentosdespring.dtos.pedido;

import com.utn.fundamentosdespring.dtos.detallePedido.DetallePedidoDto;
import com.utn.fundamentosdespring.enums.Estado;
import com.utn.fundamentosdespring.enums.FormaPago;

import java.time.LocalDate;
import java.util.List;

public record PedidoDto(
        Long id,
        LocalDate fecha,
        Estado estado,
        Double total,
        FormaPago formaPago,
        Long usuarioId,
        List<DetallePedidoDto> detalles
) {}
