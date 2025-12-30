package dao;

import db.Db;
import model.Tour;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TourDao {

    public int createTour(String title, String destination, String category,
                          double price, LocalDate startDate, int days, int availableSeats, boolean active)
            throws SQLException {

        String sql = """
                INSERT INTO tours (title, destination, category, price, start_date, days, available_seats, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, title);
            ps.setString(2, destination);
            ps.setString(3, category);
            ps.setDouble(4, price);
            ps.setDate(5, Date.valueOf(startDate));
            ps.setInt(6, days);
            ps.setInt(7, availableSeats);
            ps.setBoolean(8, active);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public List<Tour> getAllTours() throws SQLException {
        String sql = """
                SELECT id, title, destination, category, price, start_date, days, available_seats, active
                FROM tours
                ORDER BY id
                """;
        List<Tour> res = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) res.add(mapTour(rs));
        }
        return res;
    }

    public Tour getTourById(int id) throws SQLException {
        String sql = """
                SELECT id, title, destination, category, price, start_date, days, available_seats, active
                FROM tours WHERE id = ?
                """;
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapTour(rs);
            }
        }
        return null;
    }

    public boolean updatePrice(int id, double price) throws SQLException {
        String sql = "UPDATE tours SET price = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, price);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSeats(int id, int seats) throws SQLException {
        String sql = "UPDATE tours SET available_seats = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, seats);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateActive(int id, boolean active) throws SQLException {
        String sql = "UPDATE tours SET active = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTour(int id) throws SQLException {
        // ON DELETE CASCADE удалит и брони
        String sql = "DELETE FROM tours WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Tour> findByDestination(String part) throws SQLException {
        String sql = """
                SELECT id, title, destination, category, price, start_date, days, available_seats, active
                FROM tours
                WHERE destination LIKE ?
                ORDER BY id
                """;
        List<Tour> res = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + part + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(mapTour(rs));
            }
        }
        return res;
    }

    public boolean existsTour(int id) throws SQLException {
        String sql = "SELECT 1 FROM tours WHERE id = ? LIMIT 1";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Tour mapTour(ResultSet rs) throws SQLException {
        Tour t = new Tour();
        t.id = rs.getInt("id");
        t.title = rs.getString("title");
        t.destination = rs.getString("destination");
        t.category = rs.getString("category");
        t.price = rs.getDouble("price");
        Date d = rs.getDate("start_date");
        t.startDate = d != null ? d.toLocalDate() : null;
        t.days = rs.getInt("days");
        t.availableSeats = rs.getInt("available_seats");
        t.active = rs.getBoolean("active");
        return t;
    }
}
