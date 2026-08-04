# Examen 2 - Programación 3 UTN

Aplicación de consola en Java que permite gestionar categorías y productos usando JPA con Hibernate y una base de datos H2 embebida.

## Funcionalidades

- **Categorías**: alta, baja lógica, modificación y listado.
- **Productos**: alta, baja lógica, modificación y listado (asociados a una categoría).
- **Reportes**: listado de productos por categoría.

## Requisitos

- Java 17+
- Gradle

## Cómo ejecutarlo

Desde la raíz del proyecto:

```bash
./gradlew run
```

La base de datos H2 se crea automáticamente en `app/data/jpa_db` al primer inicio.
