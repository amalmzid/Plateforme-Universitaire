package com.univ.rest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnseignantDao {

    private static Enseignant map(ResultSet r) throws SQLException {
        Enseignant e = new Enseignant();
        e.id = r.getString("id");
        e.nom = r.getString("nom");
        e.prenom = r.getString("prenom");
        e.departement = r.getString("departement");
        e.grade = r.getString("grade");
        return e;
    }

    public List<Enseignant> findAll() throws SQLException {
        List<Enseignant> l = new ArrayList<>();
        try (Connection c = Db.cx(); ResultSet r = c.createStatement().executeQuery("SELECT * FROM enseignant ORDER BY id")) {
            while (r.next()) l.add(map(r));
        }
        return l;
    }

    public Optional<Enseignant> findById(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("SELECT * FROM enseignant WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public void insert(Enseignant e) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO enseignant (id,nom,prenom,departement,grade) VALUES (?,?,?,?,?)")) {
            p.setString(1, e.id); p.setString(2, e.nom); p.setString(3, e.prenom);
            p.setString(4, e.departement); p.setString(5, e.grade);
            p.executeUpdate();
        }
    }

    public boolean update(Enseignant e) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "UPDATE enseignant SET nom=?,prenom=?,departement=?,grade=? WHERE id=?")) {
            p.setString(1, e.nom); p.setString(2, e.prenom); p.setString(3, e.departement);
            p.setString(4, e.grade); p.setString(5, e.id);
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("DELETE FROM enseignant WHERE id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        }
    }
}
