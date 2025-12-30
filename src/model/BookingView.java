package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingView {
    public int bookingId;
    public String customerName;
    public String phone;
    public int peopleCount;
    public String status;
    public LocalDateTime bookedAt;

    public int tourId;
    public String tourTitle;
    public String destination;
    public String category;
    public double price;
    public LocalDate startDate;

    @Override
    public String toString() {
        return "BookingView{" +
                "bookingId=" + bookingId +
                ", customerName='" + customerName + '\'' +
                ", peopleCount=" + peopleCount +
                ", status='" + status + '\'' +
                ", bookedAt=" + bookedAt +
                ", tourId=" + tourId +
                ", tourTitle='" + tourTitle + '\'' +
                ", destination='" + destination + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", startDate=" + startDate +
                '}';
    }
}
