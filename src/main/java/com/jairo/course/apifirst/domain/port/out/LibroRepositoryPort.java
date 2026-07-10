package com.jairo.course.apifirst.domain.port.out;

import com.jairo.course.apifirst.domain.model.Libro;

import java.util.List;
import java.util.Optional;

public interface LibroRepositoryPort {

    Libro guardar(Libro libro);
    Optional<Libro> buscarPorId(String id);
    List<Libro> listarTodos();
    List<Libro> listarPorCategoria(String categoria);
    boolean existePorId(String id);
    boolean existePorTitulo(String titulo);
    void eliminar(String id);
}
