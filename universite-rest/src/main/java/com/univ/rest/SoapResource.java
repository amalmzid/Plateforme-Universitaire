package com.univ.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.univ.rest.Errors.err;

@Path("soap")
@Produces(MediaType.APPLICATION_JSON)
public class SoapResource {
    private static final String ENDPOINT = System.getProperty("soap.url", "http://localhost:8081/universite");

    private static Document call(String operation, String params) throws Exception {
        String envelope = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body><n:" + operation
                + " xmlns:n=\"http://univ.com/soap\">" + params + "</n:" + operation + "></s:Body></s:Envelope>";
        HttpResponse<byte[]> r = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(ENDPOINT))
                .header("Content-Type", "text/xml; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(envelope, StandardCharsets.UTF_8)).build(),
                HttpResponse.BodyHandlers.ofByteArray());
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(r.body()));
    }

    private static String fault(Document d) {
        NodeList nl = d.getElementsByTagName("faultstring");
        return nl.getLength() == 0 ? null : nl.item(0).getTextContent();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static Response unavailable(Exception e) {
        return err(Response.Status.SERVICE_UNAVAILABLE, "Service SOAP indisponible : " + e.getMessage());
    }

    @GET @Path("deliberation/{id}")
    public Response deliberation(@PathParam("id") String id) {
        try {
            Document d = call("deliberer", "<id>" + escape(id) + "</id>");
            String f = fault(d);
            if (f != null) return err(Response.Status.NOT_FOUND, f);
            Map<String, String> m = new LinkedHashMap<>();
            NodeList kids = ((Element) d.getElementsByTagName("return").item(0)).getChildNodes();
            for (int i = 0; i < kids.getLength(); i++) {
                Node n = kids.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) m.put(n.getNodeName(), n.getTextContent());
            }
            return Response.ok(m).build();
        } catch (Exception e) {
            return unavailable(e);
        }
    }

    @POST @Path("valider-xml")
    @Consumes({MediaType.TEXT_PLAIN, MediaType.APPLICATION_XML, MediaType.TEXT_XML})
    public Response validerXml(String xml) {
        try {
            Document d = call("validerEtImporterXml", "<xml>" + escape(xml) + "</xml>");
            String f = fault(d);
            if (f != null) return err(Response.Status.BAD_REQUEST, f);
            return Response.ok(Map.of("resultat", d.getElementsByTagName("return").item(0).getTextContent())).build();
        } catch (Exception e) {
            return unavailable(e);
        }
    }
}
