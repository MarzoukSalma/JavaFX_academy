module com.example.miniprojet {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql; // INDISPENSABLE pour JDBC

    // 1. Autorise JavaFX à lancer l'application principale
    exports ma.examen;

    // 2. CRUCIAL : Autorise le chargeur FXML à voir tes Contrôleurs
    opens ma.examen.controller to javafx.fxml;

    // 3. CRUCIAL : Autorise les TableView à lire tes Modèles (Getters/Setters)
    opens ma.examen.model to javafx.base;

    // Au cas où, on ouvre aussi la racine
    opens ma.examen to javafx.fxml;
}