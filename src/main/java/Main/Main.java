package Main;

import Models.Acheteur;
import Models.Commande;
import Models.DetailCommande;
import Models.Produit;
import Services.AcheteurService;
import Services.CommandeService;
import Services.DetailCommandeService;
import Services.ProduitService;
import Utils.MyDB;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Connection connection = MyDB.getInstance().getConn();

        if (connection == null) {
            System.out.println("Failed to establish a database connection.");
            return;
        }
        AcheteurService acheteurService = new AcheteurService();
        ProduitService produitService = new ProduitService();
        CommandeService commandeService = new CommandeService();
        DetailCommandeService detailCommandeService = new DetailCommandeService();

    }
}