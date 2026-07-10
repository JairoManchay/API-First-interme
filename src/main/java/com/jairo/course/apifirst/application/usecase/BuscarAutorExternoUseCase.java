package com.jairo.course.apifirst.application.usecase;

import com.jairo.course.apifirst.domain.exception.LibroNoEncontradoException;
import com.jairo.course.apifirst.domain.model.AutorExterno;
import com.jairo.course.apifirst.domain.port.in.BuscarAutorExternoPort;
import com.jairo.course.apifirst.domain.port.out.AutorExternoPort;
import com.jairo.course.apifirst.domain.port.out.LibroRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class BuscarAutorExternoUseCase implements BuscarAutorExternoPort {

    private final LibroRepositoryPort libroRepo;
    private final AutorExternoPort autorPort;  // el CB está en la implementación


    @Override
    public AutorExterno buscarAutorPorLibro(String libroId) {
        var libro = libroRepo.buscarPorId(libroId)
                .orElseThrow(() -> new LibroNoEncontradoException("Libro no encontrado: " + libroId));

        if (libro.getAutorOpenLibraryId() == null ||
                libro.getAutorOpenLibraryId().isBlank()) {
            return AutorExterno.builder()
                    .nombre(libro.getAutor())
                    .fuenteDatos("local")
                    .desdeCache(false)
                    .build();
        }

        return autorPort.buscarPorId(libro.getAutorOpenLibraryId());
    }
}
