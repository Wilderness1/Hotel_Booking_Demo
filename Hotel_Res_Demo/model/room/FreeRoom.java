package model.room;

import model.room.enums.RoomType;

public class FreeRoom extends Room {

    public FreeRoom(final String roomNumber, final RoomType enumeration, final int floor) {
        super(roomNumber, 0.0, enumeration, floor);
    }

    @Override
    public String toString() {
        return "FreeRoom => " + super.toString();
    }
}
