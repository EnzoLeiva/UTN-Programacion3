package com.utn.fundamentosdespring.dtos.pedido;

import com.utn.fundamentosdespring.enums.Estado;
import com.utn.fundamentosdespring.enums.FormaPago;

public record PedidoEdit(
        Estado estado,
        FormaPago formaPago
) {}
