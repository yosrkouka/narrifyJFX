package Controllers.APIs;

import Controllers.HomeController;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.net.URI;

public class DesktopClient extends WebSocketClient {
    private HomeController homeController;
    public DesktopClient(URI serverUri, HomeController controller) {
        super(serverUri);
        this.homeController = controller;
    }

    @Override
    public void onMessage(String message) {
        Platform.runLater(() -> {
            homeController.displayPersistentNotification(message);
            homeController.displayTimedNotification(message);


        });
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("Connected to server (Client)");
    }
/*
    @Override
    public void onMessage(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Notification");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
*/
    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("Connection closed (Client)");
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }
}
