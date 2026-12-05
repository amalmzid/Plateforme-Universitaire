package com.univ.soap;

import com.univ.universite.model.DateInscription;
import com.univ.universite.model.Etudiant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DbSource {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/universite_db?useUnicode=true&characterEncoding=UTF-8");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASS = System.getProperty("db.password", "");

    private DbSource() {}

    private static Connection cx() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static Etudiant map(ResultSet r) throws SQLException {
        Etudiant e = new Etudiant();
        e.id = r.getString("id");
        e.nom = r.getString("nom");
        e.prenom = r.getString("prenom");
        e.email = r.getString("email");
        e.filiere = r.getString("filiere");
        e.actif = r.getBoolean("actif");
        e.moyenne = r.getDouble("moyenne");
        LocalDate d = r.getDate("date_inscription").toLocalDate();
        e.dateInscription = new DateInscription();
        e.dateInscription.jour = d.getDayOfMonth();
        e.dateInscription.mois = d.getMonthValue();
        e.dateInscription.annee = d.getYear();
        return e;
    }

    public static List<Etudiant> etudiants() throws SQLException {
        List<Etudiant> l = new ArrayList<>();
        try (Connection c = cx(); ResultSet r = c.createStatement().executeQuery("SELECT * FROM etudiant ORDER BY id")) {
            while (r.next()) l.add(map(r));
        }
        return l;
    }

    public static Etudiant etudiant(String id) throws SQLException {
        try (Connection c = cx(); PreparedStatement p = c.prepareStatement("SELECT * FROM etudiant WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public static int totalCredits() throws SQLException {
        try (Connection c = cx(); ResultSet r = c.createStatement().executeQuery("SELECT COALESCE(SUM(credits),0) FROM cours_item")) {
            r.next();
            return r.getInt(1);
        }
    }
}
