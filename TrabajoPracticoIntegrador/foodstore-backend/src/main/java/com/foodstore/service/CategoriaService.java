package com.foodstore.service;

import com.foodstore.dto.CategoriaCreate;
import com.foodstore.dto.CategoriaDto;
import com.foodstore.dto.CategoriaEdit;

import java.util.Set;

public interface CategoriaService {
    CategoriaDto save(CategoriaCreate dto);
    Set<CategoriaDto> findAll();
    CategoriaDto findById(Long id);
    CategoriaDto update(Long id, CategoriaEdit dto);
    void deleteById(Long id);
}
