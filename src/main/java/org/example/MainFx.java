
package org.example;

import Controllers.APIs.NotificationServer;
import Controllers.APIs.MangaDexAuth; // make sure this is your helper class
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.IOException;

public class MainFx extends Application {


    public static String accessToken;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // ✅ Step 1: Launch WebSocket server in background
        new Thread(() -> {
            NotificationServer server = new NotificationServer(8887);
            try {
                server.start();
                System.out.println("Server started on port 8887 🚀");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        // ✅ Step 2: Authenticate with MangaDex

/*
        // ✅ Step 3: Load the main JavaFX UI
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
        Parent root = loader.load();
        Scene sc = new Scene(root);
        primaryStage.setTitle("Narrify");
*/
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/basefront.fxml"));
        Parent root = loader.load();
        Scene sc = new Scene(root);
        primaryStage.setTitle("Show");

        primaryStage.setScene(sc);
        primaryStage.show();
        try {
            String clientId = "personal-client-eb4f3e31-68eb-4c2f-af2d-fd08ca75e8e9-5cc419ac"; // Replace with real values
            String clientSecret = "aPuOyS0VPSzqER2m4xDK6el7l4C1bdCS";
            String username = "kouka55";
            String password = "yosrmangadex";

            String tokenResponse = MangaDexAuth.getAccessToken(clientId, clientSecret, username, password);
            JSONObject json = new JSONObject(tokenResponse);
            accessToken = json.getString("access_token");

            System.out.println("MangaDex Access Token ✅: " + accessToken.substring(0, 20) + "...");
        } catch (Exception e) {
            System.err.println("❌ Failed to get MangaDex token:");
            e.printStackTrace();
        }

    }


    public static void main(String[] args) {
        launch(args);
    }

}
