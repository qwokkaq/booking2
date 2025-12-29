package model;

public class Booking {
    private int id;
    private int userId;
    private int roomId;
    private String startDate;
    private String endDate;

    public Booking(int id, int userId, int roomId, String startDate, String endDate) {
        this.id = id;
        this.userId = userId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Booking(int userId, int roomId, String startDate, String endDate) {
        this.userId = userId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getRoomId() { return roomId; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
}
