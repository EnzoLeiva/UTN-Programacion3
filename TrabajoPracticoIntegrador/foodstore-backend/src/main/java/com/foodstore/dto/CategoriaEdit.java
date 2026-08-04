package com.foodstore.dto;

import com.foodstore.model.Categoria;
import jakarta.validation.constraints.Size;

public record CategoriaEdit(
        @Size(min = 2, max = 100, message = "2-100 caracteres")
        String nombre,

        @Size(max = 500, message = "Máx. 500 caracteres")
        String descripcion,

        String imagen
) {
    public void applyTo(Categoria categoria) {
        if (nombre != null && !nombre.isBlank()) categoria.setNombre(nombre);
        if (descripcion != null) categoria.setDescripcion(descripcion);
        if (imagen != null) categoria.setImagen(imagen);
    }
}
