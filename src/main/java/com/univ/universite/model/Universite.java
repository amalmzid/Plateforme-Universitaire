package com.univ.universite.model;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.annotation.*;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "universite")
@XmlAccessorType(XmlAccessType.FIELD)
public class Universite {
    @XmlElementWrapper(name = "enseignants")
    @XmlElement(name = "enseignant")
    public List<Enseignant> enseignants = new ArrayList<>();

    @XmlElementWrapper(name = "cours")
    @XmlElement(name = "cours-item")
    public List<Cours> cours = new ArrayList<>();

    @XmlElementWrapper(name = "etudiants")
    @XmlElement(name = "etudiant")
    public List<Etudiant> etudiants = new ArrayList<>();

    public static Universite charger(InputStream in) throws JAXBException {
        return (Universite) JAXBContext.newInstance(Universite.class).createUnmarshaller().unmarshal(in);
    }

    public static Universite charger(String ressource) throws JAXBException {
        return charger(Universite.class.getClassLoader().getResourceAsStream(ressource));
    }
}
