package com.utn.DTOs;

public record UsuarioDTO(
    String nombre, 
    String apellido, 
    String mail, 
    String celular
) {}
