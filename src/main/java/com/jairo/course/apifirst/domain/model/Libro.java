package com.jairo.course.apifirst.domain.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Libro {
    private String id;
    private String titulo;
    private String autor;
    private String autorOpenLibraryId;
    private Integer anioPublicacion;
    private String categoria;
    private double precio;
    private Integer stock;
}
