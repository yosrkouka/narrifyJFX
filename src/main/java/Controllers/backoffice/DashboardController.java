package Controllers.backoffice;

import Models.Event;
import Models.Donation;
import Services.EventService;
import Services.DonationService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import Controllers.event.addeventController;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.stage.FileChooser;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.element.Cell;

public class DashboardController implements Initializable {

    @FXML
    private Label totalEventsLabel;
    
    @FXML
    private Label totalUsersLabel;
    
    @FXML
    private Label totalDonationsLabel;
    
    @FXML
    private TableView<Event> eventsTable;
    
    @FXML
    private TableColumn<Event, Integer> eventIdColumn;
    
    @FXML
    private TableColumn<Event, String> eventTitleColumn;
    
    @FXML
    private TableColumn<Event, String> eventTypeColumn;
    
    @FXML
    private TableColumn<Event, String> eventDateColumn;
    
    @FXML
    private TableColumn<Event, String> eventLocationColumn;
    
    @FXML
    private TableColumn<Event, Integer> eventParticipantsColumn;
    
    @FXML
    private TableColumn<Event, Double> eventGoalColumn;
    
    @FXML
    private TableColumn<Event, Double> eventProgressColumn;
    
    @FXML
    private TableColumn<Event, Void> eventActionsColumn;
    
    @FXML
    private TableView<Donation> donationsTable;
    
    @FXML
    private TableColumn<Donation, Integer> donationIdColumn;
    
    @FXML
    private TableColumn<Donation, Integer> donationEventColumn;
    
    @FXML
    private TableColumn<Donation, Double> donationAmountColumn;
    
    @FXML
    private TableColumn<Donation, String> donationTypeColumn;
    
    @FXML
    private TableColumn<Donation, String> donationDateColumn;
    
    @FXML
    private TableColumn<Donation, String> donationMessageColumn;
    
    @FXML
    private TableColumn<Donation, Void> donationActionsColumn;
    
    @FXML
    private Button exportPdfButton;
    
    private EventService eventService;
    private DonationService donationService;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eventService = new EventService();
        donationService = new DonationService();
        
        initializeTables();
        loadStatistics();
        loadEvents();
        loadDonations();
        
