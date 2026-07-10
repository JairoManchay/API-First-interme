package com.jairo.course.apifirst.infrastructure.adapter.out.adapter;

import com.jairo.course.apifirst.domain.model.AutorExterno;
import com.jairo.course.apifirst.infrastructure.adapter.out.http.OpenLibraryAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.bson.assertions.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = "app.open-library.base-url=http://localhost:9999")
public class OpenLibraryAdapterTest {

    @Autowired
    OpenLibraryAdapter adapter;


    @Test
    void deberiaRetornarFallbackCuandoOpenLibraryFalla() {
        // Forzar fallo cambiando la URL en runtime
        AutorExterno resultado = adapter.buscarPorId("OL1394865A");

        // El fallback retorna datos genéricos pero NO lanza excepción
        assertEquals("fallback", resultado.getFuenteDatos());
        assertTrue(resultado.isDesdeCache());
        assertNotNull(resultado.getNombre());

    }
}
