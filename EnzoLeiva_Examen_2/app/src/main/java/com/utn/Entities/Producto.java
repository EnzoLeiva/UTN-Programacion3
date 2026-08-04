package com.utn.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Producto extends Base {
    private String nombre;
    private Double precio; 
    private String descripcion;
    private int stock;
    private String imagen;
    private Boolean disponible;
    
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
}
