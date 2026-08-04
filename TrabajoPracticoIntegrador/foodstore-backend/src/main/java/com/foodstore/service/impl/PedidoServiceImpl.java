package com.foodstore.service.impl;

import com.foodstore.dto.*;
import com.foodstore.exception.BusinessException;
import com.foodstore.model.*;
import com.foodstore.repository.PedidoRepository;
import com.foodstore.repository.ProductoRepository;
import com.foodstore.repository.UsuarioRepository;
import com.foodstore.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    @Override
    @Transactional
    public PedidoDto save(PedidoCreate dto) {
        Usuario usuario = usuarioRepository.findByIdOrThrow(dto.idUsuario());

        Map<Long, Producto> productos = new HashMap<>();
        for (DetallePedidoCreate d : dto.detallePedido()) {
            productos.put(d.idProducto(), productoRepository.findByIdOrThrow(d.idProducto()));
        }

        for (DetallePedidoCreate d : dto.detallePedido()) {
            Producto p = productos.get(d.idProducto());
            if (!p.isDisponible()) {
                throw new BusinessException("El producto '" + p.getNombre() + "' no está disponible para la venta");
            }
            if (!p.tieneStockSuficiente(d.cantidad())) {
                throw new BusinessException(
                    "Stock insuficiente para '" + p.getNombre() +
                    "'. Disponible: " + p.getStock() + ", Solicitado: " + d.cantidad()
                );
            }
        }

        Pedido pedido = Pedido.builder()
                .fecha(LocalDate.now())
                .estado(dto.estado())
                .formaPago(dto.formaPago())
                .usuario(usuario)
                .total(0.0)
                .build();

        for (DetallePedidoCreate d : dto.detallePedido()) {
            Producto p = productos.get(d.idProducto());
            p.reducirStock(d.cantidad());
            productoRepository.save(p);
            pedido.addDetallePedido(d.cantidad(), p.getPrecio(), p);
        }

        pedido.calcularTotal();
        return toDto(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<PedidoDto> findAll() {
        Set<PedidoDto> result = new LinkedHashSet<>();
        pedidoRepository.findAll().forEach(p -> result.add(toDto(p)));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoDto findById(Long id) {
        return toDto(pedidoRepository.findByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<PedidoDto> findByUsuarioId(Long usuarioId) {
        usuarioRepository.findByIdOrThrow(usuarioId);
        Set<PedidoDto> result = new LinkedHashSet<>();
        pedidoRepository.findAllByUsuarioIdAndEliminadoFalse(usuarioId).forEach(p -> result.add(toDto(p)));
        return result;
    }

    @Override
    @Transactional
    public PedidoDto update(Long id, PedidoEdit dto) {
        Pedido pedido = pedidoRepository.findByIdOrThrow(id);
        dto.applyTo(pedido);
        return toDto(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        pedidoRepository.deleteById(id);
    }

    private PedidoDto toDto(Pedido p) {
        Set<DetallePedidoDto> detalles = new LinkedHashSet<>();
        for (DetallePedido d : p.getDetallePedido()) {
            Producto prod = d.getProducto();
            CategoriaDto catDto = new CategoriaDto(
                    prod.getCategoria().getId(),
                    prod.getCategoria().getNombre(),
                    prod.getCategoria().getDescripcion(),
                    prod.getCategoria().getImagen()
            );
            ProductoDto prodDto = new ProductoDto(
                    prod.getId(), prod.getNombre(), prod.getDescripcion(),
                    prod.getPrecio(), prod.getStock(), prod.getImagen(),
                    prod.isDisponible(), catDto
            );
            detalles.add(new DetallePedidoDto(d.getId(), d.getCantidad(), d.getSubtotal(), prodDto));
        }

        return new PedidoDto(
                p.getId(), p.getFecha(), p.getEstado(), p.getTotal(),
                p.getFormaPago(), p.getUsuario().getId(),
                p.getUsuario().getNombre() + " " + p.getUsuario().getApellido(),
                detalles
        );
    }
}
