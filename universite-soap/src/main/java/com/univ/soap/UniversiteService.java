package com.univ.soap;

import com.univ.universite.model.Etudiant;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

import java.util.List;

@WebService(name = "UniversiteService", targetNamespace = "http://univ.com/soap")
public interface UniversiteService {

    @WebMethod
    List<Etudiant> listerEtudiants();

    @WebMethod
    Etudiant getEtudiant(@WebParam(name = "id") String id) throws UniversiteFault;

    @WebMethod
    Deliberation deliberer(@WebParam(name = "id") String id) throws UniversiteFault;

    @WebMethod
    List<String> xpath(@WebParam(name = "expression") String expression) throws UniversiteFault;

    @WebMethod
    String validerEtImporterXml(@WebParam(name = "xml") String xml) throws ValidationFault;
}
