package ar.edu.tup.programacion3.entities;

import lombok.*;
import lombok.experimental.SuperBuilder;
import ar.edu.tup.programacion3.enums.Rol;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@SuperBuilder
public class Usuario extends Base {
    private String nombre;
    private String apellido;
    private String mail;
    private String celular;
    @ToString.Exclude // Evitamos imprimir la contraseña por consola
    private String contraseña;
    private Rol rol;
}
