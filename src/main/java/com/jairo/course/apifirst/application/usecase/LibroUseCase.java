package com.jairo.course.apifirst.application.usecase;

import com.jairo.course.apifirst.domain.exception.LibroConflictoException;
import com.jairo.course.apifirst.domain.exception.LibroNoEncontradoException;
import com.jairo.course.apifirst.domain.model.Libro;
import com.jairo.course.apifirst.domain.port.in.BuscarLibroPort;
import com.jairo.course.apifirst.domain.port.in.CrearLibroPort;
import com.jairo.course.apifirst.domain.port.out.LibroRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class LibroUseCase implements CrearLibroPort, BuscarLibroPort {

    private final LibroRepositoryPort repo;


    @Override
    public Libro buscarPorId(String id) {
        return repo.buscarPorId(id)
                .orElseThrow(() -> new LibroNoEncontradoException("Libro no encontrado: " + id));
    }

    @Override
    public List<Libro> listar(String categoria) {
        return (categoria != null && !categoria.isBlank())
                ? repo.listarPorCategoria(categoria)
                : repo.listarTodos();
    }

    @Override
    public Libro crear(Libro libro) {
        if( repo.existePorTitulo(libro.getTitulo()))
            throw new LibroConflictoException("Ya existe un libro con el título: " + libro.getTitulo());
        return repo.guardar(libro);
    }

    @Override
    public Libro actualizar(String id, Libro libro) {
        if (!repo.existePorId(id))
            throw new LibroNoEncontradoException("Libro no encontrado: " + id);
        libro.setId(id);
        return repo.guardar(libro);
    }

    @Override
    public void eliminar(String id) {
        if (!repo.existePorId(id))
            throw new LibroNoEncontradoException("Libro no encontrado: " + id);
        repo.eliminar(id);
    }
}
