package com.univ.rest;

import com.univ.rmi.AcademicRmiService;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

public final class RmiGateway {
    private RmiGateway() {}

    public static AcademicRmiService service() throws RemoteException {
        try {
            return (AcademicRmiService) LocateRegistry.getRegistry("localhost", AcademicRmiService.PORT)
                    .lookup(AcademicRmiService.NAME);
        } catch (java.rmi.NotBoundException e) {
            throw new RemoteException("service non enregistre", e);
        }
    }
}
