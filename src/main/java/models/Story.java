package models;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;

public class Story {


    private int id;

    private String onlineId;
    private String title;


    private String author;


    private String description;


    private String coverPhoto;


    private Date publishDate;

    //@Column(nullable = false, length = 255)
    private String status = "Unfinished";

    //@Column(nullable = false, length = 255)
    private String genre;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters = new ArrayList<>();



    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "enigme_id", referencedColumnName = "id")
    private Enigme enigme;



    @ManyToOne
    @JoinColumn(name = "id")
    private User creator;



    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();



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

    public Date getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public List<Rating> getRatings() {
        return ratings;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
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
}