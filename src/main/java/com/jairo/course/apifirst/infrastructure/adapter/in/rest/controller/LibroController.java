package com.jairo.course.apifirst.infrastructure.adapter.in.rest.controller;

import com.jairo.course.apifirst.domain.port.in.BuscarLibroPort;
import com.jairo.course.apifirst.domain.port.in.CrearLibroPort;
import com.jairo.course.apifirst.generated.api.LibrosApi;
import com.jairo.course.apifirst.generated.model.LibroDto;
import com.jairo.course.apifirst.generated.model.LibroRequest;
import com.jairo.course.apifirst.infrastructure.adapter.in.rest.mapper.LibroMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class LibroController implements LibrosApi {

    private final CrearLibroPort crearLibro;
    private final BuscarLibroPort buscarLibro;
    private final LibroMapper libroMapper;

    @Override
    public ResponseEntity<LibroDto> crearLibro(LibroRequest libroRequest) {
        var dominio = libroMapper.toDomain(libroRequest);
        var creado  = crearLibro.crear(dominio);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(libroMapper.toDto(creado));
    }

    @Override
    public ResponseEntity<LibroDto> buscarLibroPorId(String id) {
        var libro = buscarLibro.buscarPorId(id);
        return ResponseEntity.ok(libroMapper.toDto(libro));
    }

    @Override
    public ResponseEntity<List<LibroDto>> listarLibros(String categoria) {
        var libros = buscarLibro.listar(categoria);
        var dtos = libros.stream().map(libroMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    @Override
    public ResponseEntity<LibroDto> actualizarLibro(String id, LibroRequest
            request) {
        var dominio  = libroMapper.toDomain(request);
        var actualizado = crearLibro.actualizar(id, dominio);
        return ResponseEntity.ok(libroMapper.toDto(actualizado));
    }

    @Override
    public ResponseEntity<Void> eliminarLibro(String id) {
        crearLibro.eliminar(id);
        return ResponseEntity.noContent().build();  // 204
    }
}
