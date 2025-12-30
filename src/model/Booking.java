package model;

import java.time.LocalDateTime;

public class Booking {
    public int id;
    public int tourId;
    public String customerName;
    public String phone;
    public int peopleCount;
    public String status;
    public LocalDateTime bookedAt;

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", tourId=" + tourId +
                ", customerName='" + customerName + '\'' +
                ", phone='" + phone + '\'' +
                ", peopleCount=" + peopleCount +
                ", status='" + status + '\'' +
                ", bookedAt=" + bookedAt +
                '}';
    }
}
