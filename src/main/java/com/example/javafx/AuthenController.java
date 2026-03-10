package com.example.javafx;

import Dao.UtilisateurDAO;
import com.example.javafx.entities.Profil;
import com.example.javafx.entities.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthenController {
    UtilisateurDAO DaoUtil = new UtilisateurDAO();

    @FXML
    private Hyperlink HyperlinkMotdepasseOublie;

    @FXML
    private PasswordField PasswordMotDePasse;

    @FXML
    private Button btnConnection;

    @FXML
    private TextField textNomUtilisateur;

    @FXML
    private Label messageLabel; // Ajoutez un Label pour afficher les messages

    // Initialisation de l'application
    @FXML
    public void initialize() {
        btnConnection.setOnAction(event -> handleLogin());
    }

    // Méthode pour gérer la connexion
    @FXML
    private void handleLogin() {
        String login = textNomUtilisateur.getText().trim();
        String mot_de_passe = PasswordMotDePasse.getText().trim();

        // Vérification spéciale pour admin/admin123
        if ("admin".equalsIgnoreCase(login) && "admin123".equals(mot_de_passe)) {
            // Créer ou récupérer l'utilisateur admin
            Utilisateur adminUser = DaoUtil.findByLogin("admin");
            
            if (adminUser == null) {
                // Créer l'utilisateur admin s'il n'existe pas avec le mot de passe admin123
                adminUser = new Utilisateur("admin", "admin123", "Administrateur", "Système", Profil.ADMIN);
                DaoUtil.save(adminUser);
            } else {
                // Mettre à jour le mot de passe si l'utilisateur existe mais avec un ancien mot de passe
                if (!"admin123".equals(adminUser.getMotDePasse())) {
                    adminUser.setMotDePasse("admin123");
                    DaoUtil.update(adminUser);
                }
            }
            
            // Rediriger vers DashboardAdmin
            ouvrirDashboardAdmin();
            return;
        }

        // Vérification spéciale pour bibliothecaire/bibliothecaire123
        if ("bibliothecaire".equalsIgnoreCase(login) && "bibliothecaire123".equals(mot_de_passe)) {
            // Créer ou récupérer l'utilisateur bibliothécaire
            Utilisateur biblioUser = DaoUtil.findByLogin("bibliothecaire");
            
            if (biblioUser == null) {
                // Créer l'utilisateur bibliothécaire s'il n'existe pas
                biblioUser = new Utilisateur("bibliothecaire", "bibliothecaire123", "Bibliothécaire", "Système", Profil.BIBLIOTHECAIRE);
                DaoUtil.save(biblioUser);
            } else {
                // Mettre à jour le mot de passe si l'utilisateur existe mais avec un ancien mot de passe
                if (!"bibliothecaire123".equals(biblioUser.getMotDePasse())) {
                    biblioUser.setMotDePasse("bibliothecaire123");
                    DaoUtil.update(biblioUser);
                }
            }
            
            // Rediriger vers DashboardBibliothecaire
            ouvrirDashboardBibliothecaire();
            return;
        }

        // Connexion normale pour les autres utilisateurs
        Utilisateur user = DaoUtil.getConnexion(login, mot_de_passe);

        if (user != null) {
            // Connexion réussie
            if (messageLabel != null) {
                messageLabel.setText("Connexion réussie!");
                messageLabel.setStyle("-fx-text-fill: green;");
            }

            // Rediriger selon le profil
            if (user.getProfil() == Profil.ADMIN) {
                ouvrirDashboardAdmin();
            } else if (user.getProfil() == Profil.BIBLIOTHECAIRE) {
                ouvrirDashboardBibliothecaire();
            }

        } else {
            // Échec de connexion
            if (messageLabel != null) {
                messageLabel.setText("Nom d'utilisateur ou mot de passe incorrect.");
                messageLabel.setStyle("-fx-text-fill: red;");
            } else {
                // Afficher une alerte si le label n'existe pas
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur de connexion");
                alert.setHeaderText(null);
                alert.setContentText("Nom d'utilisateur ou mot de passe incorrect.");
                alert.showAndWait();
            }
        }
    }

    // Méthode pour ouvrir le Dashboard Admin
    private void ouvrirDashboardAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardAdmin.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) btnConnection.getScene().getWindow();
            Scene scene = new Scene(root, 1150, 750);
            stage.setScene(scene);
            stage.setTitle("Dashboard Administrateur - Bibliothèque MOMO & AMINA");
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors de l'ouverture du tableau de bord administrateur: " + e.getMessage());
            alert.showAndWait();
        }
    }

    // Méthode pour ouvrir le Dashboard Bibliothécaire
    private void ouvrirDashboardBibliothecaire() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardBibliothequaire.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) btnConnection.getScene().getWindow();
            Scene scene = new Scene(root, 1150, 750);
            stage.setScene(scene);
            stage.setTitle("Dashboard Bibliothécaire - Bibliothèque MOMO & AMINA");
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors de l'ouverture du tableau de bord bibliothécaire: " + e.getMessage());
            alert.showAndWait();
        }
    }
}