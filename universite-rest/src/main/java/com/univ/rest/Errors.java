package com.univ.rest;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.rmi.RemoteException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Map;

public final class Errors {
    private Errors() {}

    public static Response err(Response.Status s, String msg) {
        return Response.status(s).entity(Map.of("erreur", msg)).build();
    }

    @Provider
    public static class Conflict implements ExceptionMapper<SQLIntegrityConstraintViolationException> {
        public Response toResponse(SQLIntegrityConstraintViolationException e) {
            return err(Response.Status.CONFLICT, "Contrainte de la base violee (doublon ou ressource liee) : " + e.getMessage());
        }
    }

    @Provider
    public static class Sql implements ExceptionMapper<SQLException> {
        public Response toResponse(SQLException e) {
            return err(Response.Status.INTERNAL_SERVER_ERROR, "Erreur base de donnees : " + e.getMessage());
        }
    }

    @Provider
    public static class Rmi implements ExceptionMapper<RemoteException> {
        public Response toResponse(RemoteException e) {
            return err(Response.Status.SERVICE_UNAVAILABLE, "Service RMI indisponible : " + e.getMessage());
        }
    }

    @Provider
    public static class BadValue implements ExceptionMapper<IllegalArgumentException> {
        public Response toResponse(IllegalArgumentException e) {
            return err(Response.Status.BAD_REQUEST, "Valeur invalide : " + e.getMessage());
        }
    }
}
