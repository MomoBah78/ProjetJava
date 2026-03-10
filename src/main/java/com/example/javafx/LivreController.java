package com.example.javafx;

import Dao.CategorieDAO;
import Dao.LivreDAO;
import com.example.javafx.entities.Categorie;
import com.example.javafx.entities.Livre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.Year;
import java.util.List;

public class LivreController {

    private final LivreDAO livreDao = new LivreDAO();
    private final CategorieDAO categorieDao = new CategorieDAO();
    private final ObservableList<Livre> livres = FXCollections.observableArrayList();

    private boolean allowDelete = true;
    private String returnDashboardFxml = "DashboardAdmin.fxml";
    private String returnTitle = "Dashboard Administrateur - Bibliothèque MOMO & AMINA";

    // TOP BAR
    @FXML private Button btnRetourDashboard;
    @FXML private TextField searchLivre;

    // TABLE
    @FXML private TableView<Livre> tableLivres;
    @FXML private TableColumn<Livre, Long>    colId;
    @FXML private TableColumn<Livre, String>  colIsbn;
    @FXML private TableColumn<Livre, String>  colTitre;
    @FXML private TableColumn<Livre, String>  colAuteur;
    @FXML private TableColumn<Livre, String>  colCategorie;
    @FXML private TableColumn<Livre, String>  colAnneePublication;
    @FXML private TableColumn<Livre, Integer> colExemplaires;
    @FXML private TableColumn<Livre, Boolean> colDisponible;

    // FORMULAIRE
    @FXML private TextField            idLivre;
    @FXML private TextField            isbn;
    @FXML private TextField            titre;
    @FXML private TextField            auteur;
    @FXML private ComboBox<Categorie>  categorieCombo;
    @FXML private TextField            anneePublication;
    @FXML private TextField            nombreExemplaires;
    @FXML private CheckBox             disponible;
    @FXML private Button               btnSupprimer;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerCategories();
        chargerLivres();

