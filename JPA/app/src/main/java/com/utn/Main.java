package com.utn;

import com.utn.Enums.Rol;
import com.utn.Enums.Estado;
import com.utn.Enums.FormaPago;
import com.utn.Entities.Pedido;
import com.utn.Entities.Producto;
import com.utn.Entities.Categoria;
import com.utn.Entities.Usuario;
import com.utn.DTOs.UsuarioDTO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("miUnidad");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // 4.c. Instanciar y persistir 3 Categorías
            Categoria cat1 = new Categoria("Hardware", "Componentes de PC", new java.util.ArrayList<>());
            Categoria cat2 = new Categoria("Periféricos", "Teclados, mouses, etc.", new java.util.ArrayList<>());
            Categoria cat3 = new Categoria("Monitores", "Displays y pantallas", new java.util.ArrayList<>());
            em.persist(cat1); em.persist(cat2); em.persist(cat3);

            // 4.d. Instanciar y persistir 10 Productos
            Producto p1 = new Producto("Motherboard MSI", 150000.0, "Placa madre", 10, "img1.png", true, cat1);
            Producto p2 = new Producto("SSD M.2 1TB", 80000.0, "Disco sólido", 25, "img2.png", true, cat1);
            Producto p3 = new Producto("Teclado Mecánico", 45000.0, "Switches red", 15, "img3.png", true, cat2);
            Producto p4 = new Producto("Mouse Logitech", 30000.0, "Sensor hero", 20, "img4.png", true, cat2);
            Producto p5 = new Producto("Monitor Samsung 24", 200000.0, "IPS 144Hz", 5, "img5.png", true, cat3);
            Producto p6 = new Producto("Fuente 650W", 90000.0, "80 Plus Bronze", 12, "img6.png", true, cat1);
            Producto p7 = new Producto("Memoria RAM 16GB", 40000.0, "DDR4 3200MHz", 30, "img7.png", true, cat1);
            Producto p8 = new Producto("Auriculares HyperX", 75000.0, "Cloud II", 18, "img8.png", true, cat2);
            Producto p9 = new Producto("Gabinete ATX", 65000.0, "Vidrio templado", 8, "img9.png", true, cat1);
            Producto p10 = new Producto("Webcam HD", 25000.0, "1080p 30fps", 14, "img10.png", true, cat2);
            
            em.persist(p1); em.persist(p2); em.persist(p3); em.persist(p4); em.persist(p5);
            em.persist(p6); em.persist(p7); em.persist(p8); em.persist(p9); em.persist(p10);

            // 4.a. Instanciar y persistir 2 Usuarios 
            UsuarioDTO dto1 = new UsuarioDTO("Enzo", "Leiva", "enzo@gmail.com", "1122334455");
            UsuarioDTO dto2 = new UsuarioDTO("Rocio", "Pena", "rocio@gmail.com", "1155443322");

            Usuario u1 = registrarUsuarioDesdeDTO(em, dto1, "pass123", Rol.ADMIN);
            Usuario u2 = registrarUsuarioDesdeDTO(em, dto2, "pass456", Rol.USUARIO);

            // 4.b. Instanciar y persistir 3 Pedidos 
            Pedido ped1 = new Pedido(LocalDate.now(), Estado.PENDIENTE, 0.0, FormaPago.TRANSFERENCIA, u1, new java.util.ArrayList<>());
            ped1.addDetallePedido(1, p1); 
            ped1.addDetallePedido(2, p7);
            
            Pedido ped2 = new Pedido(LocalDate.now(), Estado.CONFIRMADO, 0.0, FormaPago.TARJETA, u1, new java.util.ArrayList<>());
            ped2.addDetallePedido(1, p5);
            ped2.addDetallePedido(1, p3);

            Pedido ped3 = new Pedido(LocalDate.now(), Estado.TERMINADO, 0.0, FormaPago.EFECTIVO, u2, new java.util.ArrayList<>());
            ped3.addDetallePedido(3, p4);
            ped3.addDetallePedido(1, p8);

            em.persist(ped1); em.persist(ped2); em.persist(ped3);

            // Hacemos un commit intermedio para asegurar que los datos estén en la BD para las consultas
            em.getTransaction().commit();
            
            // Operaciones CRUD posteriores
            em.getTransaction().begin();

            // 5. Actualizar al menos 2 productos
            Producto productoAActualizar1 = em.find(Producto.class, p1.getId());
            productoAActualizar1.setPrecio(160000.0);
            
            Producto productoAActualizar2 = em.find(Producto.class, p2.getId());
            productoAActualizar2.setStock(20);
            
            em.merge(productoAActualizar1);
            em.merge(productoAActualizar2);

            // 6. Buscar Usuario por id
            Usuario usuarioEncontrado = em.find(Usuario.class, u1.getId());
            System.out.println("Punto 6 -> Usuario encontrado por ID: " + usuarioEncontrado.getNombre());

            // 7. Buscar Usuario por mail
            Usuario usuarioPorMail = em.createQuery("SELECT u FROM Usuario u WHERE u.mail = :mail", Usuario.class)
                                       .setParameter("mail", "enzo@gmail.com")
                                       .getSingleResult();
            System.out.println("Punto 7 -> Usuario encontrado por mail: " + usuarioPorMail.getNombre());

            // 8. Borrar 1 producto (Elegi el p10 que no está en ningún pedido para no romper la integridad relacional)
            Producto productoABorrar = em.find(Producto.class, p10.getId());
            if (productoABorrar != null) {
                em.remove(productoABorrar);
                System.out.println("Punto 8 -> Producto borrado exitosamente.");
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    public static Usuario registrarUsuarioDesdeDTO(EntityManager em, UsuarioDTO dto, String password, Rol rol) {
        Usuario nuevoUsuario = new Usuario();

        nuevoUsuario.setNombre(dto.nombre());
        nuevoUsuario.setApellido(dto.apellido());
        nuevoUsuario.setMail(dto.mail());
        nuevoUsuario.setCelular(dto.celular());
        nuevoUsuario.setContraseña(password);
        nuevoUsuario.setRol(rol);
        
        em.persist(nuevoUsuario);

        return nuevoUsuario;
    }
}
