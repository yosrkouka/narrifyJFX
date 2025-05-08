module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.graphics;
    requires javafx.media;
    requires javafx.swing;
    requires javafx.base;
    requires org.json;
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
   // requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;
    requires java.net.http;  // Add this line for database access

    opens com.example.demo to javafx.fxml;
    opens com.example.demo.controllers to javafx.fxml;
    opens com.example.demo.models to javafx.base;
    opens com.example.demo.utils to javafx.fxml, javafx.base;
    opens com.example.demo.service to javafx.fxml;
    
    exports com.example.demo;
    exports com.example.demo.controllers;
    exports com.example.demo.models;
    exports com.example.demo.utils;
    exports com.example.demo.service;
}