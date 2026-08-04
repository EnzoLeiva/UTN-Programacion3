package com.foodstore.dto;

import jakarta.validation.constraints.*;

public record ProductoCreate(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "2-100 caracteres")
        String nombre,

        @Size(max = 500, message = "Máx. 500 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "Debe ser mayor a 0")
        Double precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "No puede ser negativo")
        Integer stock,

        String imagen,

        Boolean disponible,

        @NotNull(message = "La categoría es obligatoria")
        Long idCategoria
) {}
