package cl.forum.mant.controllers;

import cl.forum.mant.repository.params.gestiones.SpGetGestiones;
import cl.forum.mant.service.GestionesService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@lombok.RequiredArgsConstructor
public class GestionesController {

    private final GestionesService service;

    @GET
    @Path("/getGestiones/{id}")
    @Produces()
    @Consumes
    public String getCollectorBYFilter(@PathParam("id") int id){
        int m = 0;
        return "el parametro es : " + id;
    }

    @GET
    @Path("get-param")
    @Produces()
    @Consumes
    public Response getParameterByCode(@QueryParam("code") int code) {
        SpGetGestiones param = new SpGetGestiones(code);
        return Response.ok(service.getGestiones(param)).build();

    }
}
