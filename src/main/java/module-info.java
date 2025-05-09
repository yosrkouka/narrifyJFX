module org.example.tasnim {

    requires javafx.fxml;
    requires java.sql;
    requires jdk.security.jgss;
    requires cloudinary.core;
    requires java.desktop;
    requires stripe.java;
    requires javafx.web;
    requires qrgen;
    requires itextpdf;
    requires twilio;
    requires jakarta.mail;
    requires jakarta.activation;

    exports Main;
    opens Main to javafx.fxml;

    exports Controllers;
    opens Controllers to javafx.fxml;
}