package com.univ.soap;

import jakarta.xml.ws.WebFault;

@WebFault(name = "UniversiteFault")
public class UniversiteFault extends Exception {
    public UniversiteFault(String message) { super(message); }
}
