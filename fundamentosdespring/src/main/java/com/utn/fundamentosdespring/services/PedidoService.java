package com.utn.fundamentosdespring.services;

import com.utn.fundamentosdespring.dtos.detallePedido.DetallePedidoCreate;
import com.utn.fundamentosdespring.dtos.detallePedido.DetallePedidoDto;
import com.utn.fundamentosdespring.dtos.pedido.PedidoDto;
import com.utn.fundamentosdespring.entities.Pedido;
import com.utn.fundamentosdespring.entities.Producto;
import com.utn.fundamentosdespring.entities.Usuario;
import com.utn.fundamentosdespring.enums.Estado;
import com.utn.fundamentosdespring.enums.FormaPago;
import com.utn.fundamentosdespring.repositories.PedidoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    public PedidoService(PedidoRepository pedidoRepository,
                         UsuarioService usuarioService,
                         ProductoService productoService) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    public PedidoDto crear(Long usuarioId, List<DetallePedidoCreate> detalles, FormaPago formaPago) {
        Usuario usuario = usuarioService.obtenerEntidad(usuarioId);
        Pedido pedido = new Pedido();
        pedido.setFecha(LocalDate.now());
        pedido.setEstado(Estado.PENDIENTE);
        pedido.setFormaPago(formaPago);
        pedido.setUsuario(usuario);
        for (DetallePedidoCreate d : detalles) {
            Producto producto = productoService.obtenerEntidad(d.productoId());
            pedido.addDetallePedido(d.cantidad(), producto);
        }
        Pedido guardado = pedidoRepository.save(pedido);
        List<DetallePedidoDto> detallesDto = guardado.getDetalles().stream()
                .map(d -> new DetallePedidoDto(
                        d.getId(), d.getCantidad(), d.getSubtotal(),
                        d.getProducto().getId(), d.getProducto().getNombre()))
                .toList();
        return new PedidoDto(
                guardado.getId(), guardado.getFecha(), guardado.getEstado(),
                guardado.getTotal(), guardado.getFormaPago(),
                usuario.getId(), detallesDto
        );
    }

    public Pedido obtenerEntidad(Long id) {
        return pedidoRepository.findById(id)
                .filter(p -> !p.isEliminado())
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado: " + id));
    }

    public void eliminar(Long id) {
        Pedido pedido = obtenerEntidad(id);
        pedido.setEliminado(true);
        pedidoRepository.save(pedido);
    }
}
