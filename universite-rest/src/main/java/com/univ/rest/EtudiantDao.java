package com.univ.rest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EtudiantDao {

    private static Etudiant map(ResultSet r) throws SQLException {
        Etudiant e = new Etudiant();
        e.id = r.getString("id");
        e.nom = r.getString("nom");
        e.prenom = r.getString("prenom");
        e.email = r.getString("email");
        e.filiere = r.getString("filiere");
        e.dateInscription = r.getString("date_inscription");
        e.actif = r.getBoolean("actif");
        e.moyenne = r.getDouble("moyenne");
        return e;
    }

    public List<Etudiant> findAll() throws SQLException {
        List<Etudiant> l = new ArrayList<>();
        try (Connection c = Db.cx(); ResultSet r = c.createStatement().executeQuery("SELECT * FROM etudiant ORDER BY id")) {
            while (r.next()) l.add(map(r));
        }
        return l;
    }

    public Optional<Etudiant> findById(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("SELECT * FROM etudiant WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public void insert(Etudiant e) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO etudiant (id,nom,prenom,email,filiere,date_inscription,actif,moyenne) VALUES (?,?,?,?,?,?,?,?)")) {
            p.setString(1, e.id); p.setString(2, e.nom); p.setString(3, e.prenom); p.setString(4, e.email);
            p.setString(5, e.filiere); p.setDate(6, Date.valueOf(e.dateInscription)); p.setBoolean(7, e.actif);
            p.setDouble(8, e.moyenne);
            p.executeUpdate();
        }
    }

    public boolean update(Etudiant e) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "UPDATE etudiant SET nom=?,prenom=?,email=?,filiere=?,date_inscription=?,actif=?,moyenne=? WHERE id=?")) {
            p.setString(1, e.nom); p.setString(2, e.prenom); p.setString(3, e.email); p.setString(4, e.filiere);
            p.setDate(5, Date.valueOf(e.dateInscription)); p.setBoolean(6, e.actif); p.setDouble(7, e.moyenne);
            p.setString(8, e.id);
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("DELETE FROM etudiant WHERE id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        }
    }
}
