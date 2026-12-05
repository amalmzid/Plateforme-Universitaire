package com.univ.universite.model;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Cours {
    @XmlAttribute public String id;
    @XmlAttribute public boolean optionnel;
    public String titre;
    public String departement;
    public int credits;
    public int semestre;
    public String enseignantRef;
}
