package com.foodstore.dto;

import com.foodstore.model.Estado;
import com.foodstore.model.FormaPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record PedidoCreate(
        @NotNull(message = "El estado es obligatorio")
        Estado estado,

        @NotNull(message = "La forma de pago es obligatoria")
        FormaPago formaPago,

        @NotNull(message = "El usuario es obligatorio")
        Long idUsuario,

        @NotEmpty(message = "Debe incluir al menos un producto")
        @Valid
        Set<DetallePedidoCreate> detallePedido
) {}