        // Initialize PDF export button
        exportPdfButton.setOnAction(event -> handleExportPdf());
    }
    
    private void initializeTables() {
        // Initialize Events Table
        eventIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        eventTitleColumn.setCellValueFactory(new PropertyValueFactory<>("titre"));
        eventTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type_evenement"));
        eventDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        eventLocationColumn.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        eventParticipantsColumn.setCellValueFactory(new PropertyValueFactory<>("nbr_participant"));
        eventGoalColumn.setCellValueFactory(new PropertyValueFactory<>("collect_objectif"));
        eventProgressColumn.setCellValueFactory(new PropertyValueFactory<>("progress"));
        
        // Add action buttons to events table
        eventActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttons = new HBox(5, editBtn, deleteBtn);
            
            {
                editBtn.getStyleClass().add("action-button");
                deleteBtn.getStyleClass().add("action-button");
                deleteBtn.setStyle("-fx-background-color: #dc3545;");
                
                editBtn.setOnAction(event -> {
                    Event eventToEdit = getTableView().getItems().get(getIndex());
                    handleEditEvent(eventToEdit);
                });
                
                deleteBtn.setOnAction(event -> {
                    Event eventToDelete = getTableView().getItems().get(getIndex());
                    handleDeleteEvent(eventToDelete);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
        
        // Initialize Donations Table
        donationIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        donationEventColumn.setCellValueFactory(new PropertyValueFactory<>("event_id"));
        donationAmountColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
        donationTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type_don"));
        donationDateColumn.setCellValueFactory(new PropertyValueFactory<>("date_don"));
        donationMessageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        
        // Add action buttons to donations table
        donationActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");
            
            {
                deleteBtn.getStyleClass().add("action-button");
                deleteBtn.setStyle("-fx-background-color: #dc3545;");
                
                deleteBtn.setOnAction(event -> {
                    Donation donationToDelete = getTableView().getItems().get(getIndex());
                    handleDeleteDonation(donationToDelete);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }
    
    private void loadStatistics() {
        try {
            int totalEvents = eventService .countAll();
            int totalDonations = donationService.countAll();
            
            totalEventsLabel.setText(String.valueOf(totalEvents));
            totalDonationsLabel.setText(String.valueOf(totalDonations));
            // TODO: Add user statistics when user service is implemented
            totalUsersLabel.setText("N/A");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load statistics");
        }
    }
    
    private void loadEvents() {
        try {
            eventsTable.getItems().clear();
            eventsTable.getItems().addAll(eventService.findAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load events");
        }
    }
    
    private void loadDonations() {
        try {
            donationsTable.getItems().clear();
            donationsTable.getItems().addAll(donationService.findAll());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load donations");
        }
    }
    
    @FXML
    private void onAddEventClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/addevent.fxml"));
            Parent root = loader.load();
            
            addeventController controller = loader.getController();
            // Set up a callback to refresh the events list after adding
            controller.setOnEventSavedCallback(() -> {
                loadEvents();
                loadStatistics();
            });
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) eventsTable.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load add event form: " + e.getMessage());
        }
    }
    
    @FXML
    private void onAddUserClicked() {
        // TODO: Implement add user functionality
    }
    
    @FXML
    private void onRefreshEventsClicked() {
        loadEvents();
    }
    
    @FXML
    private void onRefreshUsersClicked() {
        // TODO: Implement refresh users functionality
    }
    
    @FXML
    private void onRefreshDonationsClicked() {
        loadDonations();
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void handleEditEvent(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/addevent.fxml"));
            Parent root = loader.load();
            
            addeventController controller = loader.getController();
            // Set the event to edit
            controller.setEventToEdit(event);
            // Set up a callback to refresh the events list after editing
            controller.setOnEventSavedCallback(() -> {
                loadEvents();
                loadStatistics();
            });
            
            // Find the contentArea in the parent scene
            StackPane contentArea = (StackPane) eventsTable.getScene().lookup("#contentArea");
            if (contentArea != null) {
                contentArea.getChildren().clear();
                contentArea.getChildren().add(root);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load edit event form: " + e.getMessage());
        }
    }
    
    private void handleDeleteEvent(Event event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Event");
        confirmation.setHeaderText("Delete Event: " + event.getTitre());
        confirmation.setContentText("Are you sure you want to delete this event? This action cannot be undone.");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            try {
                eventService.delete(event);
                loadEvents();
                loadStatistics();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete event: " + e.getMessage());
            }
        }
    }
    
    private void handleDeleteDonation(Donation donation) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Donation");
        confirmation.setHeaderText("Delete Donation");
        confirmation.setContentText("Are you sure you want to delete this donation? This action cannot be undone.");
        
        if (confirmation.showAndWait().get() == ButtonType.OK) {
            try {
                donationService.delete(donation);
                loadDonations();
                loadStatistics();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete donation: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleExportPdf() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save PDF Report");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("events_and_donations_report.pdf");
        
        File file = fileChooser.showSaveDialog(exportPdfButton.getScene().getWindow());
        if (file != null) {
            try {
                generatePdfReport(file);
                showAlert(Alert.AlertType.INFORMATION, "Success", "PDF report generated successfully!");
            } catch (IOException | SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to generate PDF report: " + e.getMessage());
            }
        }
    }
    
    private void generatePdfReport(File file) throws IOException, SQLException {
        PdfWriter writer = new PdfWriter(file);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Add header with logo and title
        Paragraph mainHeader = new Paragraph("Events and Donations Report")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(24)
                .setBold()
                .setMarginBottom(20);
        document.add(mainHeader);

        // Add date
        Paragraph date = new Paragraph("Generated on: " + java.time.LocalDate.now())
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(12)
                .setMarginBottom(30);
        document.add(date);

        // Add summary statistics
        Table summaryTable = new Table(UnitValue.createPercentArray(3)).useAllAvailableWidth();
        summaryTable.setMarginBottom(30);
        
        // Add header row with background color
        Cell summaryHeaderCell = new Cell().add(new Paragraph("Summary Statistics").setBold())
                .setBackgroundColor(new DeviceRgb(41, 128, 185))
                .setFontColor(new DeviceRgb(255, 255, 255))
                .setTextAlignment(TextAlignment.CENTER);
        summaryTable.addHeaderCell(summaryHeaderCell);
        summaryTable.addHeaderCell(summaryHeaderCell);
        summaryTable.addHeaderCell(summaryHeaderCell);

        // Add statistics
        summaryTable.addCell(new Cell().add(new Paragraph("Total Events").setBold())
                .setBackgroundColor(new DeviceRgb(236, 240, 241)));
        summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(eventService.countAll())))
                .setBackgroundColor(new DeviceRgb(236, 240, 241)));
        summaryTable.addCell(new Cell().add(new Paragraph("")).setBackgroundColor(new DeviceRgb(236, 240, 241)));

        summaryTable.addCell(new Cell().add(new Paragraph("Total Donations").setBold())
                .setBackgroundColor(new DeviceRgb(236, 240, 241)));
        summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(donationService.countAll())))
                .setBackgroundColor(new DeviceRgb(236, 240, 241)));
        summaryTable.addCell(new Cell().add(new Paragraph("")).setBackgroundColor(new DeviceRgb(236, 240, 241)));

        document.add(summaryTable);

        // Add events section with styled header
        Paragraph eventsSectionHeader = new Paragraph("Events Overview")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(eventsSectionHeader);

        // Create events table with styling
        Table eventsTable = new Table(UnitValue.createPercentArray(5)).useAllAvailableWidth();
        eventsTable.setMarginBottom(30);

        // Add styled header cells
        String[] eventHeaders = {"Title", "Location", "Goal", "Progress", "Participants"};
        for (String header : eventHeaders) {
            Cell eventHeaderCell = new Cell().add(new Paragraph(header).setBold())
                    .setBackgroundColor(new DeviceRgb(52, 152, 219))
                    .setFontColor(new DeviceRgb(255, 255, 255))
                    .setTextAlignment(TextAlignment.CENTER);
            eventsTable.addHeaderCell(eventHeaderCell);
        }

        // Add event data with alternating row colors
        boolean isEven = true;
        for (Event event : eventService.findAll()) {
            DeviceRgb rowColor = isEven ? new DeviceRgb(236, 240, 241) : new DeviceRgb(255, 255, 255);
            
            eventsTable.addCell(new Cell().add(new Paragraph(event.getTitre()))
                    .setBackgroundColor(rowColor));
            eventsTable.addCell(new Cell().add(new Paragraph(event.getLieu()))
                    .setBackgroundColor(rowColor));
            eventsTable.addCell(new Cell().add(new Paragraph(String.format("%.2f", event.getCollect_objectif())))
                    .setBackgroundColor(rowColor));
            
            // Add progress bar
            float progress = (float) event.getProgress();
            Table progressBar = new Table(UnitValue.createPercentArray(1)).useAllAvailableWidth();
            progressBar.setWidth(100);
            Cell progressCell = new Cell().setHeight(10);
            progressCell.setBackgroundColor(new DeviceRgb(46, 204, 113));
            progressBar.addCell(progressCell);
            
            eventsTable.addCell(new Cell().add(progressBar)
                    .setBackgroundColor(rowColor));
            
            eventsTable.addCell(new Cell().add(new Paragraph(String.valueOf(event.getNbr_participant())))
                    .setBackgroundColor(rowColor));
            
            isEven = !isEven;
        }
        document.add(eventsTable);

        // Add donations section with styled header
        Paragraph donationsSectionHeader = new Paragraph("Donations Overview")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18)
                .setBold()
                .setMarginTop(20)
                .setMarginBottom(10);
        document.add(donationsSectionHeader);

        // Create donations table with styling
        Table donationsTable = new Table(UnitValue.createPercentArray(4)).useAllAvailableWidth();

        // Add styled header cells
        String[] donationHeaders = {"Event", "Amount", "Type", "Date"};
        for (String header : donationHeaders) {
            Cell donationHeaderCell = new Cell().add(new Paragraph(header).setBold())
                    .setBackgroundColor(new DeviceRgb(52, 152, 219))
                    .setFontColor(new DeviceRgb(255, 255, 255))
                    .setTextAlignment(TextAlignment.CENTER);
            donationsTable.addHeaderCell(donationHeaderCell);
        }

        // Add donation data with alternating row colors
        isEven = true;
        for (Donation donation : donationService.findAll()) {
            DeviceRgb rowColor = isEven ? new DeviceRgb(236, 240, 241) : new DeviceRgb(255, 255, 255);
            Event event = eventService.findById(donation.getEvent_id());
            
            donationsTable.addCell(new Cell().add(new Paragraph(event != null ? event.getTitre() : "Unknown Event"))
                    .setBackgroundColor(rowColor));
            donationsTable.addCell(new Cell().add(new Paragraph(String.format("%.2f", donation.getMontant())))
                    .setBackgroundColor(rowColor));
            donationsTable.addCell(new Cell().add(new Paragraph(donation.getType_don()))
                    .setBackgroundColor(rowColor));
            donationsTable.addCell(new Cell().add(new Paragraph(donation.getDate_don().toString()))
                    .setBackgroundColor(rowColor));
            
            isEven = !isEven;
        }
        document.add(donationsTable);

        // Add footer
        Paragraph footer = new Paragraph("© 2024 Events Management System")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(10)
                .setMarginTop(30);
        document.add(footer);

        document.close();
    }
} 