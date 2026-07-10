package com.jairo.course.apifirst.domain.port.in;

import com.jairo.course.apifirst.domain.model.Libro;

import java.util.List;

public interface BuscarLibroPort {
    Libro buscarPorId(String id);
    List<Libro> listar(String categoria);
}
