package ma.examen.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ma.examen.dao.DossierDAO;
import ma.examen.model.DossierAdministratif;
import ma.examen.model.Eleve;

import java.sql.Date;
import java.time.LocalDate;

public class DossierController {

    @FXML private TextField nomEleveField;
    @FXML private TextField numInscriptionField;
    @FXML private DatePicker dateCreationPicker;
    @FXML private Label messageLabel;

    private Eleve currentEleve;
    private DossierDAO dossierDAO = new DossierDAO();
    private DossierAdministratif existingDossier;

    // Méthode appelée par EleveController
    public void setEleve(Eleve eleve) {
        this.currentEleve = eleve;
        nomEleveField.setText(eleve.getNom() + " " + eleve.getPrenom());

        // Vérifier si un dossier existe déjà (Règle 4)
        this.existingDossier = dossierDAO.getByEleveId(eleve.getId());

        if (existingDossier != null) {
            // Mode Édition
            numInscriptionField.setText(existingDossier.getNumeroInscription());
            if (existingDossier.getDateCreation() != null) {
                dateCreationPicker.setValue(existingDossier.getDateCreation().toLocalDate());
            }
            messageLabel.setText("Modification du dossier existant.");
        } else {
            // Mode Création
            dateCreationPicker.setValue(LocalDate.now());
            // Génération auto d'un numéro pour aider l'utilisateur
            numInscriptionField.setText("DOS-" + LocalDate.now().getYear() + "-" + eleve.getMatricule());
            messageLabel.setText("Création d'un nouveau dossier.");
        }
    }

    @FXML
    public void handleSave() {
        if (numInscriptionField.getText().isEmpty() || dateCreationPicker.getValue() == null) {
            showAlert("Erreur", "Champs obligatoires manquants");
            return;
        }

        try {
            Date sqlDate = Date.valueOf(dateCreationPicker.getValue());

            if (existingDossier == null) {
                // INSERT
                DossierAdministratif d = new DossierAdministratif(0, numInscriptionField.getText(), sqlDate, currentEleve.getId());
                dossierDAO.save(d);
            } else {
                // UPDATE
                existingDossier.setNumeroInscription(numInscriptionField.getText());
                existingDossier.setDateCreation(sqlDate);
                dossierDAO.update(existingDossier);
            }

            // Fermer la fenêtre après succès
            ((Stage) nomEleveField.getScene().getWindow()).close();

        } catch (Exception e) {
            showAlert("Erreur SQL", "Ce numéro de dossier existe déjà ? " + e.getMessage());
        }
    }

    @FXML
    public void handleCancel() {
        ((Stage) nomEleveField.getScene().getWindow()).close();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}