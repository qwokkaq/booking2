import dao.UserDAO;
import model.User;
import util.DBConnection;

import java.sql.Statement;

public class TestUserDAO {
    public static void main(String[] args) {

        // ← ДОБАВЛЯЕМ ЭТО
        try (Statement st = DBConnection.getConnection().createStatement()) {
            st.execute("DELETE FROM users"); // очищаем таблицу перед тестом
        } catch (Exception e) {
            e.printStackTrace();
        }

        UserDAO dao = new UserDAO();

        // Регистрация
        dao.register(new User("admin", "1234", "ADMIN"));
        dao.register(new User("guest", "5678", "GUEST"));

        // Логин
        User user = dao.login("admin", "1234");
        if (user != null) {
            System.out.println("Hello " + user.getUsername() + " (" + user.getRole() + ")");
        }

        User user2 = dao.login("guest", "5678");
        if (user2 != null) {
            System.out.println("Hello " + user2.getUsername() + " (" + user2.getRole() + ")");
        }
    }
}
