package com.foodstore.repository;

import com.foodstore.model.Pedido;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends BaseRepository<Pedido, Long> {

    List<Pedido> findAllByUsuarioIdAndEliminadoFalse(Long usuarioId);
}
