package services;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import models.Recompense;
import models.Enigme;

import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RecompensePDFService {
    private static final String PDF_DIRECTORY = "recompenses_pdf/";
    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD);
    private static final Font SUBTITLE_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 12);
    private static final Font TABLE_HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);

    public String generateRecompensePDF(Recompense recompense) {
        try {
            // Créer le répertoire s'il n'existe pas
            File directory = new File(PDF_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Créer le nom du fichier
            String fileName = PDF_DIRECTORY + "recompense_" + recompense.getId() + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));

            document.open();

            // Ajouter le titre
            Paragraph title = new Paragraph("Certificat de Récompense", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Ajouter l'image du logo (si disponible)
            try {
                Image logo = Image.getInstance("src/main/resources/images/logo.png");
                logo.scaleToFit(100, 100);
                logo.setAlignment(Element.ALIGN_CENTER);
                document.add(logo);
            } catch (Exception e) {
                System.out.println("Logo non trouvé, continuation sans logo");
            }

            // Ajouter les informations de la récompense
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Félicitations !", SUBTITLE_FONT));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Vous avez résolu l'énigme avec succès et gagné la récompense suivante :", NORMAL_FONT));
            document.add(new Paragraph(" "));

            // Type de récompense
            Paragraph typeRecompense = new Paragraph("Type de récompense : " + recompense.getTypeRecompense(), NORMAL_FONT);
            typeRecompense.setIndentationLeft(20);
            document.add(typeRecompense);

            // Date d'expiration
            String dateExpiration = recompense.getDateExpiration().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paragraph expiration = new Paragraph("Date d'expiration : " + dateExpiration, NORMAL_FONT);
            expiration.setIndentationLeft(20);
            document.add(expiration);

            // Ajouter l'énigme résolue
            Enigme enigme = recompense.getEnigme();
            if (enigme != null) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Énigme résolue :", SUBTITLE_FONT));
                document.add(new Paragraph(enigme.getDescription(), NORMAL_FONT));
            }

            // Ajouter un espacement
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // Ajouter une signature
            Paragraph signature = new Paragraph("Signature", NORMAL_FONT);
            signature.setAlignment(Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();
            return fileName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String generateAllRecompensesPDF(List<Recompense> recompenses) {
        try {
            // Créer le répertoire s'il n'existe pas
            File directory = new File(PDF_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Créer le nom du fichier
            String fileName = PDF_DIRECTORY + "liste_recompenses.pdf";
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(fileName));

            document.open();

            // Ajouter le titre
            Paragraph title = new Paragraph("Liste des Récompenses", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Créer un tableau pour afficher les récompenses
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(20f);
            table.setSpacingAfter(20f);

            // Ajouter les en-têtes du tableau
            table.addCell(new Phrase("ID", TABLE_HEADER_FONT));
            table.addCell(new Phrase("Type de Récompense", TABLE_HEADER_FONT));
            table.addCell(new Phrase("Date d'Expiration", TABLE_HEADER_FONT));
            table.addCell(new Phrase("Énigme Associée", TABLE_HEADER_FONT));

            // Ajouter les données des récompenses
            for (Recompense recompense : recompenses) {
                table.addCell(new Phrase(String.valueOf(recompense.getId()), NORMAL_FONT));
                table.addCell(new Phrase(recompense.getTypeRecompense(), NORMAL_FONT));
                
                String dateExpiration = recompense.getDateExpiration().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                table.addCell(new Phrase(dateExpiration, NORMAL_FONT));
                
                Enigme enigme = recompense.getEnigme();
                String enigmeDescription = (enigme != null) ? enigme.getDescription() : "Aucune énigme";
                table.addCell(new Phrase(enigmeDescription, NORMAL_FONT));
            }

            document.add(table);

            // Ajouter des statistiques
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Statistiques :", SUBTITLE_FONT));
            document.add(new Paragraph("Nombre total de récompenses : " + recompenses.size(), NORMAL_FONT));
            
            // Compter les récompenses par type
            long recompensesExpirees = recompenses.stream()
                .filter(r -> r.getDateExpiration().isBefore(java.time.LocalDate.now()))
                .count();
            document.add(new Paragraph("Récompenses expirées : " + recompensesExpirees, NORMAL_FONT));
            document.add(new Paragraph("Récompenses actives : " + (recompenses.size() - recompensesExpirees), NORMAL_FONT));

            // Ajouter la date de génération
            document.add(new Paragraph(" "));
            String dateGeneration = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            document.add(new Paragraph("Document généré le : " + dateGeneration, NORMAL_FONT));

            document.close();
            return fileName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
} 