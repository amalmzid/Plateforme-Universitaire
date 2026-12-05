package com.univ.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.rmi.RemoteException;

@Path("statistiques")
@Produces(MediaType.APPLICATION_JSON)
public class StatistiquesResource {
    @GET
    public Response stats() throws RemoteException {
        return Response.ok(RmiGateway.service().calculerStatistiques()).build();
    }
}
