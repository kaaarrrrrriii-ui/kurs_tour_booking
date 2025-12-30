package model;

import java.time.LocalDate;

public class Tour {
    public int id;
    public String title;
    public String destination;
    public String category;
    public double price;
    public LocalDate startDate;
    public int days;
    public int availableSeats;
    public boolean active;

    @Override
    public String toString() {
        return "Tour{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", destination='" + destination + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", startDate=" + startDate +
                ", days=" + days +
                ", availableSeats=" + availableSeats +
                ", active=" + active +
                '}';
    }
}
