package com.jairo.course.apifirst.infrastructure.adapter.out.persistence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "libros")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LibroDocument {
    @Id private String id;
    @Indexed(unique = true) private String titulo;
    private String autor;
    private String autorOpenLibraryId;
    private Integer anioPublicacion;
    private String categoria;
    private Double precio;
    private Integer stock;
}


