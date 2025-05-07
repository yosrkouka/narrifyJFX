package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
public class Enigme {
    private Integer id;
    private String description;
    private String reponseC;
    private Integer difficulte;
    private Integer points;
   // private List<Recompense> idRecompense;
   @OneToOne(mappedBy = "enigme")
   private Story story;


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReponseC() { return reponseC; }
    public void setReponseC(String reponseC) { this.reponseC = reponseC; }

    public Integer getDifficulte() { return difficulte; }
    public void setDifficulte(Integer difficulte) { this.difficulte = difficulte; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

  //  public List<Recompense> getIdRecompense() { return idRecompense; }
    //public void setIdRecompense(List<Recompense> idRecompense) { this.idRecompense = idRecompense; }

    public Story getStory() { return story; }
    public void setStory(Story story) { this.story = story; }
}
