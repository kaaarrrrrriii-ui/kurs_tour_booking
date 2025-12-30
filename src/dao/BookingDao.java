package dao;

import db.Db;
import model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {

    public int createBooking(int tourId, String customerName, String phone, int peopleCount, String status)
            throws SQLException {

        String sql = """
                INSERT INTO bookings (tour_id, customer_name, phone, people_count, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, tourId);
            ps.setString(2, customerName);
            ps.setString(3, phone);
            ps.setInt(4, peopleCount);
            ps.setString(5, status);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public List<Booking> getBookingsByTourId(int tourId) throws SQLException {
        String sql = """
                SELECT id, tour_id, customer_name, phone, people_count, status, booked_at
                FROM bookings
                WHERE tour_id = ?
                ORDER BY id
                """;
        List<Booking> res = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) res.add(mapBooking(rs));
            }
        }
        return res;
    }

    public List<Booking> getAllBookings() throws SQLException {
        String sql = """
                SELECT id, tour_id, customer_name, phone, people_count, status, booked_at
                FROM bookings
                ORDER BY id
                """;
        List<Booking> res = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) res.add(mapBooking(rs));
        }
        return res;
    }

    public boolean updateBookingStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePeopleCount(int bookingId, int peopleCount) throws SQLException {
        String sql = "UPDATE bookings SET people_count = ? WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, peopleCount);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteBooking(int bookingId) throws SQLException {
        String sql = "DELETE FROM bookings WHERE id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.id = rs.getInt("id");
        b.tourId = rs.getInt("tour_id");
        b.customerName = rs.getString("customer_name");
        b.phone = rs.getString("phone");
        b.peopleCount = rs.getInt("people_count");
        b.status = rs.getString("status");
        Timestamp ts = rs.getTimestamp("booked_at");
        b.bookedAt = ts != null ? ts.toLocalDateTime() : null;
        return b;
    }
}
