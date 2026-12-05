package com.univ.soap;

import com.univ.universite.XPathQueries;
import com.univ.universite.model.Cours;
import com.univ.universite.model.Etudiant;
import com.univ.universite.model.Universite;
import jakarta.jws.WebService;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@WebService(endpointInterface = "com.univ.soap.UniversiteService", serviceName = "UniversiteService",
        targetNamespace = "http://univ.com/soap")
public class UniversiteServiceImpl implements UniversiteService {

    private static final String XML = "universite.xml";
    private static final String XSD = "universite.xsd";

    private Universite charger() {
        try {
            return Universite.charger(XML);
        } catch (Exception ex) {
            throw new RuntimeException("Lecture de " + XML + " impossible", ex);
        }
    }

    @Override
    public List<Etudiant> listerEtudiants() {
        try {
            return DbSource.etudiants();
        } catch (Exception e) {
            return charger().etudiants;
        }
    }

    @Override
    public Etudiant getEtudiant(String id) throws UniversiteFault {
        try {
            Etudiant e = DbSource.etudiant(id);
            if (e != null) return e;
        } catch (Exception ignored) { }
        return charger().etudiants.stream().filter(s -> s.id.equals(id)).findFirst()
                .orElseThrow(() -> new UniversiteFault("Etudiant introuvable : " + id));
    }

    private int totalCredits() {
        try {
            return DbSource.totalCredits();
        } catch (Exception e) {
            return charger().cours.stream().mapToInt((Cours c) -> c.credits).sum();
        }
    }

    @Override
    public Deliberation deliberer(String id) throws UniversiteFault {
        Etudiant s = getEtudiant(id);
        Deliberation d = new Deliberation();
        d.idEtudiant = s.id;
        d.moyenne = s.moyenne;
        d.admis = s.moyenne >= 10;
        d.mention = s.moyenne >= 16 ? "Tres bien" : s.moyenne >= 14 ? "Bien" : s.moyenne >= 12 ? "Assez bien"
                : s.moyenne >= 10 ? "Passable" : "Ajourne";
        d.credits = d.admis ? totalCredits() : 0;
        return d;
    }

    @Override
    public List<String> xpath(String expression) throws UniversiteFault {
        try {
            XPathQueries q = new XPathQueries(XML);
            try {
                return q.evaluer(expression);
            } catch (Exception notNodeSet) {
                return List.of(String.valueOf(q.evaluerNombre(expression)));
            }
        } catch (Exception e) {
            throw new UniversiteFault("Expression XPath invalide : " + e.getMessage());
        }
    }

    @Override
    public String validerEtImporterXml(String xml) throws ValidationFault {
        List<String> erreurs = new ArrayList<>();
        try {
            Validator v = javax.xml.validation.SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(new StreamSource(getClass().getClassLoader().getResourceAsStream(XSD))).newValidator();
            v.setErrorHandler(new ErrorHandler() {
                public void warning(SAXParseException e) { erreurs.add("ligne " + e.getLineNumber() + " : " + e.getMessage()); }
                public void error(SAXParseException e) { erreurs.add("ligne " + e.getLineNumber() + " : " + e.getMessage()); }
                public void fatalError(SAXParseException e) throws SAXException { erreurs.add("ligne " + e.getLineNumber() + " : " + e.getMessage()); throw e; }
            });
            try {
                v.validate(new StreamSource(new StringReader(xml)));
            } catch (SAXParseException fatal) { /* deja enregistree */ }
        } catch (Exception e) {
            erreurs.add(e.getMessage());
        }
        if (!erreurs.isEmpty()) throw new ValidationFault(String.join(" | ", erreurs));
        try {
            Universite u = Universite.charger(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            return "VALIDE : " + u.enseignants.size() + " enseignants, " + u.cours.size() + " cours, "
                    + u.etudiants.size() + " etudiants importes";
        } catch (Exception e) {
            throw new ValidationFault(e.getMessage());
        }
    }
}
