package ar.edu.tup.programacion3.entities;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@SuperBuilder
public class Categoria extends Base {
    private String nombre;
    private String descripcion;
}
