package com.foodstore.dto;

import com.foodstore.model.Estado;
import com.foodstore.model.FormaPago;
import com.foodstore.model.Pedido;

public record PedidoEdit(
        Estado estado,
        FormaPago formaPago
) {
    public void applyTo(Pedido pedido) {
        if (estado != null) pedido.setEstado(estado);
        if (formaPago != null) pedido.setFormaPago(formaPago);
    }
}
