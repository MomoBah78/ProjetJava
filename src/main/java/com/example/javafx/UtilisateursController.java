package com.example.javafx;

import Dao.UtilisateurDAO;
import com.example.javafx.entities.Profil;
import com.example.javafx.entities.Utilisateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class UtilisateursController {

    // TOP BAR
    @FXML private Button btnRetourDashboard;
    @FXML private TextField searchUser;

    // TABLE
    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, Long>          colId;
    @FXML private TableColumn<Utilisateur, String>        colLogin;
    @FXML private TableColumn<Utilisateur, String>        colNom;
    @FXML private TableColumn<Utilisateur, String>        colPrenom;
    @FXML private TableColumn<Utilisateur, String>        colEmail;
    @FXML private TableColumn<Utilisateur, Profil>        colProfil;
    @FXML private TableColumn<Utilisateur, Boolean>       colActif;
    @FXML private TableColumn<Utilisateur, LocalDateTime> colDateCreation;
    @FXML private TableColumn<Utilisateur, LocalDateTime> colDerniereConnexion;

    // FORMULAIRE
    @FXML private TextField     idUser;
    @FXML private TextField     login;
    @FXML private PasswordField motDePasse;
    @FXML private TextField     nom;
    @FXML private TextField     prenom;
    @FXML private TextField     email;
    @FXML private ComboBox<String> profil;
    @FXML private CheckBox      actif;
    @FXML private TextField     dateCreation;
    @FXML private TextField     derniereConnexion;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private ObservableList<Utilisateur> listeUtilisateurs = FXCollections.observableArrayList();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        profil.getItems().addAll("ADMIN", "BIBLIOTHECAIRE");
        configurerColonnes();
        chargerUtilisateurs();
        tableUtilisateurs.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> { if (newVal != null) remplirFormulaire(newVal); }
        );
        searchUser.textProperty().addListener((obs, o, n) -> filtrerUtilisateurs(n));
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colProfil.setCellValueFactory(new PropertyValueFactory<>("profil"));
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));

        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));
        colDateCreation.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.format(FORMATTER));
            }
        });

        colDerniereConnexion.setCellValueFactory(new PropertyValueFactory<>("derniereConnexion"));
        colDerniereConnexion.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "-" : item.format(FORMATTER));
            }
        });

        colActif.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item ? "✔ Actif" : "✘ Inactif");
                setStyle(item ? "-fx-text-fill: green; -fx-font-weight:bold;"
                              : "-fx-text-fill: red;  -fx-font-weight:bold;");
            }
        });
    }

    private void chargerUtilisateurs() {
        try {
            List<Utilisateur> liste = utilisateurDAO.findAll();
            listeUtilisateurs = FXCollections.observableArrayList(liste);
            tableUtilisateurs.setItems(listeUtilisateurs);
        } catch (Exception e) {
            afficherErreur("Erreur de chargement", "Impossible de charger les utilisateurs : " + e.getMessage());
        }
    }

    private void filtrerUtilisateurs(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            tableUtilisateurs.setItems(listeUtilisateurs);
            return;
        }
        String lower = recherche.toLowerCase();
        ObservableList<Utilisateur> filtre = listeUtilisateurs.filtered(u ->
                u.getLogin().toLowerCase().contains(lower) ||
                u.getNom().toLowerCase().contains(lower)   ||
                u.getPrenom().toLowerCase().contains(lower)||
                (u.getEmail() != null && u.getEmail().toLowerCase().contains(lower))
        );
        tableUtilisateurs.setItems(filtre);
    }

    @FXML
    private void handleAjouter() {
        if (!validerFormulaire(true)) return;
        Utilisateur u = new Utilisateur();
        u.setLogin(login.getText().trim());
        u.setMotDePasse(motDePasse.getText());
        u.setNom(nom.getText().trim());
        u.setPrenom(prenom.getText().trim());
        u.setEmail(email.getText().trim());
        u.setProfil(Profil.valueOf(profil.getValue()));
        u.setActif(actif.isSelected());
        u.setDateCreation(LocalDateTime.now());
        try {
            utilisateurDAO.save(u);
            chargerUtilisateurs();
            viderFormulaire();
            afficherInfo("Succès", "Utilisateur ajouté avec succès !");
        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible d'ajouter l'utilisateur : " + e.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur."); return; }
        if (!validerFormulaire(false)) return;
        selected.setLogin(login.getText().trim());
        selected.setNom(nom.getText().trim());
        selected.setPrenom(prenom.getText().trim());
        selected.setEmail(email.getText().trim());
        selected.setProfil(Profil.valueOf(profil.getValue()));
        selected.setActif(actif.isSelected());
        if (!motDePasse.getText().isBlank()) selected.setMotDePasse(motDePasse.getText());
        try {
            utilisateurDAO.update(selected);
            chargerUtilisateurs();
            viderFormulaire();
            afficherInfo("Succès", "Utilisateur modifié avec succès !");
        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible de modifier l'utilisateur : " + e.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur."); return; }
        Optional<ButtonType> result = afficherConfirmation("Confirmation de suppression",
                "Supprimer l'utilisateur « " + selected.getLogin() + " » ?\nCette action est irréversible.");
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                utilisateurDAO.delete(selected);
                chargerUtilisateurs();
                viderFormulaire();
                afficherInfo("Succès", "Utilisateur supprimé avec succès !");
            } catch (Exception e) {
                afficherErreur("Erreur", "Impossible de supprimer l'utilisateur : " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleReinitialiserMotDePasse() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur."); return; }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Réinitialiser le mot de passe");
        dialog.setHeaderText("Utilisateur : " + selected.getLogin());
        dialog.setContentText("Nouveau mot de passe :");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newPwd -> {
            if (newPwd.isBlank()) { afficherAvertissement("Champ vide", "Le mot de passe ne peut pas être vide."); return; }
            selected.setMotDePasse(newPwd);
            try {
                utilisateurDAO.update(selected);
                afficherInfo("Succès", "Mot de passe réinitialisé pour « " + selected.getLogin() + " ».");
            } catch (Exception e) {
                afficherErreur("Erreur", "Réinitialisation impossible : " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleActiverDesactiver() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Veuillez sélectionner un utilisateur."); return; }
        boolean nouvelEtat = !Boolean.TRUE.equals(selected.getActif());
        String action = nouvelEtat ? "activer" : "désactiver";
        Optional<ButtonType> confirm = afficherConfirmation("Confirmation",
                "Voulez-vous " + action + " le compte de « " + selected.getLogin() + " » ?");
        if (confirm.isPresent() && confirm.get() == ButtonType.OK) {
            selected.setActif(nouvelEtat);
            try {
                utilisateurDAO.update(selected);
                chargerUtilisateurs();
                afficherInfo("Succès", "Compte " + (nouvelEtat ? "activé" : "désactivé") + " avec succès !");
            } catch (Exception e) {
                afficherErreur("Erreur", "Impossible de modifier le statut : " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleAnnuler() {
        viderFormulaire();
        tableUtilisateurs.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleEnregistrer() {
        if (idUser.getText().isBlank()) handleAjouter();
        else handleModifier();
    }

    @FXML
    private void handleRetourDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardAdmin.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnRetourDashboard.getScene().getWindow();
            stage.setScene(new Scene(root, 1150, 750));
            stage.setTitle("Dashboard Administrateur - Bibliothèque MOMO & AMINA");
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            afficherErreur("Erreur de navigation", "Retour au dashboard impossible : " + e.getMessage());
        }
    }

    private void remplirFormulaire(Utilisateur u) {
        idUser.setText(u.getId() != null ? String.valueOf(u.getId()) : "");
        login.setText(u.getLogin());
        motDePasse.setText("");
        nom.setText(u.getNom());
        prenom.setText(u.getPrenom());
        email.setText(u.getEmail() != null ? u.getEmail() : "");
        profil.setValue(u.getProfil() != null ? u.getProfil().name() : null);
        actif.setSelected(Boolean.TRUE.equals(u.getActif()));
        dateCreation.setText(u.getDateCreation() != null ? u.getDateCreation().format(FORMATTER) : "");
        derniereConnexion.setText(u.getDerniereConnexion() != null ? u.getDerniereConnexion().format(FORMATTER) : "-");
    }

    private void viderFormulaire() {
        idUser.setText(""); login.setText(""); motDePasse.setText("");
        nom.setText(""); prenom.setText(""); email.setText("");
        profil.setValue(null); actif.setSelected(false);
        dateCreation.setText(""); derniereConnexion.setText("");
    }

    private boolean validerFormulaire(boolean motDePasseObligatoire) {
        StringBuilder erreurs = new StringBuilder();
        if (login.getText().isBlank())   erreurs.append("- Login obligatoire\n");
        if (nom.getText().isBlank())     erreurs.append("- Nom obligatoire\n");
        if (prenom.getText().isBlank())  erreurs.append("- Prénom obligatoire\n");
        if (profil.getValue() == null)   erreurs.append("- Profil obligatoire\n");
        if (motDePasseObligatoire && motDePasse.getText().isBlank())
            erreurs.append("- Mot de passe obligatoire\n");
        if (erreurs.length() > 0) { afficherAvertissement("Champs manquants", erreurs.toString()); return false; }
        return true;
    }

    private void afficherInfo(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(titre); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void afficherErreur(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle(titre); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void afficherAvertissement(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING); a.setTitle(titre); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private Optional<ButtonType> afficherConfirmation(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION); a.setTitle(titre); a.setHeaderText(null); a.setContentText(msg); return a.showAndWait();
    }
}
