package model.reservation;

import model.customer.Customer;
import model.room.IRoom;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Reservation {

    private final Customer customer;
    private final IRoom room;
    private final Date checkInDate;
    private final Date checkOutDate;

    private int hoursLate = 0;
    private int hoursEarly = 0;
    private boolean lostKey = false;
    private int extraGuests = 0;
    private boolean canceled = false;

    private boolean checkedIn = false;
    private boolean checkedOut = false;

    public Reservation(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public int getNights() {
        long ms = checkOutDate.getTime() - checkInDate.getTime();
        return (int) Math.ceil(ms / (1000.0 * 60 * 60 * 24)); 
    }

    public double calculateRoomCost() {
        return getNights() * room.getRoomPrice();
    }

    public int getHoursLate() {
        return hoursLate;
    }

    public void setHoursLate(int hoursLate) {
        this.hoursLate = hoursLate;
    }

    public int getHoursEarly() {
        return hoursEarly;
    }

    public void setHoursEarly(int hoursEarly) {
        this.hoursEarly = hoursEarly;
    }

    public boolean isLostKey() {
        return lostKey;
    }

    public void setLostKey(boolean lostKey) {
        this.lostKey = lostKey;
    }

    public int getExtraGuests() {
        return extraGuests;
    }

    public void setExtraGuests(int extraGuests) {
        this.extraGuests = extraGuests;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public void setCheckedIn(boolean checkedIn) {
        this.checkedIn = checkedIn;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public void setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
    }

    public Customer getCustomer() {
        return customer;
    }

    public IRoom getRoom() {
        return room;
    }

    public Date getCheckInDate() {
        return checkInDate;
    }

    public Date getCheckOutDate() {
        return checkOutDate;
    }

    private String formatDate(Date date) {
        return new SimpleDateFormat("dd-MM-yyyy").format(date);
    }

    @Override
    public String toString() {
        return "Reservation {" +
                "\n  Customer: " + customer +
                "\n  Room: " + room +
                "\n  Check-In: " + formatDate(checkInDate) +
                "\n  Check-Out: " + formatDate(checkOutDate) +
                "\n  Nights: " + getNights() +
                "\n  Checked In: " + checkedIn +
                "\n  Checked Out: " + checkedOut +
                "\n}";
    }
}
