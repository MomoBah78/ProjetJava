package com.example.javafx;

import Dao.DaoAdherent;
import Dao.EmpruntDAO;
import Dao.LivreDAO;
import Dao.UtilisateurDAO;
import com.example.javafx.entities.*;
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
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EmpruntsController {

    private final EmpruntDAO    empruntDao   = new EmpruntDAO();
    private final LivreDAO      livreDao     = new LivreDAO();
    private final DaoAdherent   adherentDao  = new DaoAdherent();
    private final UtilisateurDAO utilisateurDao = new UtilisateurDAO();

    private final ObservableList<Emprunt>  tousLesEmprunts = FXCollections.observableArrayList();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String returnDashboardFxml = "DashboardBibliothequaire.fxml";
    private String returnTitle         = "Dashboard Bibliothécaire - Bibliothèque MOMO & AMINA";

    // ── TOP BAR ───────────────────────────────────────────────────
    @FXML private Button    btnRetourDashboard;
    @FXML private TextField searchEmprunt;

    // ── FILTRES ───────────────────────────────────────────────────
    @FXML private ToggleButton btnTous;
    @FXML private ToggleButton btnEnCours;
    @FXML private ToggleButton btnRetards;

    // ── TABLE EMPRUNTS ────────────────────────────────────────────
    @FXML private TableView<Emprunt>             tableEmprunts;
    @FXML private TableColumn<Emprunt, Long>     colId;
    @FXML private TableColumn<Emprunt, String>   colLivre;
    @FXML private TableColumn<Emprunt, String>   colAdherent;
    @FXML private TableColumn<Emprunt, String>   colUtilisateur;
    @FXML private TableColumn<Emprunt, String>   colDateEmprunt;
    @FXML private TableColumn<Emprunt, String>   colDateRetourPrevue;
    @FXML private TableColumn<Emprunt, String>   colDateRetourEffective;
    @FXML private TableColumn<Emprunt, String>   colStatut;
    @FXML private TableColumn<Emprunt, Double>   colPenalite;

    // ── FORMULAIRE ────────────────────────────────────────────────
    @FXML private TextField             idEmprunt;
    @FXML private ComboBox<Livre>       livreCombo;
    @FXML private ComboBox<Adherent>    adherentCombo;
    @FXML private DatePicker            dateEmprunt;
    @FXML private DatePicker            dateRetourPrevue;
    @FXML private DatePicker            dateRetourEffective;
    @FXML private TextField             penalite;

    // ═══════════════════════════════════════════════════════════════
    @FXML
    public void initialize() {
        configurerColonnes();
        chargerCombos();
        chargerEmprunts();

        tableEmprunts.getSelectionModel().selectedItemProperty().addListener(
                (obs, o, n) -> { if (n != null) remplirFormulaire(n); });

        searchEmprunt.textProperty().addListener((obs, o, n) -> filtrer());
    }

    // ── Colonnes ──────────────────────────────────────────────────
    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        colLivre.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getLivre() != null ? cd.getValue().getLivre().getTitre() : "—"));

        colAdherent.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getAdherent() != null
                        ? cd.getValue().getAdherent().getNom() + " " + cd.getValue().getAdherent().getPrenom() : "—"));

        colUtilisateur.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getUtilisateur() != null ? cd.getValue().getUtilisateur().getLogin() : "—"));

        colDateEmprunt.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateEmprunt() != null ? cd.getValue().getDateEmprunt().format(FMT) : ""));

        colDateRetourPrevue.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourPrevue() != null ? cd.getValue().getDateRetourPrevue().format(FMT) : ""));

        colDateRetourEffective.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDateRetourEffective() != null
                        ? cd.getValue().getDateRetourEffective().format(FMT) : "—"));

        // Statut calculé + coloré
        colStatut.setCellValueFactory(cd -> new SimpleStringProperty(calculerStatut(cd.getValue())));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "✔ Rendu"      -> "-fx-text-fill:green;  -fx-font-weight:bold;";
                    case "⚠ En retard"  -> "-fx-text-fill:red;    -fx-font-weight:bold;";
                    default             -> "-fx-text-fill:orange; -fx-font-weight:bold;";
                });
            }
        });

        colPenalite.setCellValueFactory(new PropertyValueFactory<>("penalite"));
        colPenalite.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item > 0 ? String.format("%.0f FCFA", item) : "—");
                setStyle(item > 0 ? "-fx-text-fill:red; -fx-font-weight:bold;" : "");
            }
        });
    }

    // ── Combos ────────────────────────────────────────────────────
    private void chargerCombos() {
        // Livres disponibles seulement
        List<Livre> livresDispos = livreDao.findAll().stream()
                .filter(l -> Boolean.TRUE.equals(l.getDisponible())).toList();
        livreCombo.setItems(FXCollections.observableArrayList(livresDispos));
        livreCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Livre l)      { return l != null ? l.getTitre() + " [" + l.getIsbn() + "]" : ""; }
            @Override public Livre fromString(String s)    { return null; }
        });

        adherentCombo.setItems(FXCollections.observableArrayList(adherentDao.findAll()));
        adherentCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Adherent a)   { return a != null ? a.getMatricule() + " - " + a.getNom() + " " + a.getPrenom() : ""; }
            @Override public Adherent fromString(String s) { return null; }
        });
    }

    // ── Chargement ────────────────────────────────────────────────
    private void chargerEmprunts() {
        tousLesEmprunts.clear();
        tousLesEmprunts.addAll(empruntDao.findAll());
        // Recalculer les pénalités à chaque chargement
        tousLesEmprunts.forEach(e -> { e.calculerPenalite(); });
        tableEmprunts.setItems(tousLesEmprunts);
    }

    // ── Filtres ───────────────────────────────────────────────────
    @FXML private void handleFiltrerTous()     { tableEmprunts.setItems(tousLesEmprunts); }

    @FXML private void handleFiltrerEnCours() {
        tableEmprunts.setItems(tousLesEmprunts.filtered(e ->
                e.getDateRetourEffective() == null));
    }

    @FXML private void handleFiltrerRetards() {
        tableEmprunts.setItems(tousLesEmprunts.filtered(e ->
                e.getDateRetourEffective() == null &&
                e.getDateRetourPrevue() != null &&
                e.getDateRetourPrevue().isBefore(LocalDate.now())));
    }

    private void filtrer() {
        String kw = searchEmprunt.getText().trim().toLowerCase();
        if (kw.isBlank()) { tableEmprunts.setItems(tousLesEmprunts); return; }
        tableEmprunts.setItems(tousLesEmprunts.filtered(e ->
                (e.getLivre()    != null && e.getLivre().getTitre().toLowerCase().contains(kw))   ||
                (e.getAdherent() != null && (e.getAdherent().getNom().toLowerCase().contains(kw)
                        || e.getAdherent().getPrenom().toLowerCase().contains(kw)
                        || e.getAdherent().getMatricule().toLowerCase().contains(kw)))
        ));
    }

    // ── Formulaire ────────────────────────────────────────────────
    private void remplirFormulaire(Emprunt e) {
        idEmprunt.setText(e.getId() != null ? e.getId().toString() : "");
        livreCombo.setValue(e.getLivre());
        adherentCombo.setValue(e.getAdherent());
        dateEmprunt.setValue(e.getDateEmprunt());
        dateRetourPrevue.setValue(e.getDateRetourPrevue());
        dateRetourEffective.setValue(e.getDateRetourEffective());
        penalite.setText(e.getPenalite() != null && e.getPenalite() > 0
                ? String.format("%.0f FCFA", e.getPenalite()) : "0 FCFA");
    }

    @FXML
    private void handleNouvelEmprunt() {
        idEmprunt.clear();
        livreCombo.setValue(null);
        adherentCombo.setValue(null);
        dateEmprunt.setValue(LocalDate.now());
        dateRetourPrevue.setValue(LocalDate.now().plusDays(14));
        dateRetourEffective.setValue(null);
        penalite.setText("0 FCFA");
        tableEmprunts.getSelectionModel().clearSelection();
        // Recharger les livres disponibles
        chargerCombos();
    }

    // ── Enregistrer un emprunt ────────────────────────────────────
    @FXML
    private void handleEnregistrerEmprunt() {
        Livre    livreSelectionne    = livreCombo.getValue();
        Adherent adherentSelectionne = adherentCombo.getValue();

        if (livreSelectionne == null) { afficherAvertissement("Champ requis", "Veuillez sélectionner un livre."); return; }
        if (adherentSelectionne == null) { afficherAvertissement("Champ requis", "Veuillez sélectionner un adhérent."); return; }
        if (!Boolean.TRUE.equals(adherentSelectionne.getActif())) {
            afficherAvertissement("Adhérent suspendu", "Cet adhérent est suspendu. L'emprunt est impossible."); return;
        }
        if (!Boolean.TRUE.equals(livreSelectionne.getDisponible())) {
            afficherAvertissement("Livre indisponible", "Ce livre n'est pas disponible pour l'emprunt."); return;
        }
        if (dateEmprunt.getValue() == null)       { afficherAvertissement("Champ requis", "Date d'emprunt requise."); return; }
        if (dateRetourPrevue.getValue() == null)   { afficherAvertissement("Champ requis", "Date de retour prévue requise."); return; }
        if (dateRetourPrevue.getValue().isBefore(dateEmprunt.getValue())) {
            afficherAvertissement("Date invalide", "La date de retour prévue doit être après la date d'emprunt."); return;
        }

        try {
            Emprunt emprunt = new Emprunt();
            emprunt.setLivre(livreSelectionne);
            emprunt.setAdherent(adherentSelectionne);
            emprunt.setDateEmprunt(dateEmprunt.getValue());
            emprunt.setDateRetourPrevue(dateRetourPrevue.getValue());

            // Utiliser un utilisateur par défaut (à remplacer par la session)
            List<Utilisateur> users = utilisateurDao.findAll();
            if (!users.isEmpty()) emprunt.setUtilisateur(users.get(0));

            empruntDao.save(emprunt);

            // Mettre à jour la disponibilité du livre
            livreSelectionne.setDisponible(false);
            livreDao.update(livreSelectionne);

            chargerEmprunts();
            chargerCombos();
            afficherInfo("Succès", "Emprunt enregistré avec succès !\nRetour prévu le : " + dateRetourPrevue.getValue().format(FMT));

        } catch (Exception ex) { afficherErreur("Erreur", ex.getMessage()); }
    }

    // ── Enregistrer un retour ─────────────────────────────────────
    @FXML
    private void handleEnregistrerRetour() {
        Emprunt selected = tableEmprunts.getSelectionModel().getSelectedItem();
        if (selected == null) { afficherAvertissement("Sélection requise", "Sélectionnez un emprunt dans la liste."); return; }
        if (selected.getDateRetourEffective() != null) {
            afficherAvertissement("Déjà retourné", "Ce livre a déjà été retourné le " + selected.getDateRetourEffective().format(FMT)); return;
        }

        LocalDate dateRetour = dateRetourEffective.getValue() != null ? dateRetourEffective.getValue() : LocalDate.now();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de retour");
        confirm.setHeaderText(null);
        confirm.setContentText("Confirmer le retour du livre « " + selected.getLivre().getTitre() + " » ?\nDate de retour : " + dateRetour.format(FMT));
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    selected.setDateRetourEffective(dateRetour); // déclenche calculerPenalite()
                    empruntDao.update(selected);

                    // Remettre le livre disponible
                    Livre livre = selected.getLivre();
                    livre.setDisponible(true);
                    livreDao.update(livre);

                    chargerEmprunts();
                    chargerCombos();
                    remplirFormulaire(selected);

                    double pen = selected.getPenalite() != null ? selected.getPenalite() : 0;
                    String msg = "Retour enregistré avec succès !";
                    if (pen > 0) msg += "\n⚠ Pénalité de retard : " + String.format("%.0f FCFA", pen);
                    afficherInfo("Retour enregistré", msg);

                } catch (Exception ex) { afficherErreur("Erreur", ex.getMessage()); }
            }
        });
    }

    // ── Annuler formulaire ────────────────────────────────────────
    @FXML
    private void handleAnnuler() {
        idEmprunt.clear(); livreCombo.setValue(null); adherentCombo.setValue(null);
        dateEmprunt.setValue(null); dateRetourPrevue.setValue(null);
        dateRetourEffective.setValue(null); penalite.setText("");
        tableEmprunts.getSelectionModel().clearSelection();
    }

    // ── Mode Admin / Bibliothécaire ───────────────────────────────
    public void setModeAdmin() {
        returnDashboardFxml = "DashboardAdmin.fxml";
        returnTitle = "Dashboard Administrateur - Bibliothèque MOMO & AMINA";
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

    // ── Utilitaire statut ─────────────────────────────────────────
    private String calculerStatut(Emprunt e) {
        if (e.getDateRetourEffective() != null) return "✔ Rendu";
        if (e.getDateRetourPrevue() != null && e.getDateRetourPrevue().isBefore(LocalDate.now()))
            return "⚠ En retard";
        return "⏳ En cours";
    }

    // ── Alertes ───────────────────────────────────────────────────
    private void afficherInfo(String t, String m)          { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherAvertissement(String t, String m) { Alert a = new Alert(Alert.AlertType.WARNING);     a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
    private void afficherErreur(String t, String m)        { Alert a = new Alert(Alert.AlertType.ERROR);       a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait(); }
}
