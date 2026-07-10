package com.jairo.course.apifirst.infrastructure.adapter.in.rest.mapper;

import com.jairo.course.apifirst.domain.model.Libro;
import com.jairo.course.apifirst.generated.model.LibroDto;
import com.jairo.course.apifirst.generated.model.LibroRequest;
import org.springframework.stereotype.Component;

@Component
public class LibroMapper {

    // PARA MAPEAR DE DTO A DOMINIO
    public Libro toDomain(LibroRequest request) {
        return Libro.builder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .autorOpenLibraryId(request.getAutorOpenLibraryId())
                .anioPublicacion(request.getAnioPublicacion())
                .categoria(request.getCategoria() != null
                        ? request.getCategoria().getValue() : null)
                .precio(request.getPrecio())
                .stock(request.getStock() != null ? request.getStock() : 0)
                .build();
    }

    // PARA MAPEAR DE DOMINIO A DTO
    public LibroDto toDto(Libro libro) {
        return LibroDto.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .autor(libro.getAutor())
                .autorOpenLibraryId(libro.getAutorOpenLibraryId())
                .anioPublicacion(libro.getAnioPublicacion())
                .categoria(libro.getCategoria())
                .precio(libro.getPrecio())
                .stock(libro.getStock())
                .build();
    }
}
