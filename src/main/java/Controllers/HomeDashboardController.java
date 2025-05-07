package Controllers;

import Controllers.APIs.AdminClient;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.net.URI;
import java.net.URISyntaxException;

public class HomeDashboardController {

    @FXML
    private TextArea dm;

    @FXML
    private Button sendbtn;
    @FXML
    private VBox messagePane;
    @FXML
    void sendDM() throws InterruptedException, URISyntaxException {
        AdminClient client = new AdminClient(new URI("ws://localhost:8887"));
        client.connectBlocking(); // Connect synchronously

        String message = dm.getText().trim();
        if (!message.isEmpty()) {
            client.sendMessage(message);

            // Utiliser un Label au lieu de Text
            javafx.scene.control.Label sentMessage = new javafx.scene.control.Label(message);
            sentMessage.getStyleClass().add("sent-message");
            sentMessage.setWrapText(true); // permet de faire passer le texte à la ligne
            sentMessage.setMaxWidth(250); // largeur maximale d'une bulle

            // Ajouter le message envoyé à la FlowPane
            messagePane.getChildren().add(sentMessage);

            // Effacer le champ de texte après envoi
            dm.clear();
        }
    }


}
