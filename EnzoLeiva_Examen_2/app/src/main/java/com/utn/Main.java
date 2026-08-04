package com.utn;

import com.utn.Entities.Categoria;
import com.utn.Entities.Producto;
import com.utn.repository.CategoriaRepository;
import com.utn.repository.ProductoRepository;
import com.utn.util.JPAUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Categorias");
            System.out.println("2. Productos");
            System.out.println("3. Reportes");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opcion: ");
            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1" -> menuCategorias();
                case "2" -> menuProductos();
                case "3" -> menuReportes();
                case "4" -> salir = true;
                default -> System.out.println("Opcion invalida.");
            }
        }
        scanner.close();
        JPAUtil.close();
    }

    // ─── CATEGORIAS ──────────────────────────────────────────────────────────────

    private static void menuCategorias() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- CATEGORIAS ---");
            System.out.println("1. Alta");
            System.out.println("2. Baja");
            System.out.println("3. Modificacion");
            System.out.println("4. Listado");
            System.out.println("5. Volver");
            System.out.print("Seleccione una opcion: ");
            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1" -> altaCategoria();
                case "2" -> bajaCategoria();
                case "3" -> modificarCategoria();
                case "4" -> listarCategorias();
                case "5" -> volver = true;
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    private static void altaCategoria() {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Error: el nombre no puede estar vacio.");
            return;
        }
        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine().trim();

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setEliminado(false);
        categoria.setCreatedAt(LocalDateTime.now());
        categoria.setProductos(new ArrayList<>());

        Categoria guardada = categoriaRepo.guardar(categoria);
        System.out.println("Categoria creada con ID: " + guardada.getId());
    }

    private static void bajaCategoria() {
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) {
            System.out.println("No hay categorias activas.");
            return;
        }
        imprimirCategorias(activas);
        System.out.print("Ingrese el ID de la categoria a dar de baja: ");
        Long id = leerLong();
        if (id == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) {
            System.out.println("Error: no existe una categoria activa con ese ID.");
            return;
        }
        String nombre = opt.get().getNombre();
        categoriaRepo.eliminarLogico(id);
        System.out.println("Categoria '" + nombre + "' dada de baja correctamente.");
    }

    private static void modificarCategoria() {
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) {
            System.out.println("No hay categorias activas.");
            return;
        }
        imprimirCategorias(activas);
        System.out.print("Ingrese el ID de la categoria a modificar: ");
        Long id = leerLong();
        if (id == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) {
            System.out.println("Error: no existe una categoria activa con ese ID.");
            return;
        }
        Categoria categoria = opt.get();
        System.out.println("Nombre actual: " + categoria.getNombre());
        System.out.print("Nuevo nombre (Enter para conservar): ");
        String nuevoNombre = scanner.nextLine().trim();
        if (!nuevoNombre.isEmpty()) {
            categoria.setNombre(nuevoNombre);
        }
        System.out.println("Descripcion actual: " + categoria.getDescripcion());
        System.out.print("Nueva descripcion (Enter para conservar): ");
        String nuevaDescripcion = scanner.nextLine().trim();
        if (!nuevaDescripcion.isEmpty()) {
            categoria.setDescripcion(nuevaDescripcion);
        }
        categoriaRepo.guardar(categoria);
        System.out.println("Categoria modificada correctamente.");
    }

    private static void listarCategorias() {
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) {
            System.out.println("No hay categorias activas.");
            return;
        }
        System.out.println("\n--- Listado de Categorias ---");
        imprimirCategorias(activas);
    }

    private static void imprimirCategorias(List<Categoria> lista) {
        System.out.printf("%-5s %-20s %-30s%n", "ID", "Nombre", "Descripcion");
        System.out.println("-".repeat(57));
        for (Categoria c : lista) {
            System.out.printf("%-5d %-20s %-30s%n",
                    c.getId(), c.getNombre(), c.getDescripcion());
        }
    }

    // ─── PRODUCTOS ───────────────────────────────────────────────────────────────

    private static void menuProductos() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- PRODUCTOS ---");
            System.out.println("1. Alta");
            System.out.println("2. Baja");
            System.out.println("3. Modificacion");
            System.out.println("4. Listado");
            System.out.println("5. Volver");
            System.out.print("Seleccione una opcion: ");
            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1" -> altaProducto();
                case "2" -> bajaProducto();
                case "3" -> modificarProducto();
                case "4" -> listarProductos();
                case "5" -> volver = true;
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    private static void altaProducto() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorias activas. Cree una categoria primero.");
            return;
        }
        System.out.println("Categorias disponibles:");
        imprimirCategorias(categorias);
        System.out.print("Seleccione el ID de la categoria: ");
        Long categoriaId = leerLong();
        if (categoriaId == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Categoria> optCat = categoriaRepo.buscarPorId(categoriaId);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: no existe una categoria activa con ese ID.");
            return;
        }
        Categoria categoria = optCat.get();

        System.out.print("Nombre del producto: ");
        String nombre = scanner.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Error: el nombre no puede estar vacio.");
            return;
        }
        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine().trim();

        System.out.print("Precio (mayor a 0): ");
        Double precio = leerDouble();
        if (precio == null || precio <= 0) {
            System.out.println("Error: el precio debe ser mayor a 0.");
            return;
        }
        System.out.print("Stock (mayor o igual a 0): ");
        Integer stock = leerEntero();
        if (stock == null || stock < 0) {
            System.out.println("Error: el stock no puede ser negativo.");
            return;
        }

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setCategoria(categoria);
        producto.setDisponible(true);
        producto.setEliminado(false);
        producto.setCreatedAt(LocalDateTime.now());

        Producto guardado = productoRepo.guardar(producto);
        System.out.println("Producto creado con ID: " + guardado.getId()
                + " en categoria: " + categoria.getNombre());
    }

    private static void bajaProducto() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay productos activos.");
            return;
        }
        imprimirProductos(activos);
        System.out.print("Ingrese el ID del producto a dar de baja: ");
        Long id = leerLong();
        if (id == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Producto> opt = productoRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) {
            System.out.println("Error: no existe un producto activo con ese ID.");
            return;
        }
        String nombre = opt.get().getNombre();
        productoRepo.eliminarLogico(id);
        System.out.println("Producto '" + nombre + "' dado de baja correctamente.");
    }

    private static void modificarProducto() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay productos activos.");
            return;
        }
        imprimirProductos(activos);
        System.out.print("Ingrese el ID del producto a modificar: ");
        Long id = leerLong();
        if (id == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Producto> opt = productoRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) {
            System.out.println("Error: no existe un producto activo con ese ID.");
            return;
        }
        Producto producto = opt.get();

        System.out.println("Nombre actual: " + producto.getNombre());
        System.out.print("Nuevo nombre (Enter para conservar): ");
        String nuevoNombre = scanner.nextLine().trim();
        if (!nuevoNombre.isEmpty()) {
            producto.setNombre(nuevoNombre);
        }

        System.out.println("Precio actual: " + producto.getPrecio());
        System.out.print("Nuevo precio (Enter para conservar): ");
        String inputPrecio = scanner.nextLine().trim();
        if (!inputPrecio.isEmpty()) {
            try {
                double nuevoPrecio = Double.parseDouble(inputPrecio);
                if (nuevoPrecio <= 0) {
                    System.out.println("Error: el precio debe ser mayor a 0. Se conserva el valor anterior.");
                } else {
                    producto.setPrecio(nuevoPrecio);
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido. Se conserva el precio anterior.");
            }
        }

        System.out.println("Stock actual: " + producto.getStock());
        System.out.print("Nuevo stock (Enter para conservar): ");
        String inputStock = scanner.nextLine().trim();
        if (!inputStock.isEmpty()) {
            try {
                int nuevoStock = Integer.parseInt(inputStock);
                if (nuevoStock < 0) {
                    System.out.println("Error: el stock no puede ser negativo. Se conserva el valor anterior.");
                } else {
                    producto.setStock(nuevoStock);
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido. Se conserva el stock anterior.");
            }
        }

        productoRepo.guardar(producto);
        System.out.println("Producto modificado correctamente.");
    }

    private static void listarProductos() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay productos activos.");
            return;
        }
        System.out.println("\n--- Listado de Productos ---");
        imprimirProductos(activos);
    }

    private static void imprimirProductos(List<Producto> lista) {
        System.out.printf("%-5s %-25s %-12s %-8s %-20s%n",
                "ID", "Nombre", "Precio", "Stock", "Categoria");
        System.out.println("-".repeat(72));
        for (Producto p : lista) {
            String categoriaNombre = p.getCategoria() != null ? p.getCategoria().getNombre() : "-";
            System.out.printf("%-5d %-25s %-12.2f %-8d %-20s%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), categoriaNombre);
        }
    }

    // ─── REPORTES ────────────────────────────────────────────────────────────────

    private static void menuReportes() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- REPORTES ---");
            System.out.println("1. Productos por categoria");
            System.out.println("2. Volver");
            System.out.print("Seleccione una opcion: ");
            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1" -> productosPorCategoria();
                case "2" -> volver = true;
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    private static void productosPorCategoria() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorias activas.");
            return;
        }
        System.out.println("Categorias disponibles:");
        imprimirCategorias(categorias);
        System.out.print("Ingrese el ID de la categoria: ");
        Long id = leerLong();
        if (id == null) {
            System.out.println("ID invalido.");
            return;
        }
        Optional<Categoria> optCat = categoriaRepo.buscarPorId(id);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: no existe una categoria activa con ese ID.");
            return;
        }
        List<Producto> productos = productoRepo.buscarPorCategoria(id);
        if (productos.isEmpty()) {
            System.out.println("La categoria '" + optCat.get().getNombre()
                    + "' no tiene productos activos.");
            return;
        }
        System.out.println("\nProductos de la categoria '" + optCat.get().getNombre() + "':");
        System.out.printf("%-5s %-25s %-12s %-8s%n", "ID", "Nombre", "Precio", "Stock");
        System.out.println("-".repeat(52));
        for (Producto p : productos) {
            System.out.printf("%-5d %-25s %-12.2f %-8d%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock());
        }
    }

    // ─── UTILIDADES ──────────────────────────────────────────────────────────────

    private static Long leerLong() {
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer leerEntero() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double leerDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
