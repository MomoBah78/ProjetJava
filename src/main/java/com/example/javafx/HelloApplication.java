package com.example.javafx;

import Utils.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    public void start(Stage stage) {
        System.out.println("🚀 Démarrage de l'application...");
        // Initialise JPA / Hibernate et la base
        JpaUtil.getEntityManager();

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Authentification.fxml"));
            Parent root = fxmlLoader.load();
            Scene scene = new Scene(root, 1150, 750);
            stage.setTitle("Authentification - Bibliothèque numérique MOMO & AMINA");
            stage.setScene(scene);
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de démarrage");
            alert.setHeaderText("Impossible de charger l'écran d'authentification");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}