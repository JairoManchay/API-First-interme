package com.jairo.course.apifirst.infrastructure.adapter.out.persistence;

import com.jairo.course.apifirst.domain.model.Libro;
import com.jairo.course.apifirst.domain.port.out.LibroRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LibroMongoAdapter implements LibroRepositoryPort {

     private final LibroMongoRepository repo;

    @Override
    public Libro guardar(Libro libro) {
        var doc = toDocument(libro);
        return toDomain(repo.save(doc));
    }

    @Override
    public Optional<Libro> buscarPorId(String id) {
        return repo.findById(id).map(this::toDomain);
    }

    @Override
    public List<Libro> listarTodos() {
        return repo.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Libro> listarPorCategoria(String categoria) {
        return repo.findByCategoria(categoria).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existePorId(String id) {
        return repo.existsById(id);
    }

    @Override
    public boolean existePorTitulo(String titulo) {
        return repo.existsByTitulo(titulo);
    }

    @Override
    public void eliminar(String id) {
        repo.deleteById(id);
    }

    private Libro toDomain(LibroDocument d) {
        return Libro.builder()
                .id(d.getId()).titulo(d.getTitulo()).autor(d.getAutor())
                .autorOpenLibraryId(d.getAutorOpenLibraryId())
                .anioPublicacion(d.getAnioPublicacion()).categoria(d.getCategoria())
                .precio(d.getPrecio()).stock(d.getStock()).build();
    }

    private LibroDocument toDocument(Libro l) {
        return LibroDocument.builder()
                .id(l.getId()).titulo(l.getTitulo()).autor(l.getAutor())
                .autorOpenLibraryId(l.getAutorOpenLibraryId())
                .anioPublicacion(l.getAnioPublicacion()).categoria(l.getCategoria())
                .precio(l.getPrecio()).stock(l.getStock()).build();
    }
}
