package ma.examen.dao;

import ma.examen.model.Eleve;
import ma.examen.model.Filiere;
import ma.examen.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EleveDAO {

    // RÈGLE TECHNIQUE : Requête JOIN obligatoire pour reconstruire l'objet Filiere dans l'Eleve
    public List<Eleve> findAll() {
        List<Eleve> list = new ArrayList<>();
        // On récupère les infos de l'élève ET de sa filière en une seule requête
        String sql = "SELECT e.*, f.code as f_code, f.nom as f_nom " +
                "FROM Eleve e " +
                "INNER JOIN Filiere f ON e.filiere_id = f.id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // 1. On reconstruit d'abord l'objet Filiere
                Filiere f = new Filiere(
                        rs.getInt("filiere_id"),
                        rs.getString("f_code"),
                        rs.getString("f_nom")
                );

                // 2. On crée l'objet Eleve avec cette Filiere (nécessaire pour le TableView)
                Eleve e = new Eleve(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("matricule"),
                        f
                );
                list.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void save(Eleve eleve) throws SQLException {
        String sql = "INSERT INTO Eleve (nom, prenom, email, matricule, filiere_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, eleve.getNom());
            pstmt.setString(2, eleve.getPrenom());
            pstmt.setString(3, eleve.getEmail());
            pstmt.setString(4, eleve.getMatricule());
            // Important : On prend l'ID depuis l'objet Filiere stocké dans l'élève
            pstmt.setInt(5, eleve.getFiliere().getId());

            pstmt.executeUpdate();
        }
    }

    public void update(Eleve eleve) throws SQLException {
        String sql = "UPDATE Eleve SET nom=?, prenom=?, matricule=?, filiere_id=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, eleve.getNom());
            pstmt.setString(2, eleve.getPrenom());
            pstmt.setString(3, eleve.getMatricule());
            pstmt.setInt(4, eleve.getFiliere().getId());
            pstmt.setInt(5, eleve.getId());

            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Eleve WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    // --- MÉTHODES SPÉCIFIQUES POUR LES RÈGLES MÉTIER ---

    // Utilisé par FiliereController pour la Règle 5 (Interdiction de supprimer filière pleine)
    public int countByFiliere(int filiereId) {
        String sql = "SELECT COUNT(*) FROM Eleve WHERE filiere_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, filiereId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Utilisé par EleveController pour la Règle 6 (Inscription Transactionnelle)
    public void inscrireCours(int eleveId, List<Integer> coursIds) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            // 1. Démarrer la transaction
            conn.setAutoCommit(false);

            String sql = "INSERT INTO eleve_cours (eleve_id, cours_id) VALUES (?, ?)";
            pstmt = conn.prepareStatement(sql);

            for (Integer coursId : coursIds) {
                pstmt.setInt(1, eleveId);
                pstmt.setInt(2, coursId);
                pstmt.executeUpdate();
            }

            // 2. Valider la transaction si tout est OK
            conn.commit();

        } catch (SQLException e) {
            // 3. Annuler tout en cas d'erreur
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e; // Relancer pour afficher l'alerte dans le Contrôleur
        } finally {
            // 4. Remettre le mode par défaut
            if (conn != null) conn.setAutoCommit(true);
        }
    }
}