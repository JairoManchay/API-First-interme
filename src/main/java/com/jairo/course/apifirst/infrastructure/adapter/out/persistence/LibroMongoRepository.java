package com.jairo.course.apifirst.infrastructure.adapter.out.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LibroMongoRepository extends MongoRepository<LibroDocument, String> {
    List<LibroDocument> findByCategoria(String categoria);
    boolean existsByTitulo(String titulo);
}
