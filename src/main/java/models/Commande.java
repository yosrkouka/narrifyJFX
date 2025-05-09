package Models;

import java.util.Date;

public class Commande {
    private int id;
    private int idAcheteur;
    private Date dateCommande;
    private double total;
    private String adresseLivraison;
    private Date dateLivraisonEstimee;

    public Commande() {
    }

    public Commande(int id, int idAcheteur, Date dateCommande, double total, String adresseLivraison, Date dateLivraisonEstimee) {
        this.id = id;
        this.idAcheteur = idAcheteur;
        this.dateCommande = dateCommande;
        this.total = total;
        this.adresseLivraison = adresseLivraison;
        this.dateLivraisonEstimee = dateLivraisonEstimee;
    }

    public Commande(int idAcheteur, Date dateCommande, double total, String adresseLivraison, Date dateLivraisonEstimee) {
        this.idAcheteur = idAcheteur;
        this.dateCommande = dateCommande;
        this.total = total;
        this.adresseLivraison = adresseLivraison;
        this.dateLivraisonEstimee = dateLivraisonEstimee;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdAcheteur() {
        return idAcheteur;
    }

    public void setIdAcheteur(int idAcheteur) {
        this.idAcheteur = idAcheteur;
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(Date dateCommande) {
        this.dateCommande = dateCommande;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getAdresseLivraison() {
        return adresseLivraison;
    }

    public void setAdresseLivraison(String adresseLivraison) {
        this.adresseLivraison = adresseLivraison;
    }

    public Date getDateLivraisonEstimee() {
        return dateLivraisonEstimee;
    }

    public void setDateLivraisonEstimee(Date dateLivraisonEstimee) {
        this.dateLivraisonEstimee = dateLivraisonEstimee;
    }


    @Override
    public String toString() {
        return "Commande{" +
                "id=" + id +
                ", idAcheteur=" + idAcheteur +
                ", dateCommande=" + dateCommande +
                ", total=" + total +
                ", adresseLivraison='" + adresseLivraison + '\'' +
                ", dateLivraisonEstimee=" + dateLivraisonEstimee +
                '}';
    }
}

