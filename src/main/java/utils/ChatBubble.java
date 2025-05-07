package utils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatBubble extends HBox {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    public enum MessageType {
        USER, BOT
    }
    
    public ChatBubble(String message, MessageType type) {
        getStyleClass().add("chat-bubble");
        
        String time = LocalTime.now().format(TIME_FORMATTER);
        
        TextFlow messageTextFlow = new TextFlow();
        Text messageText = new Text(message);
        messageText.setFont(Font.font("System", FontWeight.NORMAL, 12));
        messageTextFlow.getChildren().add(messageText);
        
        Text timeText = new Text("\n" + time);
        timeText.setFont(Font.font("System", FontWeight.LIGHT, 9));
        timeText.setFill(Color.GRAY);
        messageTextFlow.getChildren().add(timeText);
        
        setMaxWidth(250);
        setPadding(new Insets(5, 10, 5, 10));
        getChildren().add(messageTextFlow);
        
        if (type == MessageType.USER) {
            getStyleClass().add("user-bubble");
            setAlignment(Pos.CENTER_RIGHT);
            messageText.setFill(Color.rgb(44, 44, 44)); // Dark gray
        } else {
            getStyleClass().add("bot-bubble");
            setAlignment(Pos.CENTER_LEFT);
            messageText.setFill(Color.rgb(44, 44, 44)); // Dark gray
            
            Label botLabel = new Label("Assistant");
            botLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
            botLabel.setTextFill(Color.rgb(180, 70, 92)); // #b4465c
            messageTextFlow.getChildren().add(0, new Text(botLabel.getText() + "\n"));
        }
    }
} 