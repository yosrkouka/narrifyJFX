package models;
public class Enigme {
    private int id;
    private String description;
    private String reponseC;
    private String difficulte;
    private int points;
    private int storyId;

    // Constructeur
    public Enigme(int id, String description, String reponseC, String difficulte, int points, int storyId) {
        this.id = id;
        this.description = description;
        this.reponseC  = reponseC;
        this.difficulte = difficulte;
        this.points = points;
        this.storyId = storyId;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReponseC() { return reponseC; }
    public void setReponseC(String reponseC) { this.reponseC = reponseC; }

    public String getDifficulte() { return difficulte; }
    public void setDifficulte(String difficulte) { this.difficulte = difficulte; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getStoryId() { return storyId; }
    public void setStoryId(int storyId) { this.storyId = storyId; }
}
