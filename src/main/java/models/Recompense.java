package models;
public class Recompense {
    private int id;
    private int enigmeId;
    private String typeRecompense;
    private String dateExpiration; // ou LocalDate si tu veux utiliser java.time

    // Constructeur
    public Recompense(int id, int enigmeId, String typeRecompense, String dateExpiration) {
        this.id = id;
        this.enigmeId = enigmeId;
        this.typeRecompense = typeRecompense;
        this.dateExpiration = dateExpiration;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEnigmeId() { return enigmeId; }
    public void setEnigmeId(int enigmeId) { this.enigmeId = enigmeId; }

    public String getTypeRecompense() { return typeRecompense; }
    public void setTypeRecompense(String typeRecompense) { this.typeRecompense = typeRecompense; }

    public String getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(String dateExpiration) { this.dateExpiration = dateExpiration; }
}
