package com.univ.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.sql.SQLException;
import java.time.LocalDate;

import static com.univ.rest.Errors.err;

@Path("etudiants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EtudiantResource {
    private final EtudiantDao dao = new EtudiantDao();

    private static String validate(Etudiant e) {
        if (e == null || e.id == null || !e.id.matches("S\\d{3}")) return "id invalide (format S001)";
        if (e.nom == null || e.nom.isBlank() || e.prenom == null || e.prenom.isBlank()) return "nom et prenom requis";
        if (e.email == null || !e.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "email invalide";
        if (e.filiere == null || e.filiere.isBlank()) return "filiere requise";
        if (e.moyenne < 0 || e.moyenne > 20) return "moyenne doit etre entre 0 et 20";
        if (e.dateInscription == null) e.dateInscription = LocalDate.now().toString();
        LocalDate.parse(e.dateInscription);
        return null;
    }

    @GET
    public Response list() throws SQLException {
        return Response.ok(dao.findAll()).build();
    }

    @GET @Path("{id}")
    public Response get(@PathParam("id") String id) throws SQLException {
        return dao.findById(id).map(e -> Response.ok(e).build())
                .orElseGet(() -> err(Response.Status.NOT_FOUND, "Etudiant introuvable : " + id));
    }

    @POST
    public Response create(Etudiant e) throws SQLException {
        String v = validate(e);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        dao.insert(e);
        return Response.created(URI.create("/api/etudiants/" + e.id)).entity(e).build();
    }

    @PUT @Path("{id}")
    public Response update(@PathParam("id") String id, Etudiant e) throws SQLException {
        if (e != null) e.id = id;
        String v = validate(e);
        if (v != null) return err(Response.Status.BAD_REQUEST, v);
        return dao.update(e) ? Response.ok(e).build() : err(Response.Status.NOT_FOUND, "Etudiant introuvable : " + id);
    }

    @DELETE @Path("{id}")
    public Response delete(@PathParam("id") String id) throws SQLException {
        return dao.delete(id) ? Response.noContent().build() : err(Response.Status.NOT_FOUND, "Etudiant introuvable : " + id);
    }

    @GET @Path("{id}/bourse")
    public Response bourse(@PathParam("id") String id) throws Exception {
        if (dao.findById(id).isEmpty()) return err(Response.Status.NOT_FOUND, "Etudiant introuvable : " + id);
        return Response.ok(RmiGateway.service().verifierEligibiliteBourse(id)).build();
    }
}
