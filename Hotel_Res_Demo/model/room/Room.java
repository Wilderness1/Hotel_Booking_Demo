package model.room;

import model.room.enums.RoomType;
import java.util.Objects;

public class Room implements IRoom {

    private final String roomNumber;
    private final Double price;
    private final RoomType enumeration;
    private final int floor; 

    public Room(final String roomNumber, final Double price, final RoomType enumeration, final int floor) {
        this.roomNumber = roomNumber;
        this.price = price;
        this.enumeration = enumeration;
        this.floor = floor;
    }

    public String getRoomNumber() {
        return this.roomNumber;
    }

    public Double getRoomPrice() {
        return this.price;
    }

    public RoomType getRoomType() {
        return this.enumeration;
    }

    public boolean isFree() {
        return this.price != null && this.price.equals(0.0);
    }
    
    public int getFloor() {
        return this.floor;
    }

    @Override
    public String toString() {
        return "Room Number: " + this.roomNumber
                + " Floor: " + this.floor 
                + " Price: $" + this.price
                + " Enumeration: " + this.enumeration;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == this) return true;
        if(!(obj instanceof Room)) return false;
        final Room room = (Room) obj;
        return Objects.equals(this.roomNumber, room.roomNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber);
    }
}