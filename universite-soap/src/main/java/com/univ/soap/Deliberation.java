package com.univ.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Deliberation {
    public String idEtudiant;
    public double moyenne;
    public boolean admis;
    public String mention;
    public int credits;

    public Deliberation() {}
}
