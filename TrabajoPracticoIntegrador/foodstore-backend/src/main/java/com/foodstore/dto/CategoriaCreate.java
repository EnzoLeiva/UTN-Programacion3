package com.foodstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaCreate(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "2-100 caracteres")
        String nombre,

        @Size(max = 500, message = "Máx. 500 caracteres")
        String descripcion,

        String imagen
) {}
