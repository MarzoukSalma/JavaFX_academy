package ma.examen.dao;

import ma.examen.model.Cours;
import ma.examen.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO {

    public List<Cours> findAll() {
        List<Cours> list = new ArrayList<>();
        String sql = "SELECT * FROM Cours";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Cours(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("nom"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void save(Cours cours) throws SQLException {
        String sql = "INSERT INTO Cours (code, nom, description) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cours.getCode());
            pstmt.setString(2, cours.getNom());
            pstmt.setString(3, cours.getDescription());
            pstmt.executeUpdate();
        }
    }

    public void update(Cours cours) throws SQLException {
        String sql = "UPDATE Cours SET code=?, nom=?, description=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cours.getCode());
            pstmt.setString(2, cours.getNom());
            pstmt.setString(3, cours.getDescription());
            pstmt.setInt(4, cours.getId());
            pstmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Cours WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}