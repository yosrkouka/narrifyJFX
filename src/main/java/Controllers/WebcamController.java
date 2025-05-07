package Controllers;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;

public class WebcamController {
    @FXML private ImageView webcamImageView;
    @FXML private Button captureButton;
    @FXML private Button retakeButton;
    @FXML private Button finishButton;
    @FXML private AnchorPane rootPane;

    private String capturedImagePath;
    private Runnable onCaptureComplete;
    private final AtomicBoolean isCapturing = new AtomicBoolean(false);
    private final ObjectProperty<Image> currentImage = new SimpleObjectProperty<>();
    private VideoCapture capture;
    private Mat frame;
    private static final String OPENCV_LIB_PATH = "C:\\opencv\\build\\java\\x64";

    static {
        try {
            System.load(OPENCV_LIB_PATH + "\\opencv_java451.dll");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Failed to load OpenCV library: " + e.getMessage());
            System.err.println("Please ensure OpenCV is installed at: " + OPENCV_LIB_PATH);
            throw e;
        }
    }

    public void setOnCaptureComplete(Runnable callback) {
        this.onCaptureComplete = callback;
    }

    @FXML
    public void initialize() {
        try {
            // Initialize OpenCV
            frame = new Mat();
            capture = new VideoCapture(0); // 0 is the default camera

            if (!capture.isOpened()) {
                throw new Exception("Failed to open webcam");
            }

            // Bind the ImageView to the current image
            webcamImageView.imageProperty().bind(currentImage);

            // Start capturing frames
            startCapture();

            // Initially disable retake and finish buttons
            retakeButton.setDisable(true);
            finishButton.setDisable(true);

            // Set button actions
            captureButton.setOnAction(this::handleCapture);
            retakeButton.setOnAction(this::handleRetake);
            finishButton.setOnAction(this::handleFinish);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to initialize webcam: " + e.getMessage());
        }
    }

    private void startCapture() {
        isCapturing.set(true);
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                while (isCapturing.get() && capture.isOpened()) {
                    try {
                        // Read frame from webcam
                        capture.read(frame);
                        if (!frame.empty()) {
                            // Convert Mat to JavaFX Image
                            MatOfByte buffer = new MatOfByte();
                            Imgcodecs.imencode(".png", frame, buffer);
                            Image fxImage = new Image(new ByteArrayInputStream(buffer.toArray()));
                            if (fxImage != null) {
                                Platform.runLater(() -> currentImage.set(fxImage));
                            }
                        }
                        Thread.sleep(100); // 10 FPS
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> showErrorAlert("Error capturing frame: " + e.getMessage()));
                    }
                }
                return null;
            }
        };
        new Thread(task).start();
    }

    @FXML
    private void handleCapture(ActionEvent event) {
        try {
            if (frame == null || frame.empty()) {
                showErrorAlert("No frame captured");
                return;
            }

            // Create directory if it doesn't exist
            File dir = new File("profile_pictures");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Save the current frame
            capturedImagePath = dir.getAbsolutePath() + File.separator + System.currentTimeMillis() + ".png";
            File output = new File(capturedImagePath);
            
            // Save the frame
            Imgcodecs.imwrite(capturedImagePath, frame);

            // Stop capturing
            isCapturing.set(false);
            capture.release();

            // Update UI
            Platform.runLater(() -> {
                captureButton.setDisable(true);
                retakeButton.setDisable(false);
                finishButton.setDisable(false);
            });

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to save the photo: " + e.getMessage());
        }
    }

    @FXML
    private void handleRetake(ActionEvent event) {
        try {
            // Re-enable capture
            if (!capture.isOpened()) {
                capture = new VideoCapture(0);
            }
            isCapturing.set(true);
            startCapture();

            // Update UI
            Platform.runLater(() -> {
                captureButton.setDisable(false);
                retakeButton.setDisable(true);
                finishButton.setDisable(true);
            });
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Failed to restart webcam: " + e.getMessage());
        }
    }

    @FXML
    private void handleFinish(ActionEvent event) {
        // Stop capturing
        isCapturing.set(false);
        if (capture != null) {
            capture.release();
        }

        if (onCaptureComplete != null) {
            onCaptureComplete.run();
        }

        // Close the window
        Platform.runLater(() -> {
            Stage stage = (Stage) finishButton.getScene().getWindow();
            stage.close();
        });
    }

    private void showErrorAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public String getCapturedImagePath() {
        return capturedImagePath;
    }
} 