package com.univ.rest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CoursDao {

    private static Cours map(ResultSet r) throws SQLException {
        Cours c = new Cours();
        c.id = r.getString("id");
        c.titre = r.getString("titre");
        c.departement = r.getString("departement");
        c.credits = r.getInt("credits");
        c.semestre = r.getInt("semestre");
        c.optionnel = r.getBoolean("optionnel");
        c.enseignantId = r.getString("enseignant_id");
        return c;
    }

    public List<Cours> findAll() throws SQLException {
        List<Cours> l = new ArrayList<>();
        try (Connection c = Db.cx(); ResultSet r = c.createStatement().executeQuery("SELECT * FROM cours_item ORDER BY id")) {
            while (r.next()) l.add(map(r));
        }
        return l;
    }

    public Optional<Cours> findById(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("SELECT * FROM cours_item WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public void insert(Cours k) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO cours_item (id,titre,departement,credits,semestre,optionnel,enseignant_id) VALUES (?,?,?,?,?,?,?)")) {
            p.setString(1, k.id); p.setString(2, k.titre); p.setString(3, k.departement);
            p.setInt(4, k.credits); p.setInt(5, k.semestre); p.setBoolean(6, k.optionnel); p.setString(7, k.enseignantId);
            p.executeUpdate();
        }
    }

    public boolean update(Cours k) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement(
                "UPDATE cours_item SET titre=?,departement=?,credits=?,semestre=?,optionnel=?,enseignant_id=? WHERE id=?")) {
            p.setString(1, k.titre); p.setString(2, k.departement); p.setInt(3, k.credits);
            p.setInt(4, k.semestre); p.setBoolean(5, k.optionnel); p.setString(6, k.enseignantId); p.setString(7, k.id);
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws SQLException {
        try (Connection c = Db.cx(); PreparedStatement p = c.prepareStatement("DELETE FROM cours_item WHERE id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        }
    }
}