        tableLivres.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> { if (n != null) remplirFormulaire(n); });

        searchLivre.textProperty().addListener((obs, o, n) -> {
            if (n == null || n.isBlank()) { chargerLivres(); handleAnnulerLivre(); }
        });
    }

    // ── Colonnes ──────────────────────────────────────────────────
    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));

        colCategorie.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getCategorie() != null ? cd.getValue().getCategorie().getLibelle() : "—"));

        colAnneePublication.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getAnneePublication() != null ? cd.getValue().getAnneePublication().toString() : ""));

        colExemplaires.setCellValueFactory(new PropertyValueFactory<>("nombreExemplaires"));

        // Disponibilité colorée
        colDisponible.setCellValueFactory(new PropertyValueFactory<>("disponible"));
        colDisponible.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item ? "✔ Disponible" : "✘ Indisponible");
                setStyle(item ? "-fx-text-fill: green; -fx-font-weight:bold;"
                              : "-fx-text-fill: red;   -fx-font-weight:bold;");
            }
        });

        tableLivres.setItems(livres);
    }

    // ── Chargements ───────────────────────────────────────────────
    private void chargerLivres() {
        livres.clear();
        livres.addAll(livreDao.findAll());
    }

    private void chargerCategories() {
        List<Categorie> cats = categorieDao.findAll();
        categorieCombo.setItems(FXCollections.observableArrayList(cats));
        categorieCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Categorie c)  { return c != null ? c.getLibelle() : ""; }
            @Override public Categorie fromString(String s){ return null; }
        });
    }

    // ── Formulaire ────────────────────────────────────────────────
    private void remplirFormulaire(Livre l) {
        idLivre.setText(l.getId() != null ? l.getId().toString() : "");
        isbn.setText(l.getIsbn() != null ? l.getIsbn() : "");
        titre.setText(l.getTitre() != null ? l.getTitre() : "");
        auteur.setText(l.getAuteur() != null ? l.getAuteur() : "");
        categorieCombo.setValue(l.getCategorie());
        anneePublication.setText(l.getAnneePublication() != null ? l.getAnneePublication().toString() : "");
        nombreExemplaires.setText(l.getNombreExemplaires() != null ? l.getNombreExemplaires().toString() : "");
        disponible.setSelected(Boolean.TRUE.equals(l.getDisponible()));
    }

    @FXML
    private void handleAnnulerLivre() {
        idLivre.clear(); isbn.clear(); titre.clear(); auteur.clear();
        categorieCombo.setValue(null); anneePublication.clear();
        nombreExemplaires.clear(); disponible.setSelected(false);
        tableLivres.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleNouveauLivre() { handleAnnulerLivre(); }

    // ── Recherche ─────────────────────────────────────────────────
    @FXML
    private void handleRechercherLivre() {
        String kw = searchLivre.getText().trim().toLowerCase();
        if (kw.isEmpty()) { chargerLivres(); return; }

        chargerLivres();
        ObservableList<Livre> filtered = livres.filtered(l ->
                (l.getIsbn()   != null && l.getIsbn().toLowerCase().contains(kw))   ||
                (l.getTitre()  != null && l.getTitre().toLowerCase().contains(kw))  ||
                (l.getAuteur() != null && l.getAuteur().toLowerCase().contains(kw))
        );
        if (filtered.isEmpty()) {
            afficherInfo("Aucun résultat", "Aucun livre ne correspond à votre recherche.");
            tableLivres.setItems(livres);
        } else {
            tableLivres.setItems(filtered);
            tableLivres.getSelectionModel().selectFirst();
            Livre first = tableLivres.getSelectionModel().getSelectedItem();
            if (first != null) remplirFormulaire(first);
        }
    }

    // ── Enregistrer (Ajouter ou Modifier) ─────────────────────────
    @FXML
    private void handleEnregistrerLivre() {
        String isbnVal   = isbn.getText().trim();
        String titreVal  = titre.getText().trim();
        String auteurVal = auteur.getText().trim();
        String anneeVal  = anneePublication.getText().trim();
        String nbExVal   = nombreExemplaires.getText().trim();

        if (isbnVal.isEmpty() || titreVal.isEmpty() || auteurVal.isEmpty()) {
            afficherAvertissement("Champs obligatoires", "ISBN, Titre et Auteur sont obligatoires.");
            return;
        }

        try {
            Livre livre;
            String idText = idLivre.getText().trim();
            if (!idText.isEmpty()) {
                Long id = Long.parseLong(idText);
                livre = livreDao.findById(id);
                if (livre == null) livre = new Livre();
            } else {
                livre = new Livre();
            }

            livre.setIsbn(isbnVal);
            livre.setTitre(titreVal);
            livre.setAuteur(auteurVal);
            livre.setCategorie(categorieCombo.getValue());

            if (!anneeVal.isEmpty()) {
                try { livre.setAnneePublication(Year.parse(anneeVal)); }
                catch (Exception e) { afficherAvertissement("Année invalide", "Format attendu : ex. 2024"); return; }
            } else { livre.setAnneePublication(null); }

            if (!nbExVal.isEmpty()) {
                try { livre.setNombreExemplaires(Integer.parseInt(nbExVal)); }
                catch (NumberFormatException e) { afficherAvertissement("Nombre invalide", "Nombre d'exemplaires invalide."); return; }
            }

            livre.setDisponible(disponible.isSelected());

            if (livre.getId() == null) livreDao.save(livre);
            else livreDao.update(livre);

            chargerLivres();
            idLivre.setText(livre.getId() != null ? livre.getId().toString() : "");
            afficherInfo("Succès", "Livre enregistré avec succès !");

        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible d'enregistrer le livre : " + e.getMessage());
        }
    }

    // ── Supprimer ─────────────────────────────────────────────────
    @FXML
    private void handleSupprimerLivre() {
        if (!allowDelete) { afficherAvertissement("Non autorisé", "La suppression est réservée à l'administrateur."); return; }
        Livre selected = tableLivres.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Veuillez sélectionner un livre."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation"); confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le livre « " + selected.getTitre() + " » ?");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try { livreDao.delete(selected); chargerLivres(); handleAnnulerLivre(); afficherInfo("Succès", "Livre supprimé !"); }
                catch (Exception e) { afficherErreur("Erreur", e.getMessage()); }
            }
        });
    }

    // ── Mode Bibliothécaire ───────────────────────────────────────
    public void setModeBibliothecaire() {
        allowDelete = false;
        returnDashboardFxml = "DashboardBibliothequaire.fxml";
        returnTitle = "Dashboard Bibliothécaire - Bibliothèque MOMO & AMINA";
        if (btnSupprimer != null) { btnSupprimer.setVisible(false); btnSupprimer.setManaged(false); }
    }

    // ── Retour Dashboard ─────────────────────────────────────────
    @FXML
    private void handleRetourDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(returnDashboardFxml));
            Parent root = loader.load();
            Stage stage = (Stage) btnRetourDashboard.getScene().getWindow();
            stage.setScene(new Scene(root, 1150, 750));
            stage.setTitle(returnTitle);
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.setResizable(true);
            stage.centerOnScreen(); stage.show();
        } catch (IOException e) { afficherErreur("Erreur", e.getMessage()); }
    }

    // ── Alertes ───────────────────────────────────────────────────
    private void afficherInfo(String t, String m)         { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherAvertissement(String t, String m){ Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherErreur(String t, String m)       { Alert a = new Alert(Alert.AlertType.ERROR);       a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
