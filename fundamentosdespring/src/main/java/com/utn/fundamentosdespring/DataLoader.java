package com.utn.fundamentosdespring;

import com.utn.fundamentosdespring.dtos.categoria.CategoriaCreate;
import com.utn.fundamentosdespring.dtos.categoria.CategoriaDto;
import com.utn.fundamentosdespring.dtos.detallePedido.DetallePedidoCreate;
import com.utn.fundamentosdespring.dtos.producto.ProductoCreate;
import com.utn.fundamentosdespring.dtos.producto.ProductoDto;
import com.utn.fundamentosdespring.dtos.usuario.UsuarioCreate;
import com.utn.fundamentosdespring.dtos.usuario.UsuarioDto;
import com.utn.fundamentosdespring.enums.FormaPago;
import com.utn.fundamentosdespring.enums.Rol;
import com.utn.fundamentosdespring.services.CategoriaService;
import com.utn.fundamentosdespring.services.PedidoService;
import com.utn.fundamentosdespring.services.ProductoService;
import com.utn.fundamentosdespring.services.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;

    public DataLoader(CategoriaService categoriaService, ProductoService productoService, UsuarioService usuarioService, PedidoService pedidoService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
    }

    @Override
    public void run(String... args) {

        CategoriaDto bebidas = categoriaService.crear(new CategoriaCreate("Bebidas", "Bebidas frías y calientes"));
        CategoriaDto comidas = categoriaService.crear(new CategoriaCreate("Comidas", "Platos principales y snacks"));
        CategoriaDto postres = categoriaService.crear(new CategoriaCreate("Postres", "Dulces y postres artesanales"));

        ProductoDto agua        = productoService.crear(new ProductoCreate("Agua mineral",      150.0,  "Agua mineral",      50, "agua.jpg",      true, bebidas.id()));
        ProductoDto cocaCola    = productoService.crear(new ProductoCreate("Coca-Cola",          350.0,  "Coca-Cola",         40, "coca.jpg",      true, bebidas.id()));
        ProductoDto jugoNaranja = productoService.crear(new ProductoCreate("Jugo de naranja",    280.0,  "Jugo de naranja",         30, "jugo.jpg",      true, bebidas.id()));
        ProductoDto cafe        = productoService.crear(new ProductoCreate("Café cortado",       400.0,  "Café cortado",         60, "cafe.jpg",      true, bebidas.id()));
        ProductoDto empanada    = productoService.crear(new ProductoCreate("Empanada carne",     500.0,  "Empanada carne", 100, "empanada.jpg",  true, comidas.id()));
        ProductoDto pizza       = productoService.crear(new ProductoCreate("Pizza muzzarella",  2500.0,  "Pizza muzzarella",       20, "pizza.jpg",     true, comidas.id()));
        ProductoDto hamburguesa = productoService.crear(new ProductoCreate("Hamburguesa",       1800.0,  "Hamburguesa",   25, "hamburguesa.jpg",    true, comidas.id()));
        ProductoDto alfajor     = productoService.crear(new ProductoCreate("Alfajor doble",      300.0,  "Alfajor doble", 80, "alfajor.jpg",   true, postres.id()));
        ProductoDto torta       = productoService.crear(new ProductoCreate("Torta de chocolate", 900.0,  "Torta de chocolate", 15, "torta.jpg",     true, postres.id()));
        ProductoDto helado      = productoService.crear(new ProductoCreate("Helado artesanal",   650.0,  "Helado artesanal",    35, "helado.jpg",    true, postres.id()));

        UsuarioDto admin  = usuarioService.crear(new UsuarioCreate("Enzo", "Leiva", "enzo@gmail.com", "123456789", "admin123", Rol.ADMIN));
        UsuarioDto client = usuarioService.crear(new UsuarioCreate("Rocio",  "Pena", "rocio@gmail.com", "987654321", "pass456",  Rol.USUARIO));

        pedidoService.crear(
                admin.id(),
                List.of(
                        new DetallePedidoCreate(empanada.id(), 3),
                        new DetallePedidoCreate(cocaCola.id(), 2),
                        new DetallePedidoCreate(alfajor.id(),  2)
                ),
                FormaPago.EFECTIVO
        );

        pedidoService.crear(
                client.id(),
                List.of(
                        new DetallePedidoCreate(pizza.id(),  1),
                        new DetallePedidoCreate(cafe.id(),   2),
                        new DetallePedidoCreate(helado.id(), 1)
                ),
                FormaPago.TARJETA
        );

        pedidoService.crear(
                client.id(),
                List.of(
                        new DetallePedidoCreate(hamburguesa.id(), 2),
                        new DetallePedidoCreate(jugoNaranja.id(), 2),
                        new DetallePedidoCreate(torta.id(),       1),
                        new DetallePedidoCreate(agua.id(),        3)
                ),
                FormaPago.TRANSFERENCIA
        );
    }
}
