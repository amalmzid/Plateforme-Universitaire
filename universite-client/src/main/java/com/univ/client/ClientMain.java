package com.univ.client;

import com.univ.client.gen.Deliberation;
import com.univ.client.gen.Etudiant;
import com.univ.client.gen.UniversiteFault_Exception;
import com.univ.client.gen.UniversiteService;
import com.univ.client.gen.UniversiteService_Service;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        UniversiteService port = new UniversiteService_Service().getUniversiteServiceImplPort();
        for (Etudiant e : port.listerEtudiants())
            System.out.println(e.getId() + " " + e.getNom() + " " + e.getMoyenne());
        Deliberation d = port.deliberer("S001");
        System.out.println("S001 -> admis=" + d.isAdmis() + ", mention=" + d.getMention());
        try {
            port.getEtudiant("X999");
        } catch (UniversiteFault_Exception f) {
            System.out.println("SOAP Fault : " + f.getMessage());
        }
    }
}
