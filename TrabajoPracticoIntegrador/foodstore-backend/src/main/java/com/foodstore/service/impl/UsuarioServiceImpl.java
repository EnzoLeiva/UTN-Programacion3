package com.foodstore.service.impl;

import com.foodstore.dto.*;
import com.foodstore.exception.BusinessException;
import com.foodstore.model.Rol;
import com.foodstore.model.Usuario;
import com.foodstore.repository.UsuarioRepository;
import com.foodstore.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioDto save(UsuarioCreate dto) {
        if (usuarioRepository.existsByMailAndEliminadoFalse(dto.mail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + dto.mail());
        }
        Usuario usuario = Usuario.builder()
                .nombre(dto.nombre())
                .apellido(dto.apellido())
                .mail(dto.mail())
                .celular(dto.celular())
                .contrasena(passwordEncoder.encode(dto.password()))
                .rol(Rol.USUARIO)
                .build();
        return toDto(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<UsuarioDto> findAll() {
        Set<UsuarioDto> result = new LinkedHashSet<>();
        usuarioRepository.findAll().forEach(u -> result.add(toDto(u)));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto findById(Long id) {
        return toDto(usuarioRepository.findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public UsuarioDto update(Long id, UsuarioEdit dto) {
        Usuario usuario = usuarioRepository.findByIdOrThrow(id);
        if (dto.mail() != null && !dto.mail().isBlank()) {
            if (usuarioRepository.existsByMailAndEliminadoFalseAndIdNot(dto.mail(), id)) {
                throw new BusinessException("Ya existe un usuario con el email: " + dto.mail());
            }
        }
        String encodedPassword = null;
        if (dto.password() != null && !dto.password().isBlank()) {
            encodedPassword = passwordEncoder.encode(dto.password());
        }
        dto.applyTo(usuario, encodedPassword);
        return toDto(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByMailAndEliminadoFalse(request.mail())
                .orElseThrow(() -> new BusinessException("Credenciales inválidas"));
        if (!passwordEncoder.matches(request.password(), usuario.getContrasena())) {
            throw new BusinessException("Credenciales inválidas");
        }
        return toDto(usuario);
    }

    private UsuarioDto toDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getApellido(), u.getMail(), u.getCelular(), u.getRol());
    }
}
