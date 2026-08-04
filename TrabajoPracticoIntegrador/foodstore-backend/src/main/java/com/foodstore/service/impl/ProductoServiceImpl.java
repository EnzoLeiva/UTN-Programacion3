package com.foodstore.service.impl;

import com.foodstore.dto.CategoriaDto;
import com.foodstore.dto.ProductoCreate;
import com.foodstore.dto.ProductoDto;
import com.foodstore.dto.ProductoEdit;
import com.foodstore.model.Categoria;
import com.foodstore.model.Producto;
import com.foodstore.repository.CategoriaRepository;
import com.foodstore.repository.ProductoRepository;
import com.foodstore.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Override
    @Transactional
    public ProductoDto save(ProductoCreate dto) {
        Categoria categoria = categoriaRepository.findByIdOrThrow(dto.idCategoria());
        Producto producto = Producto.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .precio(dto.precio())
                .stock(dto.stock())
                .imagen(dto.imagen())
                .disponible(dto.disponible() != null ? dto.disponible() : true)
                .categoria(categoria)
                .build();
        return toDto(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<ProductoDto> findAll() {
        Set<ProductoDto> result = new LinkedHashSet<>();
        productoRepository.findAll().forEach(p -> result.add(toDto(p)));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDto findById(Long id) {
        return toDto(productoRepository.findByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<ProductoDto> findByCategoriaId(Long categoriaId) {
        categoriaRepository.findByIdOrThrow(categoriaId);
        Set<ProductoDto> result = new LinkedHashSet<>();
        productoRepository.findAllByCategoriaIdAndEliminadoFalse(categoriaId).forEach(p -> result.add(toDto(p)));
        return result;
    }

    @Override
    @Transactional
    public ProductoDto update(Long id, ProductoEdit dto) {
        Producto producto = productoRepository.findByIdOrThrow(id);
        if (dto.idCategoria() != null) {
            producto.setCategoria(categoriaRepository.findByIdOrThrow(dto.idCategoria()));
        }
        dto.applyTo(producto);
        return toDto(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        productoRepository.deleteById(id);
    }

    ProductoDto toDto(Producto p) {
        CategoriaDto cat = new CategoriaDto(
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getCategoria().getDescripcion(),
                p.getCategoria().getImagen()
        );
        return new ProductoDto(
                p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getImagen(), p.isDisponible(), cat
        );
    }
}
