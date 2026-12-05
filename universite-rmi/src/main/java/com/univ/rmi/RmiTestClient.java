package com.univ.rmi;

import java.rmi.registry.LocateRegistry;

public class RmiTestClient {
    public static void main(String[] args) throws Exception {
        AcademicRmiService s = (AcademicRmiService) LocateRegistry.getRegistry("localhost", AcademicRmiService.PORT)
                .lookup(AcademicRmiService.NAME);
        StatistiquesUniv st = s.calculerStatistiques();
        System.out.println("Effectif=" + st.effectif + " actifs=" + st.actifs + " moyenne=" + st.moyenneGenerale
                + " reussite=" + st.tauxReussite + "% credits=" + st.totalCredits);
        System.out.println("Moyenne Genie Logiciel = " + s.calculerMoyenneFiliere("Génie Logiciel"));
        System.out.println("Bourse S001 = " + s.verifierEligibiliteBourse("S001").eligible);
        System.out.println("Charge E001 = " + s.calculerChargeEnseignant("E001"));
    }
}
