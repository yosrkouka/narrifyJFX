package models;

import java.time.LocalDateTime;

public class Donation {
    private int id;
    private int event_id;
    private String type_don;
    private double montant;
    private String message;
    private LocalDateTime date_don;
    
    // Reference to the associated Event
    private models.Event event;

    public Donation() {
    }

    public Donation(int event_id, String type_don, double montant, String message, LocalDateTime date_don) {
        this.event_id = event_id;
        this.type_don = type_don;
        this.montant = montant;
        this.message = message;
        this.date_don = date_don;
    }

    public Donation(int id, int event_id, String type_don, double montant, String message, LocalDateTime date_don) {
        this.id = id;
        this.event_id = event_id;
        this.type_don = type_don;
        this.montant = montant;
        this.message = message;
        this.date_don = date_don;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEvent_id() {
        return event_id;
    }

    public void setEvent_id(int event_id) {
        this.event_id = event_id;
    }

    public String getType_don() {
        return type_don;
    }

    public void setType_don(String type_don) {
        this.type_don = type_don;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDate_don() {
        return date_don;
    }

    public void setDate_don(LocalDateTime date_don) {
        this.date_don = date_don;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
        if (event != null) {
            this.event_id = event.getId();
        }
    }

    @Override
    public String toString() {
        return "Donation{" +
                "id=" + id +
                ", event_id=" + event_id +
                ", type_don='" + type_don + '\'' +
                ", montant=" + montant +
                ", message='" + message + '\'' +
                ", date_don=" + date_don +
                '}';
    }
} 