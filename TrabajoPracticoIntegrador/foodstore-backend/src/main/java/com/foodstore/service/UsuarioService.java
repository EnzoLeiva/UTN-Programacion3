package com.foodstore.service;

import com.foodstore.dto.*;

import java.util.Set;

public interface UsuarioService {
    UsuarioDto save(UsuarioCreate dto);
    Set<UsuarioDto> findAll();
    UsuarioDto findById(Long id);
    UsuarioDto update(Long id, UsuarioEdit dto);
    void deleteById(Long id);
    UsuarioDto login(LoginRequest request);
}
