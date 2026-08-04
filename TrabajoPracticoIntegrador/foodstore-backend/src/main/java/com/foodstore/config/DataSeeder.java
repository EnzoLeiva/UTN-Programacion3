package com.foodstore.config;

import com.foodstore.model.*;
import com.foodstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Order(2)
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) return;

        Categoria hamburguesas = categoriaRepository.save(Categoria.builder()
                .nombre("Hamburguesas")
                .descripcion("Hamburguesas artesanales con carne premium")
                .build());

        Categoria pizzas = categoriaRepository.save(Categoria.builder()
                .nombre("Pizzas")
                .descripcion("Pizzas al horno de barro")
                .build());

        Categoria empanadas = categoriaRepository.save(Categoria.builder()
                .nombre("Empanadas")
                .descripcion("Empanadas caseras horneadas")
                .build());

        Categoria bebidas = categoriaRepository.save(Categoria.builder()
                .nombre("Bebidas")
                .descripcion("Bebidas frías y calientes")
                .build());

        Categoria papas = categoriaRepository.save(Categoria.builder()
                .nombre("Papas Fritas")
                .descripcion("Acompañamientos crujientes")
                .build());

        Producto p1 = productoRepository.save(Producto.builder()
                .nombre("Hamburguesa Clásica")
                .descripcion("Carne 150g, lechuga, tomate, cebolla morada y mayonesa")
                .precio(4500.0).stock(50).disponible(true)
                .imagen("https://foodish-api.com/images/burger/burger1.jpg")
                .categoria(hamburguesas).build());

        Producto p2 = productoRepository.save(Producto.builder()
                .nombre("Hamburguesa Doble")
                .descripcion("Doble carne 150g c/u, cheddar, panceta y salsa barbacoa")
                .precio(6200.0).stock(40).disponible(true)
                .imagen("https://foodish-api.com/images/burger/burger2.jpg")
                .categoria(hamburguesas).build());

        productoRepository.save(Producto.builder()
                .nombre("Hamburguesa Completa")
                .descripcion("Carne 150g, huevo, jamón, queso, lechuga y tomate")
                .precio(5500.0).stock(30).disponible(true)
                .imagen("https://foodish-api.com/images/burger/burger3.jpg")
                .categoria(hamburguesas).build());

        productoRepository.save(Producto.builder()
                .nombre("Hamburguesa Veggie")
                .descripcion("Medallón de lentejas y quinoa, rúcula, tomate confitado y hummus")
                .precio(5000.0).stock(20).disponible(true)
                .imagen("https://imgs.search.brave.com/vUU8kRyBw8UOoDFUuZja2znED53OJK7yhKK0fOgySrg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/aG9sYS5jb20vaG9y/aXpvbi9sYW5kc2Nh/cGUvNWYyY2RlMjUz/ODExLWhhbWJ1cmd1/ZXNhcy12ZWdnaWVz/LXQuanBnP2ltPVJl/c2l6ZT0oNjQwKSx0/eXBlPWRvd25zaXpl")
                .categoria(hamburguesas).build());

        productoRepository.save(Producto.builder()
                .nombre("Pizza Mozzarella")
                .descripcion("Mozzarella, salsa de tomate y orégano")
                .precio(3800.0).stock(25).disponible(true)
                .imagen("https://foodish-api.com/images/pizza/pizza1.jpg")
                .categoria(pizzas).build());

        productoRepository.save(Producto.builder()
                .nombre("Pizza Napolitana")
                .descripcion("Mozzarella, rodajas de tomate, ajo, aceitunas y albahaca")
                .precio(4500.0).stock(25).disponible(true)
                .imagen("https://foodish-api.com/images/pizza/pizza2.jpg")
                .categoria(pizzas).build());

        productoRepository.save(Producto.builder()
                .nombre("Pizza Fugazzeta")
                .descripcion("Mozzarella, cebolla caramelizada, jamón y aceitunas")
                .precio(4800.0).stock(20).disponible(true)
                .imagen("https://foodish-api.com/images/pizza/pizza3.jpg")
                .categoria(pizzas).build());

        Producto p8 = productoRepository.save(Producto.builder()
                .nombre("Pizza Especial")
                .descripcion("Mozzarella, pepperoni, morrón, cebolla, huevo y aceitunas")
                .precio(5200.0).stock(15).disponible(true)
                .imagen("https://foodish-api.com/images/pizza/pizza4.jpg")
                .categoria(pizzas).build());

        Producto p9 = productoRepository.save(Producto.builder()
                .nombre("Empanada de Carne")
                .descripcion("Carne picada, cebolla, huevo duro, aceitunas y especias")
                .precio(1200.0).stock(100).disponible(true)
                .imagen("https://imgs.search.brave.com/59eMoaWJDRojEIbZWP0bDyOXFyd-uZ67f1Od9J5OdJo/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9pbWFn/LmJvbnZpdmV1ci5j/b20vZW1wYW5hZGFz/LWFyZ2VudGluYXMt/ZGUtY2FybmUtZm90/by1jZXJjYS5qcGc")
                .categoria(empanadas).build());

        productoRepository.save(Producto.builder()
                .nombre("Empanada de Pollo")
                .descripcion("Pollo desmenuzado, cebolla, morrón y crema")
                .precio(1200.0).stock(80).disponible(true)
                .imagen("https://imgs.search.brave.com/rzKU68f-NWlQMA1gEaSdY5ToiVPImNEDEeyt91Mu3V8/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly93d3cu/c3VwZXJwb2xsby5j/bC9pbWcvcmVjZXRh/cy9lbXBhbmFkYXMt/ZGUtcG9sbG8ud2Vi/cA")
                .categoria(empanadas).build());

        productoRepository.save(Producto.builder()
                .nombre("Empanada Jamón y Queso")
                .descripcion("Jamón cocido y mozzarella")
                .precio(1100.0).stock(90).disponible(false)
                .imagen("https://imgs.search.brave.com/7oHPZkFZ8_QQGTD7jyuHPv22MkZ0XOCuew9a7chmD3g/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pbWFn/ZXMucmFwcGkuY29t/LmFyL3Byb2R1Y3Rz/L2Y1MWFiMWI4LTdh/MzUtNGZkZi1hYWRm/LWQyNmJmYjcyYTRk/NS5wbmc_ZD0zMDB4/MzAwJmU9d2VicCZx/PTEw")
                .categoria(empanadas).build());

        productoRepository.save(Producto.builder()
                .nombre("Empanada de Verdura")
                .descripcion("Espinaca, acelga, ricota y nuez moscada")
                .precio(1100.0).stock(60).disponible(true)
                .imagen("https://imgs.search.brave.com/CFN-cLWHvGEPaFwXsHGF1B06YLGa6dL6reSjESWoM1w/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9yZWNl/dGFzbmF0dXJhLmNv/bS5hci9zaXRlcy9y/ZWNldGFzbmF0dXJh/L2ZpbGVzL25hdHVy/YS1mb3Rvcy13ZWIt/ZW5lcm8tNjU1eDQ3/NWVtcGFuYWRhc19k/ZV92ZXJkdXJhLmpw/Zw")
                .categoria(empanadas).build());

        productoRepository.save(Producto.builder()
                .nombre("Coca-Cola 500ml")
                .descripcion("Gaseosa Coca-Cola original 500ml")
                .precio(1500.0).stock(200).disponible(true)
                .imagen("https://imgs.search.brave.com/mpy_eqy5amQNhruIs_nGxxc5r3OB_e72krEXhJoEY1M/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/dmlhdHJlbnRvLmNv/bS5hci90aHVtYi8w/MDAwMDAwMDAwMDAx/MDY5NTUwMjI1NUEw/NkIzNC0yNjQ0LTRG/ODQtOUZFOS1DMDEz/RjQxMjA5N0EtMS0y/MDEtYV84MDB4ODAw/LmpwZWc")
                .categoria(bebidas).build());

        productoRepository.save(Producto.builder()
                .nombre("Sprite 500ml")
                .descripcion("Gaseosa Sprite 500ml")
                .precio(1500.0).stock(180).disponible(true)
                .imagen("https://imgs.search.brave.com/A1KRBI3zvXKrym5ebbQizCZ8t2IdCKJF2fxiAastZ1A/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9odHRw/Mi5tbHN0YXRpYy5j/b20vRF9RX05QXzJY/XzcxMTMzNi1NTEE4/OTE0OTYxOTU0M18w/ODIwMjUtVi53ZWJw")
                .categoria(bebidas).build());

        Producto p15 = productoRepository.save(Producto.builder()
                .nombre("Agua Mineral 500ml")
                .descripcion("Agua mineral sin gas 500ml")
                .precio(1000.0).stock(300).disponible(true)
                .imagen("https://dispandistribuidora.agilecdn.com.br/8211_1.jpg?v=338-3114143016")
                .categoria(bebidas).build());

        Producto p16 = productoRepository.save(Producto.builder()
                .nombre("Cerveza Artesanal 473ml")
                .descripcion("Cerveza artesanal rubia 473ml")
                .precio(2500.0).stock(100).disponible(true)
                .imagen("https://imgs.search.brave.com/SpDJCdalR7edohOLzhzqCCD0Qbaz5l-BC07in3yPWXY/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly90aHVt/YnMuZHJlYW1zdGlt/ZS5jb20vYi9pZGVu/dGlmaWNhY2klQzMl/QjNuLW9zY3VyYS1k/ZS1sYS1jZXJ2ZXph/LWRlbC1hcnRlLWVs/LXZpZHJpby00NDA1/MzcyMC5qcGc")
                .categoria(bebidas).build());

        Producto p17 = productoRepository.save(Producto.builder()
                .nombre("Papas Fritas Clásicas")
                .descripcion("Papas fritas bastón crocantes con sal parrillera")
                .precio(2500.0).stock(70).disponible(true)
                .imagen("https://imgs.search.brave.com/in2PgvEBAwflH6lKfKgmkhjM5zsAZt_5CCF9WkXKB1Y/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly90My5m/dGNkbi5uZXQvanBn/LzAzLzc0LzE4LzIw/LzM2MF9GXzM3NDE4/MjA3N19oS3ZLS2pL/YW5JZkFacW4wSzhV/WUE3M2FIejZGTXo5/dC5qcGc")
                .categoria(papas).build());

        productoRepository.save(Producto.builder()
                .nombre("Papas con Cheddar y Panceta")
                .descripcion("Papas fritas bañadas en cheddar y panceta crocante")
                .precio(3500.0).stock(50).disponible(true)
                .imagen("https://imgs.search.brave.com/tK-SyeGMUaiGUWpfNv8IlBMG7CDpcdQyFoF9zzxS3Os/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9tb3Jp/eGUuY29tLmFyL2Zp/bGVzL3JlY2V0YXMv/dGh1bWJzL3BhcGFz/Y2hlZGRhcm1vcml4/ZTAyLmpwZw")
                .categoria(papas).build());

        productoRepository.save(Producto.builder()
                .nombre("Aros de Cebolla")
                .descripcion("Aros de cebolla empanizados, servidos con salsa barbacoa")
                .precio(2800.0).stock(40).disponible(true)
                .imagen("https://imgs.search.brave.com/MbIsq2iRx49GR24H-kWPDldGSqyiU7O9Xzc1JGEw0_Q/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/Y2xhcmluLmNvbS9p/bWcvMTk2OS8xMi8z/MS9Ia1JQTEdKRWxf/MTI1Nng2MjBfXzEu/anBnIzE1ODQxMTM5/ODY3NDM")
                .categoria(papas).build());

        Usuario cliente = usuarioRepository.save(Usuario.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .mail("cliente@food.com")
                .contrasena(passwordEncoder.encode("cliente123"))
                .celular("1198765432")
                .rol(Rol.USUARIO)
                .build());

        Pedido pedido1 = Pedido.builder()
                .fecha(LocalDate.of(2026, 6, 8))
                .estado(Estado.TERMINADO)
                .formaPago(FormaPago.TARJETA)
                .usuario(cliente)
                .build();
        pedido1.addDetallePedido(2, p1.getPrecio(), p1);
        pedido1.addDetallePedido(2, p15.getPrecio(), p15);
        pedido1.calcularTotal();
        pedidoRepository.save(pedido1);

        Pedido pedido2 = Pedido.builder()
                .fecha(LocalDate.of(2026, 6, 9))
                .estado(Estado.CONFIRMADO)
                .formaPago(FormaPago.EFECTIVO)
                .usuario(cliente)
                .build();
        pedido2.addDetallePedido(1, p2.getPrecio(), p2);
        pedido2.addDetallePedido(1, p8.getPrecio(), p8);
        pedido2.addDetallePedido(2, p17.getPrecio(), p17);
        pedido2.calcularTotal();
        pedidoRepository.save(pedido2);

        Pedido pedido3 = Pedido.builder()
                .fecha(LocalDate.of(2026, 6, 10))
                .estado(Estado.PENDIENTE)
                .formaPago(FormaPago.TRANSFERENCIA)
                .usuario(cliente)
                .build();
        pedido3.addDetallePedido(3, p9.getPrecio(), p9);
        pedido3.addDetallePedido(1, p16.getPrecio(), p16);
        pedido3.calcularTotal();
        pedidoRepository.save(pedido3);
    }
}
