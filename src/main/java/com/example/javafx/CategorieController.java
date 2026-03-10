package com.example.javafx;

import Dao.CategorieDAO;
import com.example.javafx.entities.Categorie;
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
import java.util.List;

public class CategorieController {

    private final CategorieDAO categorieDao = new CategorieDAO();
    private final ObservableList<Categorie> categories = FXCollections.observableArrayList();

    /** true = accès Admin (suppression autorisée), false = accès Bibliothécaire (suppression interdite) */
    private boolean allowDelete = true;
    private String returnDashboardFxml = "DashboardAdmin.fxml";
    private String returnTitle = "Dashboard Administrateur - Bibliothèque MOMO & AMINA";

    @FXML
    private Button btnRetourDashboard;

    @FXML
    private Button btnSupprimer;

    @FXML
    private TextField searchCategorie;

    @FXML
    private TableView<Categorie> tableCategories;

    @FXML
    private TableColumn<Categorie, Long> colId;

    @FXML
    private TableColumn<Categorie, String> colLibelle;

    @FXML
    private TableColumn<Categorie, String> colDescription;

    @FXML
    private TextField idCategorie;

    @FXML
    private TextField libelle;

    @FXML
    private TextArea description;

    @FXML
    public void initialize() {
        configureTable();
        loadCategories();
        configureSelectionListener();
        configureSearchListener();
    }

    private void configureTable() {
        if (colId != null) {
            colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        }
        if (colLibelle != null) {
            colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        }
        if (colDescription != null) {
            colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        }

        if (tableCategories != null) {
            tableCategories.setItems(categories);
        }
    }

