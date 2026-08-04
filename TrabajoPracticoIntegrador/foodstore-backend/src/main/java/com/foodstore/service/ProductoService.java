package com.foodstore.service;

import com.foodstore.dto.ProductoCreate;
import com.foodstore.dto.ProductoDto;
import com.foodstore.dto.ProductoEdit;

import java.util.Set;

public interface ProductoService {
    ProductoDto save(ProductoCreate dto);
    Set<ProductoDto> findAll();
    ProductoDto findById(Long id);
    Set<ProductoDto> findByCategoriaId(Long categoriaId);
    ProductoDto update(Long id, ProductoEdit dto);
    void deleteById(Long id);
}
