package Controllers.templates;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;

import javafx.fxml.FXML;
public class ImageUploaderController {

    @FXML
    private ImageView mediaPreview;

    @FXML
    private Button upload;

    @FXML
    private void handleUpload(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg"),
                new FileChooser.ExtensionFilter("Videos", "*.mp4")
        );
        File file = fileChooser.showOpenDialog(upload.getScene().getWindow());

        if (file != null) {
            System.out.println("Selected file: " + file.getAbsolutePath());
            // Update UI (e.g., display image preview)
        }
    }
}