    private void configureSelectionListener() {
        if (tableCategories != null) {
            tableCategories.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
                if (newSel != null) {
                    populateForm(newSel);
                }
            });
        }
    }

    private void configureSearchListener() {
        if (searchCategorie != null && tableCategories != null) {
            searchCategorie.textProperty().addListener((obs, oldVal, newVal) -> {
                String value = newVal != null ? newVal.trim() : "";
                if (value.isEmpty()) {
                    loadCategories();
                    tableCategories.setItems(categories);
                    tableCategories.getSelectionModel().clearSelection();
                    handleAnnulerCategorie();
                }
            });
        }
    }

    private void populateForm(Categorie categorie) {
        if (idCategorie != null) {
            idCategorie.setText(categorie.getId() != null ? categorie.getId().toString() : "");
        }
        if (libelle != null) {
            libelle.setText(categorie.getLibelle());
        }
        if (description != null) {
            description.setText(categorie.getDescription());
        }
    }

    private void loadCategories() {
        categories.clear();
        List<Categorie> list = categorieDao.findAll();
        categories.addAll(list);
    }

    @FXML
    private void handleRechercherCategorie() {
        if (tableCategories == null) {
            return;
        }

        String keyword = searchCategorie != null ? searchCategorie.getText().trim().toLowerCase() : "";

        if (keyword.isEmpty()) {
            loadCategories();
            tableCategories.setItems(categories);
            tableCategories.getSelectionModel().clearSelection();
            handleAnnulerCategorie();
            return;
        }

        loadCategories();

        ObservableList<Categorie> filtered = FXCollections.observableArrayList();
        for (Categorie c : categories) {
            if (c == null) continue;
            boolean matches =
                    (c.getLibelle() != null && c.getLibelle().toLowerCase().contains(keyword)) ||
                    (c.getDescription() != null && c.getDescription().toLowerCase().contains(keyword));

            if (matches) {
                filtered.add(c);
            }
        }

        if (filtered.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Aucun résultat");
            alert.setHeaderText(null);
            alert.setContentText("Aucune catégorie ne correspond à votre recherche.");
            alert.showAndWait();

            tableCategories.setItems(categories);
            tableCategories.getSelectionModel().clearSelection();
            handleAnnulerCategorie();
        } else {
            tableCategories.setItems(filtered);
            tableCategories.getSelectionModel().selectFirst();
            Categorie first = tableCategories.getSelectionModel().getSelectedItem();
            if (first != null) {
                populateForm(first);
            }
        }
    }

    @FXML
    private void handleNouvelleCategorie() {
        handleAnnulerCategorie();
        if (tableCategories != null) {
            tableCategories.getSelectionModel().clearSelection();
        }
    }

    private Categorie getSelectedCategorieOrWarn() {
        Categorie selected = tableCategories != null ? tableCategories.getSelectionModel().getSelectedItem() : null;
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune catégorie sélectionnée");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une catégorie dans la liste.");
            alert.showAndWait();
        }
        return selected;
    }

    @FXML
    private void handleEnregistrerCategorie() {
        String libelleVal = libelle != null ? libelle.getText().trim() : "";
        String descriptionVal = description != null ? description.getText().trim() : "";

        if (libelleVal.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Champs obligatoires");
            alert.setHeaderText(null);
            alert.setContentText("Le libellé de la catégorie est obligatoire.");
            alert.showAndWait();
            return;
        }

        try {
            Categorie categorie;
            Long id = null;
            if (idCategorie != null) {
                String idText = idCategorie.getText().trim();
                if (!idText.isEmpty()) {
                    id = Long.parseLong(idText);
                }
            }

            if (id != null) {
                categorie = categorieDao.findById(id);
                if (categorie == null) {
                    categorie = new Categorie();
                    categorie.setId(id);
                }
            } else {
                categorie = new Categorie();
            }

            categorie.setLibelle(libelleVal);
            categorie.setDescription(descriptionVal);

            if (categorie.getId() == null) {
                categorieDao.save(categorie);
            } else {
                categorieDao.update(categorie);
            }

            loadCategories();

            if (idCategorie != null) {
                idCategorie.setText(categorie.getId() != null ? categorie.getId().toString() : "");
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Catégorie enregistrée avec succès.");
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors de l'enregistrement de la catégorie: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleAnnulerCategorie() {
        if (idCategorie != null) {
            idCategorie.clear();
        }
        if (libelle != null) {
            libelle.clear();
        }
        if (description != null) {
            description.clear();
        }
    }

    /**
     * À appeler après le chargement du FXML quand la page est ouverte depuis le Dashboard Bibliothécaire :
     * masque le bouton Supprimer et fait revenir vers le dashboard bibliothécaire.
     */
    public void setModeBibliothecaire() {
        allowDelete = false;
        returnDashboardFxml = "DashboardBibliothequaire.fxml";
        returnTitle = "Dashboard Bibliothécaire - Bibliothèque MOMO & AMINA";
        if (btnSupprimer != null) {
            btnSupprimer.setVisible(false);
            btnSupprimer.setManaged(false);
        }
    }

    @FXML
    private void handleSupprimerCategorie() {
        if (!allowDelete) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Action non autorisée");
            alert.setHeaderText(null);
            alert.setContentText("La suppression d'une catégorie est réservée à l'administrateur.");
            alert.showAndWait();
            return;
        }

        Categorie selected = getSelectedCategorieOrWarn();
        if (selected == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText(null);
        confirm.setContentText("Voulez-vous vraiment supprimer cette catégorie ?");
        confirm.showAndWait().ifPresent(buttonType -> {
            if (buttonType == ButtonType.OK) {
                try {
                    categorieDao.delete(selected);
                    loadCategories();
                    handleAnnulerCategorie();
                } catch (Exception e) {
                    e.printStackTrace();
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erreur");
                    alert.setHeaderText(null);
                    alert.setContentText("Erreur lors de la suppression de la catégorie: " + e.getMessage());
                    alert.showAndWait();
                }
            }
        });
    }

    @FXML
    private void handleRetourDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(returnDashboardFxml));
            Parent root = loader.load();

            Stage stage = (Stage) btnRetourDashboard.getScene().getWindow();
            Scene scene = new Scene(root, 1150, 750);
            stage.setScene(scene);
            stage.setTitle(returnTitle);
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
            alert.setContentText("Erreur lors du retour au tableau de bord: " + e.getMessage());
            alert.showAndWait();
        }
    }
}