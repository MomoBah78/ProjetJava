package com.example.javafx;

import Dao.DaoAdherent;
import Dao.EmpruntDAO;
import Dao.LivreDAO;
import com.example.javafx.entities.Emprunt;
import javafx.beans.property.SimpleStringProperty;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardBiblioController {

    private final LivreDAO    livreDao    = new LivreDAO();
    private final DaoAdherent adherentDao = new DaoAdherent();
    private final EmpruntDAO  empruntDao  = new EmpruntDAO();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Boutons menu ──────────────────────────────────────────────
    @FXML private Button btnLivres;
    @FXML private Button btnCategories;
    @FXML private Button btnAdherents;
    @FXML private Button btnEmprunts;
    @FXML private Button btnDeconnexion;

    // ── Cartes statistiques ───────────────────────────────────────
    @FXML private Label lblLivresDisponibles;
    @FXML private Label lblTotalAdherents;
    @FXML private Label lblEmpruntsEnCours;
    @FXML private Label lblRetards;
    @FXML private Label lblEmpruntsduMois;

    // ── Tableau emprunts en cours ──────────────────────────────────
    @FXML private TableView<Emprunt>           tableEnCours;
    @FXML private TableColumn<Emprunt, String> colECAdherent;
    @FXML private TableColumn<Emprunt, String> colECLivre;
    @FXML private TableColumn<Emprunt, String> colECDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colECDateRetour;
    @FXML private TableColumn<Emprunt, String> colECStatut;

    // ── Tableau retards ────────────────────────────────────────────
    @FXML private TableView<Emprunt>           tableRetards;
    @FXML private TableColumn<Emprunt, String> colRetAdherent;
    @FXML private TableColumn<Emprunt, String> colRetLivre;
    @FXML private TableColumn<Emprunt, String> colRetDateRetourPrevue;
    @FXML private TableColumn<Emprunt, Double> colRetPenalite;

    // ═══════════════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        configurerTableEnCours();
        configurerTableRetards();
        chargerStatistiques();
    }

    private void chargerStatistiques() {
        try {
            long livresDispos   = livreDao.findAll().stream().filter(l -> Boolean.TRUE.equals(l.getDisponible())).count();
            long totalAdherents = adherentDao.findAll().size();
            List<Emprunt> tous  = empruntDao.findAll();

            LocalDate debut = LocalDate.now().withDayOfMonth(1);
            LocalDate fin   = debut.plusMonths(1).minusDays(1);

            long enCours  = tous.stream().filter(e -> e.getDateRetourEffective() == null).count();
            long retards  = tous.stream().filter(e ->
                    e.getDateRetourEffective() == null &&
                    e.getDateRetourPrevue() != null &&
                    e.getDateRetourPrevue().isBefore(LocalDate.now())).count();
            long duMois   = tous.stream().filter(e ->
                    e.getDateEmprunt() != null &&
                    !e.getDateEmprunt().isBefore(debut) &&
                    !e.getDateEmprunt().isAfter(fin)).count();

            if (lblLivresDisponibles != null) lblLivresDisponibles.setText(String.valueOf(livresDispos));
            if (lblTotalAdherents    != null) lblTotalAdherents.setText(String.valueOf(totalAdherents));
            if (lblEmpruntsEnCours   != null) lblEmpruntsEnCours.setText(String.valueOf(enCours));
            if (lblRetards           != null) lblRetards.setText(String.valueOf(retards));
            if (lblEmpruntsduMois    != null) lblEmpruntsduMois.setText(String.valueOf(duMois));

            // Emprunts en cours
            ObservableList<Emprunt> listeEnCours = FXCollections.observableArrayList(
                    tous.stream().filter(e -> e.getDateRetourEffective() == null).collect(Collectors.toList()));
            tableEnCours.setItems(listeEnCours);

            // Retards
            ObservableList<Emprunt> listeRetards = FXCollections.observableArrayList(
                    tous.stream().filter(e ->
                            e.getDateRetourEffective() == null &&
                            e.getDateRetourPrevue() != null &&
                            e.getDateRetourPrevue().isBefore(LocalDate.now()))
                            .collect(Collectors.toList()));
            listeRetards.forEach(Emprunt::calculerPenalite);
            tableRetards.setItems(listeRetards);

        } catch (Exception e) {
            if (lblLivresDisponibles != null) lblLivresDisponibles.setText("0");
            if (lblTotalAdherents    != null) lblTotalAdherents.setText("0");
            if (lblEmpruntsEnCours   != null) lblEmpruntsEnCours.setText("0");
            if (lblRetards           != null) lblRetards.setText("0");
            if (lblEmpruntsduMois    != null) lblEmpruntsduMois.setText("0");
        }
    }

    private void configurerTableEnCours() {
        colECAdherent.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getAdherent() != null
                        ? cd.getValue().getAdherent().getNom() + " " + cd.getValue().getAdherent().getPrenom() : "—"));
        colECLivre.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getLivre() != null ? cd.getValue().getLivre().getTitre() : "—"));
        colECDateEmprunt.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateEmprunt() != null ? cd.getValue().getDateEmprunt().format(FMT) : ""));
        colECDateRetour.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourPrevue() != null ? cd.getValue().getDateRetourPrevue().format(FMT) : ""));
        colECStatut.setCellValueFactory(cd -> new SimpleStringProperty(statut(cd.getValue())));
        colECStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "✔ Rendu"     -> "-fx-text-fill:green; -fx-font-weight:bold;";
                    case "⚠ En retard" -> "-fx-text-fill:red;   -fx-font-weight:bold;";
                    default            -> "-fx-text-fill:orange;-fx-font-weight:bold;";
                });
            }
        });
    }

    private void configurerTableRetards() {
        colRetAdherent.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getAdherent() != null
                        ? cd.getValue().getAdherent().getNom() + " " + cd.getValue().getAdherent().getPrenom() : "—"));
        colRetLivre.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getLivre() != null ? cd.getValue().getLivre().getTitre() : "—"));
        colRetDateRetourPrevue.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourPrevue() != null ? cd.getValue().getDateRetourPrevue().format(FMT) : ""));
        colRetPenalite.setCellValueFactory(new PropertyValueFactory<>("penalite"));
        colRetPenalite.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(String.format("%.0f FCFA", item));
                setStyle("-fx-text-fill:red; -fx-font-weight:bold;");
            }
        });
    }

    private String statut(Emprunt e) {
        if (e.getDateRetourEffective() != null) return "✔ Rendu";
        if (e.getDateRetourPrevue() != null && e.getDateRetourPrevue().isBefore(LocalDate.now())) return "⚠ En retard";
        return "⏳ En cours";
    }

    // ── Navigation ────────────────────────────────────────────────
    @FXML private void handleLivres() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Livre.fxml"));
            Parent root = loader.load();
            loader.<LivreController>getController().setModeBibliothecaire();
            naviguer(root, "Gestion des Livres", btnLivres, 1150, 750);
        } catch (IOException e) { afficherErreur(e); }
    }

    @FXML private void handleCategories() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Categorie.fxml"));
            Parent root = loader.load();
            loader.<CategorieController>getController().setModeBibliothecaire();
            naviguer(root, "Gestion des Catégories", btnCategories, 1150, 750);
        } catch (IOException e) { afficherErreur(e); }
    }

    @FXML private void handleAdherents() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Adherents.fxml"));
            Parent root = loader.load();
            loader.<AdherentController>getController().setModeBibliothecaire();
            naviguer(root, "Gestion des Adhérents", btnAdherents, 1150, 750);
        } catch (IOException e) { afficherErreur(e); }
    }

    @FXML private void handleEmprunts() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Emprunts.fxml"));
            Parent root = loader.load();
            naviguer(root, "Gestion des Emprunts", btnEmprunts, 1150, 750);
        } catch (IOException e) { afficherErreur(e); }
    }

    @FXML private void handleDeconnexion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Authentification.fxml"));
            Parent root = loader.load();
            naviguer(root, "Authentification", btnDeconnexion, 1150, 750);
        } catch (IOException e) { afficherErreur(e); }
    }

    private void naviguer(Parent root, String titre, Button source, int w, int h) {
        Stage stage = (Stage) source.getScene().getWindow();
        stage.setScene(new Scene(root, w, h));
        stage.setTitle(titre + " - Bibliothèque MOMO & AMINA");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setResizable(true);
        stage.centerOnScreen();
        stage.show();
    }

    private void afficherErreur(IOException e) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Erreur");
        a.setHeaderText(null); a.setContentText(e.getMessage()); a.showAndWait();
    }
}
