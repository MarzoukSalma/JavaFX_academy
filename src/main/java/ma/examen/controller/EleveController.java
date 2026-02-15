package ma.examen.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ma.examen.dao.CoursDAO;
import ma.examen.dao.EleveDAO;
import ma.examen.dao.FiliereDAO;
import ma.examen.model.Cours;
import ma.examen.model.Eleve;
import ma.examen.model.Filiere;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class EleveController implements Initializable {

    // --- TableView ---
    @FXML private TableView<Eleve> eleveTable;
    @FXML private TableColumn<Eleve, String> colNom;
    @FXML private TableColumn<Eleve, String> colPrenom;
    @FXML private TableColumn<Eleve, String> colMatricule;
    @FXML private TableColumn<Eleve, String> colFiliere; // Affiche le nom de la filière

    // --- Formulaire ---
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField matriculeField;
    @FXML private ComboBox<Filiere> filiereComboBox; // Pour choisir la filière

    // --- DAOs et Listes ---
    private EleveDAO eleveDAO = new EleveDAO();
    private FiliereDAO filiereDAO = new FiliereDAO();
    private CoursDAO coursDAO = new CoursDAO(); // Pour l'inscription

    private ObservableList<Eleve> eleveList = FXCollections.observableArrayList();
    private ObservableList<Filiere> filiereList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configureTable();
        loadFilieres(); // Remplir la ComboBox
        loadEleves();   // Remplir le Tableau

        // Listener : Quand on clique sur une ligne, on remplit le formulaire
        eleveTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                nomField.setText(newVal.getNom());
                prenomField.setText(newVal.getPrenom());
                emailField.setText(newVal.getEmail());
                matriculeField.setText(newVal.getMatricule());

                // Sélectionner la bonne filière dans la liste déroulante
                // On cherche la filière qui a le même ID que celle de l'élève
                for (Filiere f : filiereComboBox.getItems()) {
                    if (f.getId() == newVal.getFiliere().getId()) {
                        filiereComboBox.setValue(f);
                        break;
                    }
                }
            }
        });
    }

    private void configureTable() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));

        // Astuce pour afficher le NOM de la filière (objet imbriqué) au lieu de l'adresse mémoire
        colFiliere.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFiliere().getNom()));
    }

    private void loadFilieres() {
        filiereList.clear();
        filiereList.addAll(filiereDAO.findAll());
        filiereComboBox.setItems(filiereList);

        // Permet d'afficher le "nom" de la filière dans la ComboBox au lieu de l'objet
        filiereComboBox.setCellFactory(param -> new ListCell<Filiere>() {
            @Override
            protected void updateItem(Filiere item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNom());
                }
            }
        });
        // Affiche le texte une fois sélectionné
        filiereComboBox.setButtonCell(new ListCell<Filiere>() {
            @Override
            protected void updateItem(Filiere item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNom());
                }
            }
        });
    }

    private void loadEleves() {
        eleveList.clear();
        eleveList.addAll(eleveDAO.findAll());
        eleveTable.setItems(eleveList);
    }

    @FXML
    public void handleNew() {
        nomField.clear();
        prenomField.clear();
        emailField.clear();
        matriculeField.clear();
        filiereComboBox.getSelectionModel().clearSelection();
        eleveTable.getSelectionModel().clearSelection();
    }

    @FXML
    public void handleSave() {
        if (isInputInvalid()) return;

        try {
            Eleve selected = eleveTable.getSelectionModel().getSelectedItem();
            Filiere selectedFiliere = filiereComboBox.getValue();

            if (selected == null) {
                // --- CRÉATION ---
                Eleve newEleve = new Eleve(0, nomField.getText(), prenomField.getText(), emailField.getText(), matriculeField.getText(), selectedFiliere);
                eleveDAO.save(newEleve);
            } else {
                // --- MODIFICATION ---
                selected.setNom(nomField.getText());
                selected.setPrenom(prenomField.getText());
                selected.setEmail(emailField.getText());
                selected.setMatricule(matriculeField.getText());
                selected.setFiliere(selectedFiliere);
                eleveDAO.update(selected);
            }

            loadEleves();
            handleNew();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur SQL", "Impossible d'enregistrer l'élève (Matricule doublon ?) : \n" + e.getMessage());
        }
    }

    @FXML
    public void handleDelete() {
        Eleve selected = eleveTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // C'EST ICI QUE VOTRE ERREUR ETAIT (Manque du try-catch)
            try {
                eleveDAO.delete(selected.getId());
                loadEleves();
                handleNew();
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Erreur Suppression", "Impossible de supprimer cet élève (Dossier existant ?) : \n" + e.getMessage());
            }
        } else {
            showAlert("Attention", "Veuillez sélectionner un élève.");
        }
    }

    // --- BOUTON : INSCRIRE AUX COURS (Règle 6 Transactionnelle) ---
    @FXML
    public void handleInscriptionCours() {
        Eleve selectedEleve = eleveTable.getSelectionModel().getSelectedItem();
        if (selectedEleve == null) {
            showAlert("Attention", "Sélectionnez un élève pour l'inscrire à des cours.");
            return;
        }

        // Boite de dialogue simple pour choisir UN cours (Pour faire simple à l'examen)
        // Idéalement, on utiliserait une ListView avec CheckBox pour plusieurs cours
        List<Cours> allCours = coursDAO.findAll();
        if (allCours.isEmpty()) {
            showAlert("Info", "Aucun cours disponible dans la base.");
            return;
        }

        ChoiceDialog<Cours> dialog = new ChoiceDialog<>(allCours.get(0), allCours);
        dialog.setTitle("Inscription");
        dialog.setHeaderText("Inscrire " + selectedEleve.getNom() + " à un cours");
        dialog.setContentText("Choisir un cours :");

        // Afficage propre du nom du cours dans la liste
        dialog.setContentText("Cours :");

        Optional<Cours> result = dialog.showAndWait();
        result.ifPresent(cours -> {
            try {
                // On utilise une liste car notre DAO prend une liste d'IDs (transaction batch)
                List<Integer> ids = new ArrayList<>();
                ids.add(cours.getId());

                // APPEL DE LA TRANSACTION
                eleveDAO.inscrireCours(selectedEleve.getId(), ids);

                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Inscription réussie (Transaction validée) !");
                info.showAndWait();

            } catch (SQLException e) {
                showAlert("Erreur Inscription", "Echec de la transaction : " + e.getMessage());
            }
        });
    }

    // --- BOUTON : GERER DOSSIER ADMIN (Règle 4) ---
    // Ce bouton doit ouvrir la vue DossierView.fxml filtrée pour cet élève
    @FXML
    public void handleOpenDossier() {
        Eleve selected = eleveTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Attention", "Sélectionnez un élève d'abord.");
            return;
        }

        // Note: Ici, il faudrait idéalement passer l'ID de l'élève au DossierController
        // Pour l'instant, on affiche juste une alerte, ou on ouvre la vue
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ma/examen/view/DossierView.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = new Stage();
            stage.setTitle("Dossier de " + selected.getNom());
            stage.setScene(new Scene(root));
            stage.show();

            // Astuce : On pourrait récupérer le contrôleur ici pour lui passer l'élève
            // DossierController controller = fxmlLoader.getController();
            // controller.setEleve(selected);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isInputInvalid() {
        String errorMessage = "";
        if (nomField.getText() == null || nomField.getText().isEmpty()) errorMessage += "Nom invalide\n";
        if (matriculeField.getText() == null || matriculeField.getText().isEmpty()) errorMessage += "Matricule invalide\n";
        if (filiereComboBox.getValue() == null) errorMessage += "Veuillez choisir une filière\n";

        if (errorMessage.length() == 0) {
            return false;
        } else {
            showAlert("Champs invalides", errorMessage);
            return true;
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}