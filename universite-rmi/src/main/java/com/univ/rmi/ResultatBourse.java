package com.univ.rmi;

import java.io.Serializable;

public class ResultatBourse implements Serializable {
    private static final long serialVersionUID = 1L;
    public String etudiantId;
    public double moyenne;
    public boolean actif;
    public boolean eligible;
}
