package com.utn.fundamentosdespring.services;

import com.utn.fundamentosdespring.dtos.producto.ProductoCreate;
import com.utn.fundamentosdespring.dtos.producto.ProductoDto;
import com.utn.fundamentosdespring.entities.Categoria;
import com.utn.fundamentosdespring.entities.Producto;
import com.utn.fundamentosdespring.repositories.ProductoRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    public ProductoDto crear(ProductoCreate dto) {
        Categoria categoria = categoriaService.obtenerEntidad(dto.categoriaId());
        Producto producto = new Producto();
        producto.setNombre(dto.nombre());
        producto.setPrecio(dto.precio());
        producto.setDescripcion(dto.descripcion());
        producto.setStock(dto.stock());
        producto.setImagen(dto.imagen());
        producto.setDisponible(dto.disponible());
        producto.setCategoria(categoria);
        Producto guardado = productoRepository.save(producto);
        return new ProductoDto(
                guardado.getId(), guardado.getNombre(), guardado.getPrecio(),
                guardado.getDescripcion(), guardado.getStock(), guardado.getImagen(),
                guardado.getDisponible(), categoria.getId(), categoria.getNombre()
        );
    }

    public Producto obtenerEntidad(Long id) {
        return productoRepository.findById(id)
                .filter(p -> !p.isEliminado())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
    }

    public void eliminar(Long id) {
        Producto producto = obtenerEntidad(id);
        producto.setEliminado(true);
        productoRepository.save(producto);
    }
}
