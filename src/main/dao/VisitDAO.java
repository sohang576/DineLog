package main.dao;

import main.db.DBConnection;
import main.model.Visit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VisitDAO {

    // GET ALL VISITS FOR A RESTAURANT
    public List<Visit> getByRestaurantId(int restaurantId) throws SQLException {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE restaurant_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Visit v = new Visit();
                v.setId(rs.getInt("id"));
                v.setRestaurantId(rs.getInt("restaurant_id"));
                v.setVisitDate(rs.getString("visit_date"));
                v.setDishOrdered(rs.getString("dish_ordered"));
                v.setRating(rs.getInt("rating"));
                v.setNotes(rs.getString("notes"));
                list.add(v);
            }
        }
        return list;
    }

    // GET ALL VISITS
    public List<Visit> getAll() throws SQLException {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Visit v = new Visit();
                v.setId(rs.getInt("id"));
                v.setRestaurantId(rs.getInt("restaurant_id"));
                v.setVisitDate(rs.getString("visit_date"));
                v.setDishOrdered(rs.getString("dish_ordered"));
                v.setRating(rs.getInt("rating"));
                v.setNotes(rs.getString("notes"));
                list.add(v);
            }
        }
        return list;
    }

    // ADD A VISIT
    public void add(Visit v) throws SQLException {
        String sql = "INSERT INTO visits (restaurant_id, visit_date, dish_ordered, rating, notes) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, v.getRestaurantId());
            stmt.setString(2, v.getVisitDate());
            stmt.setString(3, v.getDishOrdered());
            stmt.setInt(4, v.getRating());
            stmt.setString(5, v.getNotes());
            stmt.executeUpdate();
        }
    }

    // DELETE A VISIT BY ID
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM visits WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // GET ALL VISITS WITH RATING >= given rating
    public List<Visit> getByMinRating(int minRating) throws SQLException {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT * FROM visits WHERE rating >= ? ORDER BY rating DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, minRating);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Visit v = new Visit();
                v.setId(rs.getInt("id"));
                v.setRestaurantId(rs.getInt("restaurant_id"));
                v.setVisitDate(rs.getString("visit_date"));
                v.setDishOrdered(rs.getString("dish_ordered"));
                v.setRating(rs.getInt("rating"));
                v.setNotes(rs.getString("notes"));
                list.add(v);
            }
        }
        return list;
    }
}