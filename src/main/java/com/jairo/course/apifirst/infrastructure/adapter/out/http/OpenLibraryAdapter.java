package com.jairo.course.apifirst.infrastructure.adapter.out.http;

import com.jairo.course.apifirst.domain.model.AutorExterno;
import com.jairo.course.apifirst.domain.model.OpenLibraryAuthorDto;
import com.jairo.course.apifirst.domain.port.out.AutorExternoPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Slf4j
public class OpenLibraryAdapter implements AutorExternoPort {

    private final RestClient restClient;

    public OpenLibraryAdapter(@Qualifier("openLibraryRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @CircuitBreaker(name = "open-library", fallbackMethod = "fallback")
    @Retry(name = "open-library")
    public AutorExterno buscarPorId(String autorId) {
        log.info("Llamado Open Library para autor: {}", autorId);

        var dto = restClient.get()
                .uri("/authors/{id}.json", autorId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new RestClientException("Autor no encontrado en Open Library: " + autorId);
                })
                .body(OpenLibraryAuthorDto.class);

        return AutorExterno.builder()
                .id(autorId)
                .nombre(dto.getName())
                .biografia(dto.getBio())
                .anioNacimiento(dto.extractYear(dto.getBirthDate()))
                .anioFallecimiento(dto.extractYear(dto.getDeathDate()))
                .desdeCache(false)
                .fuenteDatos("open-library")
                .build();
    }

    // Firma obligatoria: mismos params + Throwable al final
    private AutorExterno fallback(String autorId, Throwable ex) {
        log.warn("Fallo al buscar autor en Open Library: {}. Usando fallback. Error: {}", autorId, ex.getMessage());
        return AutorExterno.builder()
                .id(autorId)
                .nombre("Información no disponible")
                .biografia("El servicio de autores está en mantenimiento")
                .desdeCache(true)
                .fuenteDatos("fallback")
                .build();
    }
}
