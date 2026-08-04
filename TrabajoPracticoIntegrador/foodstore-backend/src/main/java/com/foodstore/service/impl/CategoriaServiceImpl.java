package com.foodstore.service.impl;

import com.foodstore.dto.CategoriaCreate;
import com.foodstore.dto.CategoriaDto;
import com.foodstore.dto.CategoriaEdit;
import com.foodstore.model.Categoria;
import com.foodstore.repository.CategoriaRepository;
import com.foodstore.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    @Transactional
    public CategoriaDto save(CategoriaCreate dto) {
        Categoria categoria = Categoria.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .imagen(dto.imagen())
                .build();
        return toDto(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<CategoriaDto> findAll() {
        Set<CategoriaDto> result = new LinkedHashSet<>();
        categoriaRepository.findAll().forEach(c -> result.add(toDto(c)));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaDto findById(Long id) {
        return toDto(categoriaRepository.findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public CategoriaDto update(Long id, CategoriaEdit dto) {
        Categoria categoria = categoriaRepository.findByIdOrThrow(id);
        dto.applyTo(categoria);
        return toDto(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        categoriaRepository.deleteById(id);
    }

    CategoriaDto toDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre(), c.getDescripcion(), c.getImagen());
    }
}
