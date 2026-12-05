package com.univ.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiServer {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.createRegistry(AcademicRmiService.PORT);
        registry.rebind(AcademicRmiService.NAME, new AcademicRmiServiceImpl());
        System.out.println("RMI pret sur le port " + AcademicRmiService.PORT);
        Thread.currentThread().join();
    }
}
