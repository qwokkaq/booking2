package util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Абсолютный путь к файлу БД
    private static final String URL =
            "jdbc:sqlite:C:/Users/User/IdeaProjects/booking2/booking.db";

    private static Connection connection;

    private DBConnection() {
        // Запрет на создание объекта
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {

            // Проверка существования файла
            File dbFile = new File("C:/Users/User/IdeaProjects/booking2/booking.db");
            System.out.println("DB exists: " + dbFile.exists());
            System.out.println("DB absolute path: " + dbFile.getAbsolutePath());

            // Создаём соединение
            System.out.println("CONNECTING TO DB: " + URL);
            connection = DriverManager.getConnection(URL);

            // Включаем авто-коммит, чтобы изменения сразу сохранялись
            connection.setAutoCommit(true);

            System.out.println("CONNECTED SUCCESSFULLY");
        }

        return connection;
    }
}
