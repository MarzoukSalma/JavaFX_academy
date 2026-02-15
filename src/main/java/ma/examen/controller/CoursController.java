package ma.examen.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ma.examen.dao.CoursDAO;
import ma.examen.model.Cours;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CoursController implements Initializable {

    @FXML private TableView<Cours> coursTable;
    @FXML private TableColumn<Cours, String> colCode;
    @FXML private TableColumn<Cours, String> colNom;
    @FXML private TableColumn<Cours, String> colDescription;

    @FXML private TextField codeField;
    @FXML private TextField nomField;
    @FXML private TextArea descriptionArea; // Souvent une TextArea pour la description

    private CoursDAO coursDAO = new CoursDAO();
    private ObservableList<Cours> coursList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadCours();

        coursTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                codeField.setText(newVal.getCode());
                nomField.setText(newVal.getNom());
                descriptionArea.setText(newVal.getDescription());
            }
        });
    }

    private void loadCours() {
        coursList.clear();
        coursList.addAll(coursDAO.findAll());
        coursTable.setItems(coursList);
    }

    @FXML
    public void handleNew() {
        codeField.clear();
        nomField.clear();
        descriptionArea.clear();
        coursTable.getSelectionModel().clearSelection();
    }

    @FXML
    public void handleSave() {
        if (codeField.getText().isEmpty() || nomField.getText().isEmpty()) {
            showAlert("Erreur", "Le code et le nom sont obligatoires.");
            return;
        }

        try {
            Cours selected = coursTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                // Création
                Cours c = new Cours(0, codeField.getText(), nomField.getText(), descriptionArea.getText());
                coursDAO.save(c);
            } else {
                // Modification
                selected.setCode(codeField.getText());
                selected.setNom(nomField.getText());
                selected.setDescription(descriptionArea.getText());
                coursDAO.update(selected);
            }
            loadCours();
            handleNew();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur SQL", "Impossible d'enregistrer le cours : " + e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        Cours selected = coursTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // C'EST ICI QUE TU AVES L'ERREUR DANS L'IMAGE
            try {
                coursDAO.delete(selected.getId());
                loadCours();
                handleNew();
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Erreur Suppression", "Impossible de supprimer (Cours lié à des élèves ?) : " + e.getMessage());
            }
        } else {
            showAlert("Attention", "Veuillez sélectionner un cours.");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}