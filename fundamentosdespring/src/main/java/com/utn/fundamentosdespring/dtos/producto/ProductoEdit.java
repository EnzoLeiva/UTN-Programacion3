package com.utn.fundamentosdespring.dtos.producto;

public record ProductoEdit(
        String nombre,
        Double precio,
        String descripcion,
        int stock,
        String imagen,
        Boolean disponible,
        Long categoriaId
) {}
