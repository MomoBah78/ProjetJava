package com.example.javafx;

import Dao.DaoAdherent;
import Dao.EmpruntDAO;
import Dao.LivreDAO;
import Dao.UtilisateurDAO;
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

public class DashboardAdminController {

    private final LivreDAO      livreDao      = new LivreDAO();
    private final DaoAdherent   adherentDao   = new DaoAdherent();
    private final EmpruntDAO    empruntDao    = new EmpruntDAO();
    private final UtilisateurDAO utilisateurDao = new UtilisateurDAO();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Boutons menu ──────────────────────────────────────────────
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnLivres;
    @FXML private Button btnCategories;
    @FXML private Button btnAdherents;
    @FXML private Button btnEmprunts;
    @FXML private Button btnDeconnexion;

    // ── Cartes statistiques ───────────────────────────────────────
    @FXML private Label lblTotalLivres;
    @FXML private Label lblTotalAdherents;
    @FXML private Label lblEmpruntsEnCours;
    @FXML private Label lblRetards;
    @FXML private Label lblEmpruntsduMois;
    @FXML private Label lblUtilisateurs;

    // ── Tableau activités récentes ─────────────────────────────────
    @FXML private TableView<Emprunt>           tableActivites;
    @FXML private TableColumn<Emprunt, String> colActAdherent;
    @FXML private TableColumn<Emprunt, String> colActLivre;
    @FXML private TableColumn<Emprunt, String> colActDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colActDateRetour;
    @FXML private TableColumn<Emprunt, String> colActStatut;

    // ── Tableau retards ────────────────────────────────────────────
    @FXML private TableView<Emprunt>           tableRetards;
    @FXML private TableColumn<Emprunt, String> colRetAdherent;
    @FXML private TableColumn<Emprunt, String> colRetLivre;
    @FXML private TableColumn<Emprunt, String> colRetDateRetourPrevue;
    @FXML private TableColumn<Emprunt, Double> colRetPenalite;

    // ═══════════════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        configurerTableActivites();
        configurerTableRetards();
        chargerStatistiques();
    }

    // ── Statistiques réelles depuis la BDD ────────────────────────
    private void chargerStatistiques() {
        try {
            long totalLivres     = livreDao.findAll().size();
            long totalAdherents  = adherentDao.findAll().size();
            long totalUsers      = utilisateurDao.findAll().size();
            List<Emprunt> tous   = empruntDao.findAll();

            LocalDate debut = LocalDate.now().withDayOfMonth(1);
            LocalDate fin   = debut.plusMonths(1).minusDays(1);

            long enCours   = tous.stream().filter(e -> e.getDateRetourEffective() == null).count();
            long retards   = tous.stream().filter(e ->
                    e.getDateRetourEffective() == null &&
                    e.getDateRetourPrevue() != null &&
                    e.getDateRetourPrevue().isBefore(LocalDate.now())).count();
            long duMois    = tous.stream().filter(e ->
                    e.getDateEmprunt() != null &&
                    !e.getDateEmprunt().isBefore(debut) &&
                    !e.getDateEmprunt().isAfter(fin)).count();

            if (lblTotalLivres    != null) lblTotalLivres.setText(String.valueOf(totalLivres));
            if (lblTotalAdherents != null) lblTotalAdherents.setText(String.valueOf(totalAdherents));
            if (lblEmpruntsEnCours!= null) lblEmpruntsEnCours.setText(String.valueOf(enCours));
            if (lblRetards        != null) lblRetards.setText(String.valueOf(retards));
            if (lblEmpruntsduMois != null) lblEmpruntsduMois.setText(String.valueOf(duMois));
            if (lblUtilisateurs   != null) lblUtilisateurs.setText(String.valueOf(totalUsers));

            // Charger les tableaux
            ObservableList<Emprunt> activites = FXCollections.observableArrayList(
                    tous.stream().sorted((a, b) -> {
                        if (a.getDateEmprunt() == null) return 1;
                        if (b.getDateEmprunt() == null) return -1;
                        return b.getDateEmprunt().compareTo(a.getDateEmprunt());
                    }).limit(10).collect(Collectors.toList())
            );
            tableActivites.setItems(activites);

            ObservableList<Emprunt> listeRetards = FXCollections.observableArrayList(
                    tous.stream().filter(e ->
                            e.getDateRetourEffective() == null &&
                            e.getDateRetourPrevue() != null &&
                            e.getDateRetourPrevue().isBefore(LocalDate.now()))
                            .collect(Collectors.toList())
            );
            listeRetards.forEach(Emprunt::calculerPenalite);
            tableRetards.setItems(listeRetards);

        } catch (Exception e) {
            // Afficher 0 si BDD non connectée
            if (lblTotalLivres    != null) lblTotalLivres.setText("0");
            if (lblTotalAdherents != null) lblTotalAdherents.setText("0");
            if (lblEmpruntsEnCours!= null) lblEmpruntsEnCours.setText("0");
            if (lblRetards        != null) lblRetards.setText("0");
            if (lblEmpruntsduMois != null) lblEmpruntsduMois.setText("0");
            if (lblUtilisateurs   != null) lblUtilisateurs.setText("0");
        }
    }

    private void configurerTableActivites() {
        colActAdherent.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getAdherent() != null
                        ? cd.getValue().getAdherent().getNom() + " " + cd.getValue().getAdherent().getPrenom() : "—"));
        colActLivre.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getLivre() != null ? cd.getValue().getLivre().getTitre() : "—"));
        colActDateEmprunt.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateEmprunt() != null ? cd.getValue().getDateEmprunt().format(FMT) : ""));
        colActDateRetour.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourEffective() != null
                        ? cd.getValue().getDateRetourEffective().format(FMT) : "—"));
        colActStatut.setCellValueFactory(cd -> new SimpleStringProperty(statut(cd.getValue())));
        colActStatut.setCellFactory(col -> new TableCell<>() {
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
    @FXML private void handleUtilisateurs() { naviguer("Utilisateurs.fxml", "Gestion des Utilisateurs", btnUtilisateurs, 1150, 750); }
    @FXML private void handleLivres()       { naviguer("Livre.fxml",         "Gestion des Livres",       btnLivres,       1150, 750); }
    @FXML private void handleCategories()   { naviguer("Categorie.fxml",     "Gestion des Catégories",   btnCategories,   1150, 750); }
    @FXML private void handleAdherents()    { naviguer("Adherents.fxml",     "Gestion des Adhérents",    btnAdherents,    1150, 750); }
    @FXML private void handleEmprunts()     { naviguer("Emprunts.fxml",      "Gestion des Emprunts",     btnEmprunts,     1150, 750); }

    @FXML private void handleDeconnexion() { naviguer("Authentification.fxml", "Authentification - Bibliothèque MOMO & AMINA", btnDeconnexion, 1150, 750); }

    private void naviguer(String fxml, String titre, Button source, int w, int h) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.setScene(new Scene(root, w, h));
            stage.setTitle(titre + " - Bibliothèque MOMO & AMINA");
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Erreur"); a.setHeaderText(null);
            a.setContentText("Impossible d'ouvrir : " + fxml + "\n" + e.getMessage()); a.showAndWait();
        }
    }
}
