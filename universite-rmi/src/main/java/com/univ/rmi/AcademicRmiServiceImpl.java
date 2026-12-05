package com.univ.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;

public class AcademicRmiServiceImpl extends UnicastRemoteObject implements AcademicRmiService {
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/universite_db?useUnicode=true&characterEncoding=UTF-8");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASS = System.getProperty("db.password", "");

    public AcademicRmiServiceImpl() throws RemoteException {}

    private Connection cx() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static RemoteException wrap(SQLException e) {
        return new RemoteException("Erreur base de donnees : " + e.getMessage(), e);
    }

    @Override
    public StatistiquesUniv calculerStatistiques() throws RemoteException {
        StatistiquesUniv s = new StatistiquesUniv();
        try (Connection c = cx(); Statement st = c.createStatement()) {
            try (ResultSet r = st.executeQuery("SELECT COUNT(*), COALESCE(SUM(actif),0), COALESCE(AVG(moyenne),0), "
                    + "COALESCE(SUM(moyenne >= 10),0) FROM etudiant")) {
                r.next();
                s.effectif = r.getInt(1);
                s.actifs = r.getInt(2);
                s.moyenneGenerale = r.getDouble(3);
                s.tauxReussite = s.effectif == 0 ? 0 : 100.0 * r.getInt(4) / s.effectif;
            }
            try (ResultSet r = st.executeQuery("SELECT COALESCE(SUM(credits),0) FROM cours_item")) {
                r.next();
                s.totalCredits = r.getInt(1);
            }
        } catch (SQLException e) { throw wrap(e); }
        return s;
    }

    @Override
    public double calculerMoyenneFiliere(String filiere) throws RemoteException {
        try (Connection c = cx(); PreparedStatement p = c.prepareStatement("SELECT COALESCE(AVG(moyenne),0) FROM etudiant WHERE filiere=?")) {
            p.setString(1, filiere);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getDouble(1); }
        } catch (SQLException e) { throw wrap(e); }
    }

    @Override
    public ResultatBourse verifierEligibiliteBourse(String etudiantId) throws RemoteException {
        try (Connection c = cx(); PreparedStatement p = c.prepareStatement("SELECT moyenne, actif FROM etudiant WHERE id=?")) {
            p.setString(1, etudiantId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new RemoteException("Etudiant introuvable : " + etudiantId);
                ResultatBourse b = new ResultatBourse();
                b.etudiantId = etudiantId;
                b.moyenne = r.getDouble(1);
                b.actif = r.getBoolean(2);
                b.eligible = b.actif && b.moyenne >= 14.0;
                return b;
            }
        } catch (SQLException e) { throw wrap(e); }
    }

    @Override
    public int calculerChargeEnseignant(String enseignantId) throws RemoteException {
        try (Connection c = cx(); PreparedStatement p = c.prepareStatement("SELECT COALESCE(SUM(credits),0) FROM cours_item WHERE enseignant_id=?")) {
            p.setString(1, enseignantId);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        } catch (SQLException e) { throw wrap(e); }
    }
}
