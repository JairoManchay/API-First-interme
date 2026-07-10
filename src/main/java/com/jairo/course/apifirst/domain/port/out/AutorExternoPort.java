package com.jairo.course.apifirst.domain.port.out;

import com.jairo.course.apifirst.domain.model.AutorExterno;

public interface AutorExternoPort {
    AutorExterno buscarPorId(String autorOpenLibraryId);
}
