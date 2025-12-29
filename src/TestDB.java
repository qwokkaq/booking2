import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args){
      try{
          Connection conn = DriverManager.getConnection("jdbc:sqlite:booking.db");
          System.out.println("Connected to SQLite successfully!");
      } catch (SQLException e) {
          e.printStackTrace();
      }
    }
}
