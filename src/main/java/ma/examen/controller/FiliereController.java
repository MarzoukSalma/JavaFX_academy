package ma.examen.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ma.examen.dao.EleveDAO;
import ma.examen.dao.FiliereDAO;
import ma.examen.model.Filiere;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class FiliereController implements Initializable {

    // --- TableView ---
    @FXML private TableView<Filiere> filiereTable;
    @FXML private TableColumn<Filiere, String> colCode;
    @FXML private TableColumn<Filiere, String> colNom;

    // --- Formulaire ---
    @FXML private TextField codeField;
    @FXML private TextField nomField;

    // --- DAOs ---
    private FiliereDAO filiereDAO = new FiliereDAO();
    private EleveDAO eleveDAO = new EleveDAO(); // Nécessaire pour vérifier s'il y a des élèves (Règle 5)

    private ObservableList<Filiere> filiereList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configuration des colonnes
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        loadFilieres();

        // Remplir le formulaire au clic
        filiereTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                codeField.setText(newVal.getCode());
                nomField.setText(newVal.getNom());
            }
        });
    }

    private void loadFilieres() {
        filiereList.clear();
        filiereList.addAll(filiereDAO.findAll());
        filiereTable.setItems(filiereList);
    }

    @FXML
    public void handleNew() {
        codeField.clear();
        nomField.clear();
        filiereTable.getSelectionModel().clearSelection();
    }

    @FXML
    public void handleSave() {
        if (codeField.getText().isEmpty() || nomField.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez remplir tous les champs.");
            return;
        }

        try {
            Filiere selected = filiereTable.getSelectionModel().getSelectedItem();

            if (selected == null) {
                // Création
                Filiere f = new Filiere(0, codeField.getText(), nomField.getText());
                filiereDAO.save(f);
            } else {
                // Modification
                selected.setCode(codeField.getText());
                selected.setNom(nomField.getText());
                filiereDAO.update(selected);
            }

            loadFilieres();
            handleNew();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur SQL", "Impossible de sauvegarder : " + e.getMessage());
        }
    }

    // --- C'EST ICI QUE VOUS AVIEZ L'ERREUR (handleDelete) ---
    @FXML
    public void handleDelete() {
        Filiere selected = filiereTable.getSelectionModel().getSelectedItem();

        if (selected != null) {
            // RÈGLE 5 : Vérifier si la filière contient des élèves avant de supprimer
            int nbEleves = eleveDAO.countByFiliere(selected.getId());

            if (nbEleves > 0) {
                showAlert(Alert.AlertType.WARNING, "Suppression Interdite",
                        "Impossible de supprimer cette filière car elle contient " + nbEleves + " élève(s).");
                return; // On arrête tout, on ne supprime pas !
            }

            // Si pas d'élèves, on essaie de supprimer
            try {
                filiereDAO.delete(selected.getId());
                loadFilieres();
                handleNew();
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur SQL", "Erreur lors de la suppression : " + e.getMessage());
            }

        } else {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une filière.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}