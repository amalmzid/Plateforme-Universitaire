package com.univ.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.sql.SQLException;
import java.util.List;

import static com.univ.rest.Errors.err;

@Path("enseignants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EnseignantResource {
    private final EnseignantDao dao = new EnseignantDao();
    private static final List<String> GRADES = List.of("Assistant", "Maître de conférences", "Professeur");

    private static String validate(Enseignant e) {
        if (e == null || e.id == null || !e.id.matches("E\\d{3}")) return "id invalide (format E001)";
        if (e.nom == null || e.nom.isBlank() || e.prenom == null || e.prenom.isBlank()) return "nom et prenom requis";
        if (e.departement == null || e.departement.isBlank()) return "departement requis";
        if (e.grade == null || !GRADES.contains(e.grade)) return "grade doit etre parmi " + GRADES;
        return null;
    }

    @GET
    public Response list() throws SQLException {
        return Response.ok(dao.findAll()).build();
    }

    @GET @Path("{id}")
    public Response get(@PathParam("id") String id) throws SQLException {
        return dao.findById(id).map(e -> Response.ok(e).build())
                .orElseGet(() -> err(Response.Status.NOT_FOUND, "Enseignant introuvable : " + id));
    }

    @POST
    public Response create(Enseignant e) throws SQLException {
        String v = validate(e);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        dao.insert(e);
        return Response.created(URI.create("/api/enseignants/" + e.id)).entity(e).build();
    }

    @PUT @Path("{id}")
    public Response update(@PathParam("id") String id, Enseignant e) throws SQLException {
        if (e != null) e.id = id;
        String v = validate(e);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        return dao.update(e) ? Response.ok(e).build() : err(Response.Status.NOT_FOUND, "Enseignant introuvable : " + id);
    }

    @DELETE @Path("{id}")
    public Response delete(@PathParam("id") String id) throws SQLException {
        return dao.delete(id) ? Response.noContent().build() : err(Response.Status.NOT_FOUND, "Enseignant introuvable : " + id);
    }

    @GET @Path("{id}/charge")
    public Response charge(@PathParam("id") String id) throws Exception {
        if (dao.findById(id).isEmpty()) return err(Response.Status.NOT_FOUND, "Enseignant introuvable : " + id);
        return Response.ok(java.util.Map.of("enseignantId", id, "chargeCredits", RmiGateway.service().calculerChargeEnseignant(id))).build();
    }
}
