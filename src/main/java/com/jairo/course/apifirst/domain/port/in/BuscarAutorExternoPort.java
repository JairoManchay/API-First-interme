package com.jairo.course.apifirst.domain.port.in;

import com.jairo.course.apifirst.domain.model.AutorExterno;

public interface BuscarAutorExternoPort {
    AutorExterno buscarAutorPorLibro(String libroId);
}
