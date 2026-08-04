package com.utn.fundamentosdespring.services;

import com.utn.fundamentosdespring.dtos.usuario.UsuarioCreate;
import com.utn.fundamentosdespring.dtos.usuario.UsuarioDto;
import com.utn.fundamentosdespring.entities.Usuario;
import com.utn.fundamentosdespring.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioDto crear(UsuarioCreate dto) {
        Usuario usuario = new Usuario();
        usuario.setNombre(dto.nombre());
        usuario.setApellido(dto.apellido());
        usuario.setMail(dto.mail());
        usuario.setCelular(dto.celular());
        usuario.setContraseña(dto.contraseña());
        usuario.setRol(dto.rol());
        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioDto(
                guardado.getId(), guardado.getNombre(), guardado.getApellido(),
                guardado.getMail(), guardado.getCelular(), guardado.getRol()
        );
    }

    public Usuario obtenerEntidad(Long id) {
        return usuarioRepository.findById(id)
                .filter(u -> !u.isEliminado())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + id));
    }

    public void eliminar(Long id) {
        Usuario usuario = obtenerEntidad(id);
        usuario.setEliminado(true);
        usuarioRepository.save(usuario);
    }
}
