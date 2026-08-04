package com.utn.fundamentosdespring.dtos.usuario;

import com.utn.fundamentosdespring.enums.Rol;

public record UsuarioDto(
        Long id,
        String nombre,
        String apellido,
        String mail,
        String celular,
        Rol rol
) {}
