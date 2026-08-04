import enums.FormaPago;
import enums.Rol;
import java.util.HashSet;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        // 3.a. Instanciar 2 Usuarios
        Usuario user1 = new Usuario(1L, "Mauricio", "Leiva", "mauricio@gmail.com", "12345", "pass", Rol.USUARIO);
        Usuario user2 = new Usuario(2L, "Enzo", "Leiva", "enzo@mail.com", "54321", "pass2", Rol.ADMIN);

        // 3.c. Instanciar 3 Categorías
        Categoria cat1 = new Categoria(1L, "Electrónica", "Aparatos tecnológicos");
        Categoria cat2 = new Categoria(2L, "Hogar", "Cosas para la casa");
        Categoria cat3 = new Categoria(3L, "Librería", "Insumos de oficina");

        // 3.d. Instanciar 10 productos
        Set<Producto> catalogo = new HashSet<>();
        Producto p1 = new Producto(1L, "Notebook", 100000.0, "i7 16GB", 10, "img1.png", true);
        Producto p2 = new Producto(2L, "Mouse", 2000.0, "Óptico", 50, "img2.png", true);
        Producto p3 = new Producto(3L, "Teclado", 4500.0, "Mecánico", 30, "img3.png", true);
        Producto p4 = new Producto(4L, "Monitor", 20000.0, "24 pulgadas", 15, "img4.png", true);
        Producto p5 = new Producto(5L, "Silla", 15000.0, "Ergonómica", 20, "img5.png", true);
        Producto p6 = new Producto(6L, "Escritorio", 12000.0, "Madera", 10, "img6.png", true);
        Producto p7 = new Producto(7L, "Lámpara", 3000.0, "LED", 40, "img7.png", true);
        Producto p8 = new Producto(8L, "Cuaderno", 500.0, "A4 Rayado", 100, "img8.png", true);
        Producto p9 = new Producto(9L, "Lapicera", 100.5, "Azul", 200, "img9.png", true);
        Producto p10 = new Producto(10L, "Mochila", 4000.0, "Negra", 25, "img10.png", true);

        catalogo.addAll(Set.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10));

        // 3.b. Instanciar 3 Pedidos
        Pedido ped1 = new Pedido(1L, FormaPago.TARJETA);
        ped1.addDetallePedido(1, p1);
        ped1.addDetallePedido(2, p2);
        user1.addPedido(ped1);

        Pedido ped2 = new Pedido(2L, FormaPago.EFECTIVO);
        ped2.addDetallePedido(1, p4);
        ped2.addDetallePedido(4, p8);
        user2.addPedido(ped2);

        Pedido ped3 = new Pedido(3L, FormaPago.TRANSFERENCIA);
        ped3.addDetallePedido(1, p6);
        ped3.addDetallePedido(1, p5);
        user2.addPedido(ped3);


        System.out.println("--- 4. SALIDA POR CONSOLA ---");
        // Mostrar un producto
        System.out.println("Un producto específico: " + p1.toString());
        
        // Listado de productos cargados
        System.out.println("\nListado de todos los productos en el Catálogo: " + catalogo.toString());

        // Pedidos del usuario con más pedidos
        Usuario usuarioTop = (user1.getPedidos().size() > user2.getPedidos().size()) ? user1 : user2;
        System.out.println("\nPedidos del usuario que más pedidos tiene (" + usuarioTop.getNombre() + "): " + usuarioTop.getPedidos().toString());


        System.out.println("\n--- 5. PRUEBA DE EQUALS EN COLECCIÓN SET ---");
        // Instanciamos un producto nuevo que tiene un ID distinto pero mismo nombre
        Producto pNuevo = new Producto(99L, "Notebook", 150000.0, "Modelo Nuevo", 5, "img99.png", true);
        
        System.out.println("Buscando el producto '" + pNuevo.getNombre() + "' en el Set...");
        if(catalogo.contains(pNuevo)) {
            System.out.println("El producto fue encontrado en la colección porque el Set utilizó el método equals() y coincidieron en el nombre, aunque sea otra instancia.");
        } else {
            System.out.println("No se encontró.");
        }
    }
}