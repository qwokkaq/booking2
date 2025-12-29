import dao.RoomDAO;
import dao.UserDAO;
import model.Room;
import model.User;

import java.util.List;

public class TestUserRoomClean {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        RoomDAO roomDAO = new RoomDAO();

        // Логинимся
        User user = userDAO.login("admin", "1234");
        if (user == null) {
            System.out.println("User not found!");
            return;
        }

        System.out.println("Logged in as: " + user.getUsername());

        // Получаем комнаты
        List<Room> rooms = roomDAO.getAllRooms();
        System.out.println("Available rooms:");
        for (Room r : rooms) {
            System.out.println(r.getID() + " | " + r.getName() + " | " + r.getCapacity() + " | " + r.getPrice());
        }

        // Простое "бронирование" в консоли
        if (!rooms.isEmpty()) {
            Room chosenRoom = rooms.get(0); // выбираем первую комнату
            System.out.println(user.getUsername() + " wants to book: " + chosenRoom.getName());
        }
    }
}
