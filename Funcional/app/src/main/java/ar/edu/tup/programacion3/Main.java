package ar.edu.tup.programacion3;

import ar.edu.tup.programacion3.entities.Producto;
import ar.edu.tup.programacion3.entities.DetallePedido;
import ar.edu.tup.programacion3.entities.Pedido;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Producto p1 = Producto.builder().id(1L).nombre("Pancho").precio(1500.0).stock(10).disponible(true).build();
        Producto p2 = Producto.builder().id(2L).nombre("Bebida").precio(800.0).stock(3).disponible(true).build();
        Producto p3 = Producto.builder().id(3L).nombre("Postre").precio(1200.0).stock(20).disponible(false).build();

        Set<Producto> catalogo = Set.of(p1, p2, p3);
        Pedido miPedido = Pedido.builder().id(101L).build();

        miPedido.addDetallePedido(2, p1);
        miPedido.addDetallePedido(2, p2);

        System.out.println("======= RESULTADO =======");

        // 1) Calcular total
        miPedido.calcularTotal();
        System.out.println("Total del pedido: $" + miPedido.getTotal());

        // 2) Mostrar productos disponibles
        System.out.println("\nProductos Disponibles:");
        catalogo.stream()
                .filter(Producto::getDisponible)
                .forEach(p -> System.out.println("- " + p.getNombre()));

        // 3) Cantidad de ítems 
        int totalItems = miPedido.getDetalles().stream()
                .mapToInt(DetallePedido::getCantidad)
                .sum();
        System.out.println("\nCantidad total de ítems: " + totalItems);

        // 4) Detectar stock menor a 5
        System.out.println("\nAlerta de Stock (< 5):");
        catalogo.stream()
                .filter(p -> p.getStock() < 5)
                .forEach(p -> System.out.println("- " + p.getNombre() + " (Stock: " + p.getStock() + ")"));
    }
}