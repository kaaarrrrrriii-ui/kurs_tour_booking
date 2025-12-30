package dao;

import db.Db;
import model.BookingView;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchDao {

    public List<BookingView> listAllBookingsWithTourInfo() throws SQLException {
        String sql = """
                SELECT
                  b.id AS booking_id, b.customer_name, b.phone, b.people_count, b.status, b.booked_at,
                  t.id AS tour_id, t.title, t.destination, t.category, t.price, t.start_date
                FROM bookings b
                JOIN tours t ON t.id = b.tour_id
                ORDER BY b.id
                """;

        return execViewQuery(sql, null);
    }

    public List<BookingView> findBookingsByDestination(String part) throws SQLException {
        String sql = """
                SELECT
                  b.id AS booking_id, b.customer_name, b.phone, b.people_count, b.status, b.booked_at,
                  t.id AS tour_id, t.title, t.destination, t.category, t.price, t.start_date
                FROM bookings b
                JOIN tours t ON t.id = b.tour_id
                WHERE t.destination LIKE ?
                ORDER BY b.id
                """;

        return execViewQuery(sql, "%" + part + "%");
    }

    public List<BookingView> findBookingsByCustomerName(String part) throws SQLException {
        String sql = """
                SELECT
                  b.id AS booking_id, b.customer_name, b.phone, b.people_count, b.status, b.booked_at,
                  t.id AS tour_id, t.title, t.destination, t.category, t.price, t.start_date
                FROM bookings b
                JOIN tours t ON t.id = b.tour_id
                WHERE b.customer_name LIKE ?
                ORDER BY b.id
                """;

        return execViewQuery(sql, "%" + part + "%");
    }

    private List<BookingView> execViewQuery(String sql, String likeParam) throws SQLException {
        List<BookingView> res = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (likeParam != null) ps.setString(1, likeParam);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingView v = new BookingView();
                    v.bookingId = rs.getInt("booking_id");
                    v.customerName = rs.getString("customer_name");
                    v.phone = rs.getString("phone");
                    v.peopleCount = rs.getInt("people_count");
                    v.status = rs.getString("status");
                    Timestamp bt = rs.getTimestamp("booked_at");
                    v.bookedAt = bt != null ? bt.toLocalDateTime() : null;

                    v.tourId = rs.getInt("tour_id");
                    v.tourTitle = rs.getString("title");
                    v.destination = rs.getString("destination");
                    v.category = rs.getString("category");
                    v.price = rs.getDouble("price");
                    Date sd = rs.getDate("start_date");
                    v.startDate = sd != null ? sd.toLocalDate() : null;

                    res.add(v);
                }
            }
        }
        return res;
    }
}
