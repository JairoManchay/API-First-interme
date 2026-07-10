package com.jairo.course.apifirst.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jairo.course.apifirst.domain.exception.LibroNoEncontradoException;
import com.jairo.course.apifirst.domain.model.Libro;
import com.jairo.course.apifirst.domain.port.in.BuscarLibroPort;
import com.jairo.course.apifirst.domain.port.in.CrearLibroPort;
import com.jairo.course.apifirst.generated.model.LibroDto;
import com.jairo.course.apifirst.generated.model.LibroRequest;
import com.jairo.course.apifirst.infrastructure.adapter.in.rest.controller.LibroController;
import com.jairo.course.apifirst.infrastructure.adapter.in.rest.mapper.LibroMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibroController.class)
public class LibroControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objMapper;

    @MockBean
    CrearLibroPort crearLibro;

    @MockBean
    BuscarLibroPort buscarLibro;

    @MockBean
    LibroMapper mapper;

    @Test
    void deberiaCrearLibroYRetornar201() throws Exception {
        // El request coincide con el schema LibroRequest del YAML
        var requestJson =  """ 
            { 
              "titulo": "Cien años de soledad", 
              "autor": "García Márquez", 
              "autorOpenLibraryId": "OL1394865A", 
              "anioPublicacion": 1967, 
              "categoria": "ficcion", 
              "precio": 45.90, 
              "stock": 10 
            } 
        """;

        var dominio = Libro.builder().id("libro-1").titulo("Cien años de soledad").build();
        var dto = LibroDto.builder().id("libro-1").titulo("Cien años de soledad").build();

        when(mapper.toDomain(any(LibroRequest.class))).thenReturn(dominio);
        when(crearLibro.crear(any())).thenReturn(dominio);
        when(mapper.toDto(any())).thenReturn(dto);

        mvc.perform(post("/api/libros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("libro-1"))
                .andExpect(jsonPath("$.titulo").value("Cien años de soledad"));
    }

    @Test
    void deberiaRetornar404SiLibroNoExiste() throws Exception {
        when(buscarLibro.buscarPorId("no-existe"))
                .thenThrow(new LibroNoEncontradoException("no-existe"));

        mvc.perform(get("/api/libros/no-existe"))
                .andExpect(status().isNotFound())    // 404 como dice el YAML
                .andExpect(jsonPath("$.status").value(404));
    }
}
