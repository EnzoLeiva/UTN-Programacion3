package com.foodstore.repository;

import com.foodstore.model.Categoria;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaRepository extends BaseRepository<Categoria, Long> {
    boolean existsByNombreAndEliminadoFalse(String nombre);
}
