
package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

 package models;

import jakarta.persistence.*;
import java.util.Date;

@Entity
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String title;
    private String author;
    private String description;
    private String cover_photo;
        //@Column(nullable = false, length = 255)
    private String status = "Unfinished";
    @Temporal(TemporalType.DATE)
    private Date publish_date;
    

    private String genre;
    
    @Column(name = "creator_id")
    private int creatorId;
    
    private int likes;
    private int dislikes;

    @OneToOne(mappedBy = "story", cascade = CascadeType.ALL)
    private Enigme enigme;

    
    //@OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters = new ArrayList<>();
    private List<Rating> ratings = new ArrayList<>();

    // Constructeurs
    public Story() {}

    public Story(String title, String author, String description, String cover_photo, 
                Date publish_date, String status, String genre, int creatorId) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.cover_photo = cover_photo;
        this.publish_date = publish_date;
        this.status = status;
        this.genre = genre;
        this.creatorId = creatorId;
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

    public String getCover_photo() { return cover_photo; }
    public void setCover_photo(String cover_photo) { this.cover_photo = cover_photo; }

    public Date getPublish_date() { return publish_date; }
    public void setPublish_date(Date publish_date) { this.publish_date = publish_date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getCreatorId() { return creatorId; }
    public void setCreatorId(int creatorId) { this.creatorId = creatorId; }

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