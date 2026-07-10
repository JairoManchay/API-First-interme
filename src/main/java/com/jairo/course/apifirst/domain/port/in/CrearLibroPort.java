package com.jairo.course.apifirst.domain.port.in;

import com.jairo.course.apifirst.domain.model.Libro;

public interface CrearLibroPort {

    Libro crear(Libro libro);
    Libro actualizar(String id, Libro libro);
    void eliminar(String id);
}
