# Food Store - Sistema de Gestión de Pedidos

**TPI Programación 3 - UTN**  
Alumno: Enzo Leiva

---

## Stack Tecnológico

**Backend:** Spring Boot 3.2 · Java 17 · JPA/Hibernate · PostgreSQL  
**Frontend:** TypeScript · Vite · Tailwind CSS · HTML5

---

## Requisitos previos

- Java 17+
- Node.js 18+
- PostgreSQL 14+

---

## Configuración de la Base de Datos

1. Crear la base de datos en PostgreSQL:

```sql
CREATE DATABASE foodstore_db;
```

2. Las credenciales por defecto están en `foodstore-backend/src/main/resources/application.properties`:

```
URL:      jdbc:postgresql://localhost:5432/foodstore_db
Usuario:  postgres
Password: postgres
```

Modificar si es necesario.

---

## Ejecutar el Backend

```powershell
cd foodstore-backend
gradle bootRun
```

> El proyecto no incluye Gradle Wrapper. Se requiere Gradle 8.5 instalado localmente.

El servidor inicia en `http://localhost:8080`

**Usuario admin creado automáticamente al iniciar:**

- Email: `admin@admin.com`
- Password: `123456`

Documentación de la API (Swagger): `http://localhost:8080/swagger-ui/index.html`

---

## Ejecutar el Frontend

```bash
cd foodstore-frontend
npm install
npm run dev
```

La aplicación corre en `http://localhost:3000`

---

## Funcionalidades

### Rol ADMIN

- Dashboard con estadísticas en tiempo real
- CRUD completo de Categorías (con imagen)
- CRUD completo de Productos (con categoría, stock, disponibilidad)
- Gestión de Pedidos: ver todos, filtrar por estado, actualizar estado

### Rol USUARIO (Cliente)

- Registro e inicio de sesión
- Catálogo de productos con búsqueda y filtros por categoría
- Detalle de producto con selector de cantidad
- Carrito persistente (localStorage) con checkout
- Historial de pedidos con detalle y seguimiento de estado

### Arquitectura Backend

- Soft Delete en todas las entidades (campo `eliminado`)
- Auditoría automática (`createdAt`, `updatedAt`)
- Optimistic Locking (`version`)
- Global Exception Handler centralizado
- DTOs para todas las entidades (sin exponer contraseñas)
- Transacciones en operaciones críticas (creación de pedidos)
- Validaciones Jakarta en todos los endpoints

---

## Endpoints principales

| Método         | Endpoint                     | Descripción                           |
| -------------- | ---------------------------- | ------------------------------------- |
| POST           | /api/auth/login              | Iniciar sesión                        |
| POST           | /api/auth/register           | Registrarse                           |
| GET/POST       | /api/categories              | Listar / Crear categorías             |
| GET/PUT/DELETE | /api/categories/{id}         | Obtener / Editar / Eliminar categoría |
| GET/POST       | /api/products                | Listar / Crear productos              |
| GET/PUT/DELETE | /api/products/{id}           | Obtener / Editar / Eliminar producto  |
| GET            | /api/products/categoria/{id} | Productos por categoría               |
| GET/POST       | /api/orders                  | Listar todos / Crear pedido           |
| GET            | /api/orders/{id}             | Obtener pedido                        |
| GET            | /api/orders/usuario/{id}     | Pedidos de un usuario                 |
| PATCH          | /api/orders/{id}/status      | Actualizar estado del pedido          |

---

## Video Demostración

https://drive.google.com/file/d/1NKFmd8dCUCTc86QbaY9m1H63kZBk06lQ/view?usp=drive_link

## Documentación PDF

https://docs.google.com/document/d/1TXlCF3RH8kPjo08fAPXKRKJKwvclGzOK1hXHXfc3Wow/edit?usp=drive_link
