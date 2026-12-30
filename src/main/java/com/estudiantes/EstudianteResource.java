package com.estudiantes;

import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;

@Path("/estudiante")
public class EstudianteResource {

    @GET
    public List<Estudiante> listar() {
        return Estudiante.listAll();
    }

    @GET
    @Path("/{id}")
    public Estudiante obtener(Long id) {
        return buscar(id);
    }

    private static Estudiante buscar(Long id) {
        return Estudiante.<Estudiante>findByIdOptional(id).orElseThrow(NotFoundException::new);
    }
}
