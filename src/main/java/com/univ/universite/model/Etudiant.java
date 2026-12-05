package com.univ.universite.model;

import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Etudiant {
    @XmlAttribute public String id;
    @XmlAttribute public boolean actif;
    public String nom;
    public String prenom;
    public String email;
    public String filiere;
    public DateInscription dateInscription;
    public double moyenne;
}
