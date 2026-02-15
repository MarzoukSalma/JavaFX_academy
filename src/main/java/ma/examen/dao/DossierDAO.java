package ma.examen.dao;

import ma.examen.model.DossierAdministratif;
import ma.examen.util.DBConnection;

import java.sql.*;

public class DossierDAO {

    // Utilisé pour vérifier si un dossier existe déjà (Règle 4)
    public DossierAdministratif getByEleveId(int eleveId) {
        String sql = "SELECT * FROM DossierAdministratif WHERE eleve_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, eleveId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new DossierAdministratif(
                            rs.getInt("id"),
                            rs.getString("numero_inscription"),
                            rs.getDate("date_creation"),
                            rs.getInt("eleve_id")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Retourne null si aucun dossier n'existe
    }

    public void save(DossierAdministratif dossier) throws SQLException {
        String sql = "INSERT INTO DossierAdministratif (numero_inscription, date_creation, eleve_id) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dossier.getNumeroInscription());
            pstmt.setDate(2, dossier.getDateCreation());
            pstmt.setInt(3, dossier.getEleveId());

            pstmt.executeUpdate();
        }
    }

    public void update(DossierAdministratif dossier) throws SQLException {
        String sql = "UPDATE DossierAdministratif SET numero_inscription=?, date_creation=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dossier.getNumeroInscription());
            pstmt.setDate(2, dossier.getDateCreation());
            pstmt.setInt(3, dossier.getId());

            pstmt.executeUpdate();
        }
    }
}