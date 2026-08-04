package com.foodstore.dto;

import com.foodstore.model.Estado;
import com.foodstore.model.FormaPago;

import java.time.LocalDate;
import java.util.Set;

public record PedidoDto(
        Long id,
        LocalDate fecha,
        Estado estado,
        Double total,
        FormaPago formaPago,
        Long idUsuario,
        String nombreUsuario,
        Set<DetallePedidoDto> detalles
) {}
