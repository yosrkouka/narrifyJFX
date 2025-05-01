package models;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Recompense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne
    @JoinColumn(name = "enigme_id", referencedColumnName = "id")
    private Enigme enigme;

    private String typeRecompense;

    private LocalDate dateExpiration;

    // Constructeurs
    public Recompense() {}

    public Recompense(Enigme enigme, String typeRecompense, LocalDate dateExpiration) {
        this.enigme = enigme;
        this.typeRecompense = typeRecompense;
        this.dateExpiration = dateExpiration;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return "Énigme #" + id;
    }

    public Enigme getEnigme() { return enigme; }
    public void setEnigme(Enigme enigme) { this.enigme = enigme; }

    public String getTypeRecompense() { return typeRecompense; }
    public void setTypeRecompense(String typeRecompense) { this.typeRecompense = typeRecompense; }

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }
}