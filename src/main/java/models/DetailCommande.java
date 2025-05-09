package Models;

public class DetailCommande {
        private int id;
        private int idCommande;
        private int idProduit;
        private double prix;
        private int quantite;
        private String nomProduit; // Temporary field for product name
        private double prixUnitaire; // Temporary field for unit price
        private double prixTotal; // Temporary field for total price

        public String getNomProduit() {
            return nomProduit;
        }

        public void setNomProduit(String nomProduit) {
            this.nomProduit = nomProduit;
        }

        public double getPrixUnitaire() {
            return prixUnitaire;
        }

        public void setPrixUnitaire(double prixUnitaire) {
            this.prixUnitaire = prixUnitaire;
        }

        public double getPrixTotal() {
            return prixTotal;
        }

        public void setPrixTotal(double prixTotal) {
            this.prixTotal = prixTotal;
        }
        public DetailCommande() {}

        public DetailCommande(int id, int idCommande, int idProduit, double prix, int quantite) {
            this.id = id;
            this.idCommande = idCommande;
            this.idProduit = idProduit;
            this.prix = prix;
            this.quantite = quantite;
        }

    public DetailCommande(int idCommande, int idProduit, double prix, int quantite) {
        this.idCommande = idCommande;
        this.idProduit = idProduit;
        this.prix = prix;
        this.quantite = quantite;
    }


    public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getIdCommande() { return idCommande; }
        public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

        public double getPrix() { return prix; }
        public void setPrix(double prix) { this.prix = prix; }

        public int getQuantite() { return quantite; }
        public void setQuantite(int quantite) { this.quantite = quantite; }

        @Override
        public String toString() {
            return "DetailsCommande{" +
                    "id=" + id +
                    ", idCommande=" + idCommande +
                    ", idProduit=" + idProduit +
                    ", prix=" + prix +
                    ", quantite=" + quantite +
                    '}';
        }
    }
