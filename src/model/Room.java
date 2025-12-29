package model;

public class Room {
    private int id;
    private String name;
    private int capacity;
    private double price;

    public Room(int id, String name, int capacity, double price){
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.price = price;
    }
    public Room(String name, int capacity, double price){
        this.name = name;
        this.capacity = capacity;
        this.price = price;
    }

    public int getID(){
        return id;
    }

    public String getName(){
        return name;
    }

    public int getCapacity(){
        return capacity;
    }

    public double getPrice(){
        return price;
    }
}
