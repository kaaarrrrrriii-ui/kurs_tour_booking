package app;

import dao.BookingDao;
import dao.SearchDao;
import dao.TourDao;
import model.Booking;
import model.BookingView;
import model.Tour;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final TourDao tourDao = new TourDao();
    private static final BookingDao bookingDao = new BookingDao();
    private static final SearchDao searchDao = new SearchDao();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            printMenu();
            int choice = readInt(sc, "Выбор: ");

            try {
                switch (choice) {
                    // Tours
                    case 1 -> createTour(sc);
                    case 2 -> listTours();
                    case 3 -> updateTourPrice(sc);
                    case 4 -> updateTourSeats(sc);
                    case 5 -> toggleTourActive(sc);
                    case 6 -> deleteTour(sc);
                    case 7 -> findToursByDestination(sc);

                    // Bookings
                    case 8 -> createBooking(sc);
                    case 9 -> listBookingsByTour(sc);
                    case 10 -> updateBookingStatus(sc);
                    case 11 -> updateBookingPeople(sc);
                    case 12 -> deleteBooking(sc);

                    // JOIN
                    case 13 -> listAllBookingsJoin();
                    case 14 -> joinSearchByDestination(sc);
                    case 15 -> joinSearchByCustomer(sc);

                    case 0 -> { System.out.println("Выход."); return; }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (SQLException e) {
                System.out.println("Ошибка SQL: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("=== Tour Booking System (JDBC + MySQL) ===");
        System.out.println("1) Добавить тур");
        System.out.println("2) Показать все туры");
        System.out.println("3) Изменить цену тура");
        System.out.println("4) Изменить места тура");
        System.out.println("5) Вкл/выкл активность тура");
        System.out.println("6) Удалить тур (удалятся и брони)");
        System.out.println("7) Поиск туров по destination");

        System.out.println("8) Создать бронирование");
        System.out.println("9) Показать брони по tourId");
        System.out.println("10) Изменить статус брони");
        System.out.println("11) Изменить кол-во людей в брони");
        System.out.println("12) Удалить бронь");

        System.out.println("13) JOIN: все брони + инфо о турах");
        System.out.println("14) JOIN: поиск броней по destination");
        System.out.println("15) JOIN: поиск броней по customer_name");

        System.out.println("0) Выход");
    }

    // ---- Tours ----
    private static void createTour(Scanner sc) throws SQLException {
        String title = readLine(sc, "Название тура: ");
        String dest = readLine(sc, "Destination: ");
        String category = readLine(sc, "Category: ");
        double price = readDouble(sc, "Цена (за человека): ");
        LocalDate start = readDate(sc, "Дата начала (YYYY-MM-DD): ");
        int days = readInt(sc, "Дней: ");
        int seats = readInt(sc, "Мест: ");
        boolean active = readBoolean(sc, "Активен? (y/n): ");

        int id = tourDao.createTour(title, dest, category, price, start, days, seats, active);
        System.out.println("Создан тур id=" + id);
    }

    private static void listTours() throws SQLException {
        List<Tour> tours = tourDao.getAllTours();
        if (tours.isEmpty()) { System.out.println("Туров нет."); return; }
        tours.forEach(System.out::println);
    }

    private static void updateTourPrice(Scanner sc) throws SQLException {
        int id = readInt(sc, "Tour id: ");
        double price = readDouble(sc, "Новая цена: ");
        System.out.println(tourDao.updatePrice(id, price) ? "Обновлено." : "Тур не найден.");
    }

    private static void updateTourSeats(Scanner sc) throws SQLException {
        int id = readInt(sc, "Tour id: ");
        int seats = readInt(sc, "Новые места: ");
        System.out.println(tourDao.updateSeats(id, seats) ? "Обновлено." : "Тур не найден.");
    }

    private static void toggleTourActive(Scanner sc) throws SQLException {
        int id = readInt(sc, "Tour id: ");
        boolean active = readBoolean(sc, "Активен? (y/n): ");
        System.out.println(tourDao.updateActive(id, active) ? "Обновлено." : "Тур не найден.");
    }

    private static void deleteTour(Scanner sc) throws SQLException {
        int id = readInt(sc, "Tour id: ");
        System.out.println(tourDao.deleteTour(id) ? "Удалено (и брони тоже)." : "Тур не найден.");
    }

    private static void findToursByDestination(Scanner sc) throws SQLException {
        String part = readLine(sc, "Часть destination: ");
        List<Tour> list = tourDao.findByDestination(part);
        if (list.isEmpty()) { System.out.println("Ничего не найдено."); return; }
        list.forEach(System.out::println);
    }

    // ---- Bookings ----
    private static void createBooking(Scanner sc) throws SQLException {
        int tourId = readInt(sc, "Tour id: ");

        // защита от FK-ошибки (как у тебя было с cart_id)
        if (!tourDao.existsTour(tourId)) {
            System.out.println("Тур с таким id не существует. Сначала создай тур (пункт 1 или 2).");
            return;
        }

        String name = readLine(sc, "Имя клиента: ");
        String phone = readLine(sc, "Телефон (можно пусто): ");
        int people = readInt(sc, "Кол-во людей: ");
        String status = readLine(sc, "Статус (NEW/CONFIRMED/CANCELLED): ");

        int id = bookingDao.createBooking(tourId, name, phone.isBlank() ? null : phone, people, status);
        System.out.println("Создана бронь id=" + id);
    }

    private static void listBookingsByTour(Scanner sc) throws SQLException {
        int tourId = readInt(sc, "Tour id: ");
        List<Booking> list = bookingDao.getBookingsByTourId(tourId);
        if (list.isEmpty()) { System.out.println("Броней нет."); return; }
        list.forEach(System.out::println);
    }

    private static void updateBookingStatus(Scanner sc) throws SQLException {
        int id = readInt(sc, "Booking id: ");
        String status = readLine(sc, "Новый статус: ");
        System.out.println(bookingDao.updateBookingStatus(id, status) ? "Обновлено." : "Бронь не найдена.");
    }

    private static void updateBookingPeople(Scanner sc) throws SQLException {
        int id = readInt(sc, "Booking id: ");
        int people = readInt(sc, "Новое кол-во людей: ");
        System.out.println(bookingDao.updatePeopleCount(id, people) ? "Обновлено." : "Бронь не найдена.");
    }

    private static void deleteBooking(Scanner sc) throws SQLException {
        int id = readInt(sc, "Booking id: ");
        System.out.println(bookingDao.deleteBooking(id) ? "Удалено." : "Бронь не найдена.");
    }

    // ---- JOIN ----
    private static void listAllBookingsJoin() throws SQLException {
        List<BookingView> rows = searchDao.listAllBookingsWithTourInfo();
        if (rows.isEmpty()) { System.out.println("Данных нет."); return; }
        rows.forEach(System.out::println);
    }

    private static void joinSearchByDestination(Scanner sc) throws SQLException {
        String part = readLine(sc, "Destination содержит: ");
        List<BookingView> rows = searchDao.findBookingsByDestination(part);
        if (rows.isEmpty()) { System.out.println("Ничего не найдено."); return; }
        rows.forEach(System.out::println);
    }

    private static void joinSearchByCustomer(Scanner sc) throws SQLException {
        String part = readLine(sc, "Имя клиента содержит: ");
        List<BookingView> rows = searchDao.findBookingsByCustomerName(part);
        if (rows.isEmpty()) { System.out.println("Ничего не найдено."); return; }
        rows.forEach(System.out::println);
    }

    // ---- Input helpers ----
    private static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("Введите целое число."); }
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim().replace(',', '.');
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.println("Введите число (например 123.45)."); }
        }
    }

    private static boolean readBoolean(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes") || s.equals("да") || s.equals("д")) return true;
            if (s.equals("n") || s.equals("no") || s.equals("нет") || s.equals("н")) return false;
            System.out.println("Введите y/n.");
        }
    }

    private static LocalDate readDate(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return LocalDate.parse(s); }
            catch (Exception e) { System.out.println("Формат даты: YYYY-MM-DD (например 2026-06-10)."); }
        }
    }
}
