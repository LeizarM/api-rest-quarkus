package com.estudiantes;

import java.net.URI;
import java.util.List;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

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

    @POST
    @Transactional
    public Response registrar(Estudiante estudiante, @Context UriInfo uriInfo) {
        exigirCuerpo(estudiante);
        estudiante.id = null; // el id siempre lo genera la base de datos
        estudiante.persist();
        URI ubicacion = uriInfo.getAbsolutePathBuilder().path(estudiante.id.toString()).build();
        return Response.created(ubicacion).entity(estudiante).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Estudiante actualizar(Long id, Estudiante datos) {
        exigirCuerpo(datos);
        Estudiante estudiante = buscar(id);
        estudiante.nombres = datos.nombres;
        estudiante.apellidos = datos.apellidos;
        estudiante.ci = datos.ci;
        estudiante.correo = datos.correo;
        estudiante.carrera = datos.carrera;
        estudiante.semestre = datos.semestre;
        return estudiante;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void eliminar(Long id) {
        buscar(id).delete();
    }

    private static Estudiante buscar(Long id) {
        return Estudiante.<Estudiante>findByIdOptional(id).orElseThrow(NotFoundException::new);
    }

    private static void exigirCuerpo(Estudiante datos) {
        if (datos == null) {
            throw new BadRequestException();
        }
    }
}
