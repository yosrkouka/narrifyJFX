package models;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
    private String status = "Unfinished";

    @Temporal(TemporalType.DATE)
    private Date publishDate;

    private String genre;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters = new ArrayList<>();

    @OneToOne(mappedBy = "storyId", cascade = CascadeType.ALL)
    private Enigme enigme;

    @ManyToOne
    @JoinColumn(name = "creator_id")
    private User creator;

    private int likes = 0;
    private int dislikes = 0;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RatingStory> ratings = new ArrayList<>();

    // Constructeur par défaut
    public Story() {}

    // Constructeur avec paramètres
    public Story(String title, String author, String description, String coverPhoto,
                 Date publishDate, String status, String genre, User creator) {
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

    @Override
    public String toString() {
        return title;
    }

    // Getters et setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOnlineId() {
        return onlineId;
    }

    public void setOnlineId(String onlineId) {
        this.onlineId = onlineId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverPhoto() {
        return coverPhoto;
    }

    public void setCoverPhoto(String coverPhoto) {
        this.coverPhoto = coverPhoto;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters;
    }

    public Enigme getEnigme() {
        return enigme;
    }

    public void setEnigme(Enigme enigme) {
        this.enigme = enigme;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public void setDislikes(int dislikes) {
        this.dislikes = dislikes;
    }

    public List<RatingStory> getRatings() {
        return ratings;
    }

    public void setRatings(List<RatingStory> ratings) {
        this.ratings = ratings;
    }
}
