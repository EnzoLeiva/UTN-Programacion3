package com.foodstore.dto;

import com.foodstore.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UsuarioEdit(
        @Size(min = 2, max = 50, message = "2-50 caracteres")
        String nombre,

        @Size(min = 2, max = 50, message = "2-50 caracteres")
        String apellido,

        @Email(message = "Email inválido")
        String mail,

        @Size(max = 20, message = "Máx. 20 caracteres")
        String celular,

        @Size(min = 6, message = "Mínimo 6 caracteres")
        String password
) {
    public void applyTo(Usuario usuario, String encodedPassword) {
        if (nombre != null && !nombre.isBlank()) usuario.setNombre(nombre);
        if (apellido != null && !apellido.isBlank()) usuario.setApellido(apellido);
        if (mail != null && !mail.isBlank()) usuario.setMail(mail);
        if (celular != null) usuario.setCelular(celular);
        if (password != null && !password.isBlank() && encodedPassword != null) {
            usuario.setContrasena(encodedPassword);
        }
    }
}
