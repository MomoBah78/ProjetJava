package com.example.javafx;

import Dao.DaoAdherent;
import Dao.EmpruntDAO;
import com.example.javafx.entities.Adherent;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdherentController {

    private final DaoAdherent adherentDao = new DaoAdherent();
    private final EmpruntDAO empruntDao   = new EmpruntDAO();
    private final ObservableList<Adherent> adherents = FXCollections.observableArrayList();
    private final ObservableList<Emprunt>  historique = FXCollections.observableArrayList();

    private boolean allowDelete = true;
    private String returnDashboardFxml = "DashboardAdmin.fxml";
    private String returnTitle = "Dashboard Administrateur - Bibliothèque MOMO & AMINA";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ── TOP BAR ───────────────────────────────────────────────────
    @FXML private Button    btnRetourDashboard;
    @FXML private TextField searchAdherent;

    // ── TABLE ADHÉRENTS ───────────────────────────────────────────
    @FXML private TableView<Adherent>            tableAdherents;
    @FXML private TableColumn<Adherent, Long>    colId;
    @FXML private TableColumn<Adherent, String>  colMatricule;
    @FXML private TableColumn<Adherent, String>  colNom;
    @FXML private TableColumn<Adherent, String>  colPrenom;
    @FXML private TableColumn<Adherent, String>  colEmail;
    @FXML private TableColumn<Adherent, String>  colTelephone;
    @FXML private TableColumn<Adherent, String>  colAdresse;
    @FXML private TableColumn<Adherent, String>  colDateInscription;
    @FXML private TableColumn<Adherent, Boolean> colActif;
    @FXML private Button                         btnSupprimer;

    // ── FORMULAIRE ────────────────────────────────────────────────
    @FXML private TextField idAdherent;
    @FXML private TextField matricule;
    @FXML private TextField nom;
    @FXML private TextField prenom;
    @FXML private TextField email;
    @FXML private TextField telephone;
    @FXML private TextField adresse;
    @FXML private TextField dateInscription;
    @FXML private CheckBox  actif;

    // ── HISTORIQUE EMPRUNTS ───────────────────────────────────────
    @FXML private TableView<Emprunt>                  tableHistorique;
    @FXML private TableColumn<Emprunt, String>        colEmpLivre;
    @FXML private TableColumn<Emprunt, String>        colEmpDateEmprunt;
    @FXML private TableColumn<Emprunt, String>        colEmpDateRetourPrevue;
    @FXML private TableColumn<Emprunt, String>        colEmpDateRetourEffective;
    @FXML private TableColumn<Emprunt, String>        colEmpStatut;
    @FXML private TableColumn<Emprunt, Double>        colEmpPenalite;

    // ═══════════════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        configurerColonnesAdherents();
        configurerColonnesHistorique();
        chargerAdherents();

        tableAdherents.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> { if (n != null) { remplirFormulaire(n); chargerHistorique(n); } });

        searchAdherent.textProperty().addListener((obs, o, n) -> {
            if (n == null || n.isBlank()) { chargerAdherents(); handleAnnulerAdherent(); }
        });
    }

    // ── Configuration colonnes adhérents ──────────────────────────
    private void configurerColonnesAdherents() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        colDateInscription.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateInscription() != null
                        ? cd.getValue().getDateInscription().format(FMT) : ""));

        // Statut coloré
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        colActif.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item ? "✔ Actif" : "✘ Suspendu");
                setStyle(item ? "-fx-text-fill:green; -fx-font-weight:bold;"
                              : "-fx-text-fill:red;   -fx-font-weight:bold;");
            }
        });

        tableAdherents.setItems(adherents);
    }

    // ── Configuration colonnes historique ─────────────────────────
    private void configurerColonnesHistorique() {
        colEmpLivre.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getLivre() != null ? cd.getValue().getLivre().getTitre() : "—"));

        colEmpDateEmprunt.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateEmprunt() != null ? cd.getValue().getDateEmprunt().toString() : ""));

        colEmpDateRetourPrevue.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourPrevue() != null ? cd.getValue().getDateRetourPrevue().toString() : ""));

        colEmpDateRetourEffective.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourEffective() != null ? cd.getValue().getDateRetourEffective().toString() : "En cours"));

        // Statut coloré
        colEmpStatut.setCellValueFactory(cd -> {
            Emprunt e = cd.getValue();
            if (e.getDateRetourEffective() != null) return new SimpleStringProperty("Rendu");
            if (e.getDateRetourPrevue() != null && e.getDateRetourPrevue().isBefore(java.time.LocalDate.now()))
                return new SimpleStringProperty("En retard");
            return new SimpleStringProperty("En cours");
        });
        colEmpStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "Rendu"    -> "-fx-text-fill:green; -fx-font-weight:bold;";
                    case "En retard"-> "-fx-text-fill:red;   -fx-font-weight:bold;";
                    default         -> "-fx-text-fill:orange;-fx-font-weight:bold;";
                });
            }
        });

        colEmpPenalite.setCellValueFactory(new PropertyValueFactory<>("penalite"));
        tableHistorique.setItems(historique);
    }

    // ── Chargements ───────────────────────────────────────────────
    private void chargerAdherents() {
        adherents.clear();
        adherents.addAll(adherentDao.findAll());
    }

    private void chargerHistorique(Adherent a) {
        historique.clear();
        if (a.getId() != null)
            historique.addAll(empruntDao.findByAdherentId(a.getId()));
    }

    // ── Formulaire ────────────────────────────────────────────────
    private void remplirFormulaire(Adherent a) {
        idAdherent.setText(a.getId() != null ? a.getId().toString() : "");
        matricule.setText(a.getMatricule() != null ? a.getMatricule() : "");
        nom.setText(a.getNom() != null ? a.getNom() : "");
        prenom.setText(a.getPrenom() != null ? a.getPrenom() : "");
        email.setText(a.getEmail() != null ? a.getEmail() : "");
        telephone.setText(a.getTelephone() != null ? a.getTelephone() : "");
        adresse.setText(a.getAdresse() != null ? a.getAdresse() : "");
        dateInscription.setText(a.getDateInscription() != null ? a.getDateInscription().format(FMT) : "");
        actif.setSelected(Boolean.TRUE.equals(a.getActif()));
    }

    @FXML
    private void handleAnnulerAdherent() {
        idAdherent.clear(); matricule.clear(); nom.clear(); prenom.clear();
        email.clear(); telephone.clear(); adresse.clear();
        dateInscription.clear(); actif.setSelected(false);
        historique.clear();
        tableAdherents.getSelectionModel().clearSelection();
    }

    // ── Rechercher ────────────────────────────────────────────────
    @FXML
    private void handleRechercherAdherent() {
        String kw = searchAdherent.getText().trim().toLowerCase();
        if (!kw.isEmpty()) {
            chargerAdherents();
            ObservableList<Adherent> filtered = adherents.filtered(a ->
                    (a.getMatricule() != null && a.getMatricule().toLowerCase().contains(kw)) ||
                            (a.getNom() != null && a.getNom().toLowerCase().contains(kw)) ||
                            (a.getPrenom() != null && a.getPrenom().toLowerCase().contains(kw)) ||
                            (a.getEmail() != null && a.getEmail().toLowerCase().contains(kw))
            );
            if (filtered.isEmpty()) {
                afficherInfo("Aucun résultat", "Aucun adhérent ne correspond à votre recherche.");
                tableAdherents.setItems(adherents);
            } else {
                tableAdherents.setItems(filtered);
                tableAdherents.getSelectionModel().selectFirst();
            }
        } else {
            chargerAdherents();
            return;
        }
    }

    // ── Inscrire (Ajouter) ────────────────────────────────────────
    @FXML
    private void handleEnregistrerAdherent() {
        if (!valider()) return;
        try {
            Adherent a = new Adherent();
            a.setMatricule(matricule.getText().trim());
            a.setNom(nom.getText().trim());
            a.setPrenom(prenom.getText().trim());
            a.setEmail(email.getText().trim());
            a.setTelephone(telephone.getText().trim());
            a.setAdresse(adresse.getText().trim());
            a.setActif(actif.isSelected());
            a.setDateInscription(LocalDateTime.now());
            adherentDao.save(a);
            chargerAdherents();
            idAdherent.setText(a.getId() != null ? a.getId().toString() : "");
            dateInscription.setText(a.getDateInscription().format(FMT));
            afficherInfo("Succès", "Adhérent inscrit avec succès !");
        } catch (Exception e) { afficherErreur("Erreur", e.getMessage()); }
    }

    // ── Modifier ──────────────────────────────────────────────────
    @FXML
    private void handleModifierAdherent() {
        Adherent selected = tableAdherents.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Sélectionnez un adhérent."); return; }
        if (!valider()) return;
        try {
            selected.setMatricule(matricule.getText().trim());
            selected.setNom(nom.getText().trim());
            selected.setPrenom(prenom.getText().trim());
            selected.setEmail(email.getText().trim());
            selected.setTelephone(telephone.getText().trim());
            selected.setAdresse(adresse.getText().trim());
            selected.setActif(actif.isSelected());
            adherentDao.update(selected);
            chargerAdherents();
            afficherInfo("Succès", "Adhérent modifié avec succès !");
        } catch (Exception e) { afficherErreur("Erreur", e.getMessage()); }
    }

    // ── Supprimer ────────────────────────────────────────────────
    @FXML
    private void handleSupprimerAdherent() {
        if (!allowDelete) { afficherAvertissement("Non autorisé", "La suppression est réservée à l'administrateur."); return; }
        Adherent selected = tableAdherents.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Sélectionnez un adhérent."); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Confirmation"); c.setHeaderText(null);
        c.setContentText("Supprimer l'adhérent « " + selected.getNom() + " " + selected.getPrenom() + " » ?");
        c.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try { adherentDao.delete(selected); chargerAdherents(); handleAnnulerAdherent(); afficherInfo("Succès", "Adhérent supprimé !"); }
                catch (Exception e) { afficherErreur("Erreur", e.getMessage()); }
            }
        });
    }

    // ── Suspension / Réactivation ─────────────────────────────────
    @FXML
    private void handleSuspendreReactiver() {
        Adherent selected = tableAdherents.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Sélectionnez un adhérent."); return; }
        boolean nouvelEtat = !Boolean.TRUE.equals(selected.getActif());
        String action = nouvelEtat ? "réactiver" : "suspendre";
        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Confirmation"); c.setHeaderText(null);
        c.setContentText("Voulez-vous " + action + " l'adhérent « " + selected.getNom() + " » ?");
        c.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    selected.setActif(nouvelEtat);
                    adherentDao.update(selected);
                    chargerAdherents();
                    actif.setSelected(nouvelEtat);
                    afficherInfo("Succès", "Adhérent " + (nouvelEtat ? "réactivé" : "suspendu") + " !");
                } catch (Exception e) { afficherErreur("Erreur", e.getMessage()); }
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

    // ── Validation ────────────────────────────────────────────────
    private boolean valider() {
        StringBuilder err = new StringBuilder();
        if (matricule.getText().isBlank()) err.append("- Matricule obligatoire\n");
        if (nom.getText().isBlank())       err.append("- Nom obligatoire\n");
        if (prenom.getText().isBlank())    err.append("- Prénom obligatoire\n");
        if (err.length() > 0) { afficherAvertissement("Champs manquants", err.toString()); return false; }
        return true;
    }

    // ── Alertes ───────────────────────────────────────────────────
    private void afficherInfo(String t, String m)          { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherAvertissement(String t, String m) { Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherErreur(String t, String m)        { Alert a = new Alert(Alert.AlertType.ERROR);       a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
