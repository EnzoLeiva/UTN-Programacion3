package com.foodstore.repository;

import com.foodstore.model.Usuario;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends BaseRepository<Usuario, Long> {

    Optional<Usuario> findByMailAndEliminadoFalse(String mail);

    boolean existsByMailAndEliminadoFalse(String mail);

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.eliminado = false")
    long countActive();

    boolean existsByMailAndEliminadoFalseAndIdNot(String mail, Long id);
}
