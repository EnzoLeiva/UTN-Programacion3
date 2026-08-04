package com.utn.fundamentosdespring.services;

import com.utn.fundamentosdespring.dtos.categoria.CategoriaCreate;
import com.utn.fundamentosdespring.dtos.categoria.CategoriaDto;
import com.utn.fundamentosdespring.entities.Categoria;
import com.utn.fundamentosdespring.repositories.CategoriaRepository;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public CategoriaDto crear(CategoriaCreate dto) {
        Categoria categoria = new Categoria();
        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());
        Categoria guardada = categoriaRepository.save(categoria);
        return new CategoriaDto(guardada.getId(), guardada.getNombre(), guardada.getDescripcion());
    }

    public Categoria obtenerEntidad(Long id) {
        return categoriaRepository.findById(id)
                .filter(c -> !c.isEliminado())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
    }

    public void eliminar(Long id) {
        Categoria categoria = obtenerEntidad(id);
        categoria.setEliminado(true);
        categoriaRepository.save(categoria);
    }
}
