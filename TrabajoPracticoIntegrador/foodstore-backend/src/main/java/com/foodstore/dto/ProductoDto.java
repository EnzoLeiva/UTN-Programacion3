package com.foodstore.dto;

public record ProductoDto(
        Long id,
        String nombre,
        String descripcion,
        Double precio,
        Integer stock,
        String imagen,
        boolean disponible,
        CategoriaDto categoria
) {}
