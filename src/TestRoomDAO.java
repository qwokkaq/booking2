import dao.RoomDAO;
import model.Room;

import java.util.List;

public class TestRoomDAO {
    public static void main(String[] args) {
        RoomDAO dao = new RoomDAO();

        // Список комнат для добавления
        Room[] roomsToAdd = {
                new Room("Single Room", 1, 100),
                new Room("Double Room", 2, 180),
                new Room("Family Room", 4, 300),
                new Room("Luxury Suite", 2, 500)
        };

        // Добавляем комнаты только если их ещё нет в БД
        List<Room> existingRooms = dao.getAllRooms();

        for (Room room : roomsToAdd) {
            boolean exists = existingRooms.stream()
                    .anyMatch(r -> r.getName().equals(room.getName()));
            if (!exists) {
                dao.addRoom(room);
                System.out.println("Added room: " + room.getName());
            } else {
                System.out.println("Room already exists: " + room.getName());
            }
        }

        // Вывод всех комнат в БД
        System.out.println("\nAvailable rooms:");
        dao.getAllRooms().forEach(room ->
                System.out.println(
                        room.getID() + " | " +
                                room.getName() + " | " +
                                room.getCapacity() + " | " +
                                room.getPrice()
                )
        );
    }
}
