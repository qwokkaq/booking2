import dao.BookingDAO;
import dao.RoomDAO;
import dao.UserDAO;
import model.Booking;
import model.Room;
import model.User;

import java.util.List;

public class TestBookingDAO {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        RoomDAO roomDAO = new RoomDAO();
        BookingDAO bookingDAO = new BookingDAO();

        // Логинимся
        User user = userDAO.login("admin", "1234");
        if (user == null) {
            System.out.println("User not found!");
            return;
        }

        // Берем первую комнату
        List<Room> rooms = roomDAO.getAllRooms();
        Room roomToBook = rooms.get(0);

        // Делаем бронирование
        Booking booking = new Booking(user.getId(), roomToBook.getID(), "2025-12-18", "2025-12-20");
        bookingDAO.addBooking(booking);

        // Проверяем все бронирования
        List<Booking> bookings = bookingDAO.getAllBookings();
        System.out.println("All bookings:");
        for (Booking b : bookings) {
            System.out.println(
                    b.getId() + " | user_id=" + b.getUserId() + " | room_id=" + b.getRoomId() +
                            " | " + b.getStartDate() + " -> " + b.getEndDate()
            );
        }
    }
}
