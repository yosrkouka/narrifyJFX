package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
public class User {
    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String mdp;
    private String numTel;
    private String adresse;
    private String photoProfil;
    private List<String> roles;
    private List<Story> stories;
    private List<Rating> ratings;
   // private List<Notification> notifications;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMdp() { return mdp; }
    public void setMdp(String mdp) { this.mdp = mdp; }

    public String getNumTel() { return numTel; }
    public void setNumTel(String numTel) { this.numTel = numTel; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getPhotoProfil() { return photoProfil; }
    public void setPhotoProfil(String photoProfil) { this.photoProfil = photoProfil; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public List<Story> getStories() { return stories; }
    public void setStories(List<Story> stories) { this.stories = stories; }

    public List<Rating> getRatings() { return ratings; }
    public void setRatings(List<Rating> ratings) { this.ratings = ratings; }

   // public List<Notification> getNotifications() { return notifications; }
    //public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }
}
