package models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private int id;
    private String titre;
    private String type_evenement;
    private String description;
    private LocalDateTime date;
    private String lieu;
    private int nbr_participant;
    private double collect_objectif;
    
    // List of donations associated with this event
    private List<models.Donation> donations = new ArrayList<>();

    private double progress;

    public Event() {
    }

    public Event(String titre, String type_evenement, String description, LocalDateTime date, String lieu, int nbr_participant, double collect_objectif) {
        this.titre = titre;
        this.type_evenement = type_evenement;
        this.description = description;
        this.date = date;
        this.lieu = lieu;
        this.nbr_participant = nbr_participant;
        this.collect_objectif = collect_objectif;
    }

    public Event(int id, String titre, String type_evenement, String description, LocalDateTime date, String lieu, int nbr_participant, double collect_objectif) {
        this.id = id;
        this.titre = titre;
        this.type_evenement = type_evenement;
        this.description = description;
        this.date = date;
        this.lieu = lieu;
        this.nbr_participant = nbr_participant;
        this.collect_objectif = collect_objectif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getType_evenement() {
        return type_evenement;
    }

    public void setType_evenement(String type_evenement) {
        this.type_evenement = type_evenement;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public int getNbr_participant() {
        return nbr_participant;
    }

    public void setNbr_participant(int nbr_participant) {
        this.nbr_participant = nbr_participant;
    }

    public double getCollect_objectif() {
        return collect_objectif;
    }

    public void setCollect_objectif(double collect_objectif) {
        this.collect_objectif = collect_objectif;
    }

    public List<models.Donation> getDonations() {
        return donations;
    }

    public void setDonations(List<models.Donation> donations) {
        this.donations = donations;
    }
    
    public void addDonation(models.Donation donation) {
        this.donations.add(donation);
        donation.setEvent(this);
    }
    
    public void removeDonation(models.Donation donation) {
        this.donations.remove(donation);
    }

    public double getProgress() {
        if (collect_objectif == 0) return 0;
        double totalCollected = donations.stream()
                .mapToDouble(Donation::getMontant)
                .sum();
        return (totalCollected / collect_objectif) * 100;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", type_evenement='" + type_evenement + '\'' +
                ", description='" + description + '\'' +
                ", date=" + date +
                ", lieu='" + lieu + '\'' +
                ", nbr_participant=" + nbr_participant +
                ", collect_objectif=" + collect_objectif +
                '}';
    }
} 