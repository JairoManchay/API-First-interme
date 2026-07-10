package com.jairo.course.apifirst.domain.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AutorExterno {
    private String id;
    private String nombre;
    private String biografia;
    private Integer anioNacimiento;
    private Integer anioFallecimiento;
    private boolean desdeCache;
    private String fuenteDatos;
}