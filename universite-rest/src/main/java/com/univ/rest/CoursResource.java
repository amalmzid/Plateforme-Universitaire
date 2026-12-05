package com.univ.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.sql.SQLException;

import static com.univ.rest.Errors.err;

@Path("cours")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CoursResource {
    private final CoursDao dao = new CoursDao();
    private final EnseignantDao enseignants = new EnseignantDao();

    private String validate(Cours c) throws SQLException {
        if (c == null || c.id == null || !c.id.matches("C\\d{3}")) return "id invalide (format C001)";
        if (c.titre == null || c.titre.isBlank() || c.departement == null || c.departement.isBlank()) return "titre et departement requis";
        if (c.credits < 1 || c.credits > 30) return "credits doit etre entre 1 et 30";
        if (c.semestre < 1 || c.semestre > 6) return "semestre doit etre entre 1 et 6";
        if (c.enseignantId == null || enseignants.findById(c.enseignantId).isEmpty()) return "enseignantId inexistant";
        return null;
    }

    @GET
    public Response list() throws SQLException {
        return Response.ok(dao.findAll()).build();
    }

    @GET @Path("{id}")
    public Response get(@PathParam("id") String id) throws SQLException {
        return dao.findById(id).map(c -> Response.ok(c).build())
                .orElseGet(() -> err(Response.Status.NOT_FOUND, "Cours introuvable : " + id));
    }

    @POST
    public Response create(Cours c) throws SQLException {
        String v = validate(c);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        dao.insert(c);
        return Response.created(URI.create("/api/cours/" + c.id)).entity(c).build();
    }

    @PUT @Path("{id}")
    public Response update(@PathParam("id") String id, Cours c) throws SQLException {
        if (c != null) c.id = id;
        String v = validate(c);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        return dao.update(c) ? Response.ok(c).build() : err(Response.Status.NOT_FOUND, "Cours introuvable : " + id);
    }

    @DELETE @Path("{id}")
    public Response delete(@PathParam("id") String id) throws SQLException {
        return dao.delete(id) ? Response.noContent().build() : err(Response.Status.NOT_FOUND, "Cours introuvable : " + id);
    }
}
