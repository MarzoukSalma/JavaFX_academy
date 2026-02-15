package ma.examen.dao;

import ma.examen.model.Filiere;
import ma.examen.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FiliereDAO {

    public List<Filiere> findAll() {
        List<Filiere> list = new ArrayList<>();
        String sql = "SELECT * FROM Filiere";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Filiere(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("nom")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void save(Filiere filiere) throws SQLException {
        String sql = "INSERT INTO Filiere (code, nom) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, filiere.getCode());
            pstmt.setString(2, filiere.getNom());
            pstmt.executeUpdate();
        }
    }

    public void update(Filiere filiere) throws SQLException {
        String sql = "UPDATE Filiere SET code = ?, nom = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, filiere.getCode());
            pstmt.setString(2, filiere.getNom());
            pstmt.setInt(3, filiere.getId());
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Filiere WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}