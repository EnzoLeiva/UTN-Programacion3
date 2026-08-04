package com.utn.fundamentosdespring.dtos.usuario;

import com.utn.fundamentosdespring.enums.Rol;

public record UsuarioCreate(
        String nombre,
        String apellido,
        String mail,
        String celular,
        String contraseña,
        Rol rol
) {}
