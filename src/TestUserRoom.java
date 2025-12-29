import controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TestUserRoom extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("Room Booking System");
        
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setPrimaryStage(stage);
        
        Scene scene = new Scene(root, 1000, 700);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
