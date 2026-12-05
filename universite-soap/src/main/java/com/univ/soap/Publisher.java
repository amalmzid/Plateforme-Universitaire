package com.univ.soap;

import jakarta.xml.ws.Endpoint;

public class Publisher {
    public static void main(String[] args) {
        String url = "http://localhost:8081/universite";
        Endpoint.publish(url, new UniversiteServiceImpl());
        System.out.println("WSDL : " + url + "?wsdl");
    }
}
