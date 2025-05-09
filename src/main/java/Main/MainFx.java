package Main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainFx extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // First interface
        FXMLLoader clientLoader = new FXMLLoader(MainFx.class.getResource("/ClientInterface.fxml"));
        Scene clientScene = new Scene(clientLoader.load());
        stage.setScene(clientScene);
        stage.setTitle("Client Interface");
        stage.show();

        // Second interface
        FXMLLoader secondLoader = new FXMLLoader(MainFx.class.getResource("/AdminInterface.fxml"));
        Scene secondScene = new Scene(secondLoader.load());
        Stage secondStage = new Stage();
        secondStage.setScene(secondScene);
        secondStage.setTitle("Admin Interface");
        secondStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
