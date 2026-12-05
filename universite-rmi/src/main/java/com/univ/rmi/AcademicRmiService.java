package com.univ.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AcademicRmiService extends Remote {
    String NAME = "AcademicRmiService";
    int PORT = 1099;

    StatistiquesUniv calculerStatistiques() throws RemoteException;

    double calculerMoyenneFiliere(String filiere) throws RemoteException;

    ResultatBourse verifierEligibiliteBourse(String etudiantId) throws RemoteException;

    int calculerChargeEnseignant(String enseignantId) throws RemoteException;
}
