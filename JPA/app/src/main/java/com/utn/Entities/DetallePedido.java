package com.utn.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DetallePedido extends Base{
    private int cantidad;
    private Double subtotal;
    // Relación m..1 con Producto
    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;
}
