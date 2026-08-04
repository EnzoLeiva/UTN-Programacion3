package ar.edu.tup.programacion3.entities;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Producto extends Base {
    private String nombre; 
    private Double precio; 
    private String descripcion;
    private int stock; 
    private String imagen;
    private Boolean disponible;
}
