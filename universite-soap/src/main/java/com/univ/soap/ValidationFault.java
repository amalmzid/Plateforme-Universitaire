package com.univ.soap;

import jakarta.xml.ws.WebFault;

@WebFault(name = "ValidationFault")
public class ValidationFault extends Exception {
    public ValidationFault(String message) { super(message); }
}
