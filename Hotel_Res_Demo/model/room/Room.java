package model.room;

import model.room.enums.RoomType;
import java.util.Objects;

public class Room implements IRoom {

    private final String roomNumber;
    private final Double price;
    private final RoomType roomType;
    private final int floor;

    public Room(String roomNumber, Double price, RoomType roomType, int floor) {
        this.roomNumber = roomNumber;
        this.price = price;
        this.roomType = roomType;
        this.floor = floor;
    }

    @Override
    public String getRoomNumber() {
        return roomNumber;
    }

    @Override
    public Double getRoomPrice() {
        return price;
    }

    @Override
    public RoomType getRoomType() {
        return roomType;
    }

    public int getFloor() {
        return floor;
    }

    @Override
    public boolean isFree() {
        return false;  
    }

    @Override
    public String toString() {
        return "Room{ number='" + roomNumber + "', floor=" + floor +
                ", price=" + price + " AZN, type=" + roomType + " }";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Room)) return false;
        Room other = (Room) obj;
        return Objects.equals(roomNumber, other.roomNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber);
    }
}
