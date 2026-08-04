package com.foodstore.dto;

import jakarta.validation.constraints.*;

public record UsuarioCreate(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 50, message = "2-50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 50, message = "2-50 caracteres")
        String apellido,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "Email inválido")
        String mail,

        @Size(max = 20, message = "Máx. 20 caracteres")
        String celular,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "Mínimo 6 caracteres")
        String password
) {}
