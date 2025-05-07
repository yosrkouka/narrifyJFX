package models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;

public class User {
    private int id;
    private String nom;
    private String Lastname;
    private String email;
    private String mdp;
    private String adr;
    private String pdp;
    private String numTel;
    private String secretKey; // For 2FA
    private String role; // Added role field

    // Constructors
    public User() {}

    public User(int id, String nom, String Lastname, String email, String mdp, String adr, String pdp, String numTel, String secretKey, String role) {
        this.id = id;
        this.nom = nom;
        this.Lastname = Lastname;
        this.email = email;
        this.mdp = mdp;
        this.adr = adr;
        this.pdp = pdp;
        this.numTel = numTel;
        this.secretKey = secretKey;
        this.role = role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLastname() {
        return Lastname;
    }

    public void setLastname(String Lastname) {
        this.Lastname = Lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMdp() {
        return mdp;
    }

    public void setMdp(String mdp) {
        this.mdp = mdp;
    }

    public String getAdr() {
        return adr;
    }

    public void setAdr(String adr) {
        this.adr = adr;
    }

    public String getPdp() {
        return pdp;
    }

    public void setPdp(String pdp) {
        this.pdp = pdp;
    }

    public String getNumTel() {
        return numTel;
    }

    public void setNumTel(String numTel) {
        this.numTel = numTel;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return nom + " " + Lastname;
    }



}
