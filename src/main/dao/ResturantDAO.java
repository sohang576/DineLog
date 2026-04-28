package main.dao;

import main.db.DBConnection;
import main.model.Resturant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResturantDAO {

    // GET ALL RESTAURANTS
    public List<Resturant> getAll() throws SQLException {
        List<Resturant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Resturant r = new Resturant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setCuisine(rs.getString("cuisine"));
                r.setLocation(rs.getString("location"));
                r.setPriceRange(rs.getString("price_range"));
                r.setAddedOn(rs.getString("added_on"));
                list.add(r);
            }
        }
        return list;
    }

    // ADD A RESTAURANT
    public void add(Resturant r) throws SQLException {
        String sql = "INSERT INTO restaurants (name, cuisine, location, price_range) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, r.getName());
            stmt.setString(2, r.getCuisine());
            stmt.setString(3, r.getLocation());
            stmt.setString(4, r.getPriceRange());
            stmt.executeUpdate();
        }
    }

    // DELETE BY ID
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM restaurants WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // FILTER BY CUISINE
    public List<Resturant> getByCuisine(String cuisine) throws SQLException {
        List<Resturant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants WHERE LOWER(cuisine) = LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cuisine);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Resturant r = new Resturant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setCuisine(rs.getString("cuisine"));
                r.setLocation(rs.getString("location"));
                r.setPriceRange(rs.getString("price_range"));
                r.setAddedOn(rs.getString("added_on"));
                list.add(r);
            }
        }
        return list;
    }

    // TOP RATED — JOIN with visits, order by average rating
    public List<Resturant> getTopRated() throws SQLException {
        List<Resturant> list = new ArrayList<>();
        String sql = """
                SELECT r.id, r.name, r.cuisine, r.location, r.price_range, r.added_on,
                       AVG(v.rating) as avg_rating
                FROM restaurants r
                JOIN visits v ON r.id = v.restaurant_id
                GROUP BY r.id, r.name, r.cuisine, r.location, r.price_range, r.added_on
                ORDER BY avg_rating DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Resturant r = new Resturant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setCuisine(rs.getString("cuisine"));
                r.setLocation(rs.getString("location"));
                r.setPriceRange(rs.getString("price_range"));
                r.setAddedOn(rs.getString("added_on"));
                list.add(r);
            }
        }
        return list;
    }
}