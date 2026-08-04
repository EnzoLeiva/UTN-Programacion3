package com.foodstore.dto;

import com.foodstore.model.Producto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ProductoEdit(
        @Size(min = 2, max = 100, message = "2-100 caracteres")
        String nombre,

        @Size(max = 500, message = "Máx. 500 caracteres")
        String descripcion,

        @Min(value = 0, message = "Debe ser mayor a 0")
        Double precio,

        @Min(value = 0, message = "No puede ser negativo")
        Integer stock,

        String imagen,

        Boolean disponible,

        Long idCategoria
) {
    public void applyTo(Producto producto) {
        if (nombre != null && !nombre.isBlank()) producto.setNombre(nombre);
        if (descripcion != null) producto.setDescripcion(descripcion);
        if (precio != null) producto.setPrecio(precio);
        if (stock != null) producto.setStock(stock);
        if (imagen != null) producto.setImagen(imagen);
        if (disponible != null) producto.setDisponible(disponible);
    }
}
