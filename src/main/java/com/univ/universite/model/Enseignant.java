package com.univ.universite.model;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Enseignant {
    @XmlAttribute public String id;
    public String nom;
    public String prenom;
    public String departement;
    public String grade;
}
