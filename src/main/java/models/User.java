package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
public class User {
    private Integer id;
    private String nom;

    public User(Integer id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
