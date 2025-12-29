import util.DBConnection;


public class TestConnection {
    public static void main(String[] args){
        try{
            DBConnection.getConnection();
            System.out.println("DBConnection works");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
