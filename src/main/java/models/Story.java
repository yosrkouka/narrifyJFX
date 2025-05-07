
package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;


import jakarta.persistence.*;
import java.util.Date;

@Entity
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;


    private String onlineId;

    private String title;
    private String author;
    private String description;
    private String coverPhoto;
        //@Column(nullable = false, length = 255)
    private String status = "Unfinished";
    @Temporal(TemporalType.DATE)
    private Date publishDate;
    

    private String genre;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters = new ArrayList<>();



    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "enigme_id", referencedColumnName = "id")
    private Enigme enigme;



    @ManyToOne
    @JoinColumn(name = "id")
    private User creator;
    
    private int likes;
    private int dislikes;

    @OneToOne(mappedBy = "story", cascade = CascadeType.ALL)
    private Enigme enigme;




    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    // Constructeurs
    public Story() {}


    public Story(String title, String author, String description, String cover_photo, 
                Date publish_date, String status, String genre, User creator) {


    private int likes = 0;

    private int dislikes = 0;

    // Constructors
    public Story() {
    }
    @Override
    public String toString() {
        return title; // ou toute autre info utile
    }

    public String getOnlineId() {
        return onlineId;
    }

    public void setOnlineId(String onlineId) {
        this.onlineId = onlineId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.coverPhoto = coverPhoto;
        this.publishDate = publishDate;
        this.status = status;
        this.genre = genre;
        this.creator = creator;
        this.likes = 0;
        this.dislikes = 0;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getCoverPhoto() {
        return coverPhoto;
    }

    public void setCoverPhoto(String coverPhoto) {
        this.coverPhoto = coverPhoto;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public User getCreator() {
        return creator;
    }

    public void setCreatorId(User creator) {
        this.creator = creator;
    }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public int getDislikes() { return dislikes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }

    public Enigme getEnigme() { return enigme; }
    public void setEnigme(Enigme enigme) { this.enigme = enigme; }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters;
    }
}