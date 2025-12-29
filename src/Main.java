import controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Главный класс приложения Hotel Booking System
 * 
 * Этот класс запускает полное JavaFX приложение для бронирования отелей.
 * 
 * ПОЛНЫЙ ПОТОК ПРИЛОЖЕНИЯ:
 * 1. Main.java запускает приложение → открывается экран входа (login.fxml)
 * 2. LoginController обрабатывает вход:
 *    - Успешный вход → переход на главный экран (main.fxml)
 *    - Кнопка "Register Now" → переход на экран регистрации (register.fxml)
 * 3. MainController управляет главным экраном:
 *    - Просмотр доступных комнат
 *    - Поиск комнат по датам
 *    - Бронирование комнат
 *    - Просмотр "Мои бронирования"
 *    - Выход из системы
 * 4. RegisterController обрабатывает регистрацию:
 *    - Создание нового пользователя
 *    - Валидация данных
 *    - Возврат на экран входа после успешной регистрации
 * 
 * ВСЕ ФУНКЦИИ ПРИЛОЖЕНИЯ:
 * ✅ Регистрация новых пользователей
 * ✅ Вход в систему
 * ✅ Просмотр доступных комнат
 * ✅ Поиск комнат по датам
 * ✅ Бронирование комнат
 * ✅ Просмотр своих бронирований
 * ✅ Выход из системы
 */
public class Main extends Application {

    /**
     * Метод запуска JavaFX приложения
     * Инициализирует главное окно и загружает экран входа
     * 
     * @param primaryStage Главное окно приложения
     * @throws IOException Если не удается загрузить FXML файл
     */
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Устанавливаем заголовок окна
        primaryStage.setTitle("Hotel Booking System");
        
        // Загружаем экран входа (первый экран приложения)
        // Отсюда пользователь может:
        // - Войти в систему → переход на главный экран с бронированием
        // - Зарегистрироваться → переход на экран регистрации
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setPrimaryStage(primaryStage);
        
        // Настраиваем сцену и показываем окно
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    /**
     * Главный метод для запуска приложения
     * 
     * Запускает полное приложение со всеми функциями:
     * - Регистрация
     * - Вход
     * - Просмотр комнат
     * - Бронирование
     * - Управление бронированиями
     * 
     * @param args Аргументы командной строки
     */
    public static void main(String[] args) {
        // Запускаем JavaFX приложение
        launch(args);
    }
}

