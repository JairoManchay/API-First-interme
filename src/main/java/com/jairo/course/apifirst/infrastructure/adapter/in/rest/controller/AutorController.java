package com.jairo.course.apifirst.infrastructure.adapter.in.rest.controller;

import com.jairo.course.apifirst.domain.model.AutorExterno;
import com.jairo.course.apifirst.domain.port.in.BuscarAutorExternoPort;
import com.jairo.course.apifirst.generated.api.AutoresApi;
import com.jairo.course.apifirst.generated.model.AutorExternoDto;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AutorController implements AutoresApi {

    private final BuscarAutorExternoPort buscarAutor;
    private final CircuitBreakerRegistry cbRegistry;

    @Override
    public ResponseEntity<AutorExternoDto> buscarAutorPorLibro(String libroId) {
        AutorExterno autor = buscarAutor.buscarAutorPorLibro(libroId);

        // Los headers x-data-source y x-circuit-breaker-state
        String estadoCB = cbRegistry.circuitBreaker("open-library")
                .getState().name();

        return ResponseEntity.ok()
                .header("x-data-source", autor.getFuenteDatos())
                .header("x-circuit-breaker-state", estadoCB)
                .body(toDTO(autor));
    }

    private AutorExternoDto toDTO(AutorExterno autor) {
        return AutorExternoDto.builder()
                .nombre(autor.getNombre())
                .biografia(autor.getBiografia())
                .anioFallecimiento(autor.getAnioFallecimiento())
                .anioFallecimiento(autor.getAnioFallecimiento())
                .desdeCache(autor.isDesdeCache())
                .fuenteDatos(AutorExternoDto.FuenteDatosEnum.valueOf(autor.getFuenteDatos().toUpperCase()))
                .build();
    }
}
