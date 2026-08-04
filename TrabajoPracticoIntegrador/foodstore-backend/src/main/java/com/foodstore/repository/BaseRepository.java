package com.foodstore.repository;

import com.foodstore.exception.ResourceNotFoundException;
import com.foodstore.model.Base;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface BaseRepository<E extends Base, ID> extends JpaRepository<E, ID> {

    List<E> findAllByEliminadoFalse();

    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id AND e.eliminado = false")
    Optional<E> findByIdAndEliminadoFalse(@Param("id") ID id);

    default List<E> findAll() {
        return findAllByEliminadoFalse();
    }

    default E findByIdOrThrow(ID id) {
        return findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entidad con id " + id + " no encontrado"));
    }

    @Transactional
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.eliminado = true WHERE e.id = :id AND e.eliminado = false")
    void softDeleteById(ID id);

    default void deleteById(ID id) {
        findByIdOrThrow(id);
        softDeleteById(id);
    }
}
