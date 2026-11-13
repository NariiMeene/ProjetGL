package model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import util.ConnexionDB;

public class Voyage {
    private int codevoyage;
    private Date datedepart;
    private int duree;
    private int nbpersonneInscrite;
    private Time heuredepart;
    private double prix;
    private Bus bus; // association "utilise" : un voyage a un bus

    public Voyage() {}

    public Voyage(int codevoyage, Date datedepart, int duree, int nbpersonneInscrite,
                  Time heuredepart, double prix, Bus bus) {
        this.codevoyage = codevoyage;
        this.datedepart = datedepart;
        this.duree = duree;
        this.nbpersonneInscrite = nbpersonneInscrite;
        this.heuredepart = heuredepart;
        this.prix = prix;
        this.bus = bus;
    }

    // ----- Opérations du diagramme de classe -----

    // Inscrit un passager : vérifie la place, l'enregistre, puis fait +1
    public void inscrirePassager(int num) throws SQLException {
        if (!verifierDisponibilite()) {
            throw new IllegalStateException("Le voyage est complet");
        }
        try (Connection con = ConnexionDB.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(
                    "INSERT INTO Effectuer (num, codevoyage) VALUES (?, ?)");
                 PreparedStatement ps2 = con.prepareStatement(
                    "UPDATE Voyage SET nbpersonneInscrite = nbpersonneInscrite + 1 WHERE codevoyage = ?")) {
                ps1.setInt(1, num);
                ps1.setInt(2, codevoyage);
                ps1.executeUpdate();

                ps2.setInt(1, codevoyage);
                ps2.executeUpdate();

                con.commit();
                nbpersonneInscrite++;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Affecte un bus au voyage
    public void affecterBus(String matricule) throws SQLException {
        try (Connection con = ConnexionDB.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Voyage SET matricule = ? WHERE codevoyage = ?")) {
                ps.setString(1, matricule);
                ps.setInt(2, codevoyage);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM Bus WHERE matricule = ?")) {
                ps.setString(1, matricule);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        this.bus = new Bus(rs.getString("matricule"), rs.getString("marque"),
                                rs.getString("modele"), rs.getInt("nbplaces"),
                                rs.getString("etat"));
                    }
                }
            }
        }
    }

    // Places disponibles = places du bus - personnes inscrites
    public int calculerPlaceDisponible() {
        if (bus == null) return 0;
        return bus.getNbplaces() - nbpersonneInscrite;
    }

    // Vrai s'il reste au moins une place
    public boolean verifierDisponibilite() {
        return calculerPlaceDisponible() > 0;
    }

    // ----- Getters et setters -----
    public int getCodevoyage() { return codevoyage; }
    public void setCodevoyage(int codevoyage) { this.codevoyage = codevoyage; }

    public Date getDatedepart() { return datedepart; }
    public void setDatedepart(Date datedepart) { this.datedepart = datedepart; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public int getNbpersonneInscrite() { return nbpersonneInscrite; }
    public void setNbpersonneInscrite(int nbpersonneInscrite) { this.nbpersonneInscrite = nbpersonneInscrite; }

    public Time getHeuredepart() { return heuredepart; }
    public void setHeuredepart(Time heuredepart) { this.heuredepart = heuredepart; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public Bus getBus() { return bus; }
    public void setBus(Bus bus) { this.bus = bus; }
}