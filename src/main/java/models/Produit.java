package Models;

public class Produit {
    private int id;
    private String nom;
    private String description;
    private double prix;
    private String categorie;
    private int quantite;
    private String image;
    private int total_sold;

    public Produit() {
    }

    public Produit(int id, String nom, String description, double prix, String categorie, int quantite, String image) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.categorie = categorie;
        this.quantite = quantite;
        this.image = image;
    }

    public Produit(int id, String nom, String description, double prix, String categorie, int quantite, String image , int total_sold) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.categorie = categorie;
        this.quantite = quantite;
        this.image = image;
        this.total_sold = total_sold;
    }

    public Produit(String nom, String description, double prix, String categorie, int quantite, String image) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.categorie = categorie;
        this.quantite = quantite;
        this.image = image;
    }

    public int getTotal_sold() {
        return total_sold;
    }

    public void setTotal_sold(int total_sold) {
        this.total_sold = total_sold;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Produit{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                ", prix=" + prix +
                ", categorie='" + categorie + '\'' +
                ", quantite=" + quantite +
                ", image='" + image + '\'' +
                '}';
    }
}

