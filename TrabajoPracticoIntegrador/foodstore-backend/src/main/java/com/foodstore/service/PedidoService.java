package com.foodstore.service;

import com.foodstore.dto.PedidoCreate;
import com.foodstore.dto.PedidoDto;
import com.foodstore.dto.PedidoEdit;

import java.util.Set;

public interface PedidoService {
    PedidoDto save(PedidoCreate dto);
    Set<PedidoDto> findAll();
    PedidoDto findById(Long id);
    Set<PedidoDto> findByUsuarioId(Long usuarioId);
    PedidoDto update(Long id, PedidoEdit dto);
    void deleteById(Long id);
}
