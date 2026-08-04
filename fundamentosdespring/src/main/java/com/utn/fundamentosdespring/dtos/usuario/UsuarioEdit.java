package com.utn.fundamentosdespring.dtos.usuario;

import com.utn.fundamentosdespring.enums.Rol;

public record UsuarioEdit(
        String nombre,
        String apellido,
        String mail,
        String celular,
        Rol rol
) {}
