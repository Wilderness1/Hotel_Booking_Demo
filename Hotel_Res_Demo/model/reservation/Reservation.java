package model.reservation;

import model.customer.Customer;
import model.room.IRoom;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Reservation {

    private final String reservationId;
    private final Customer customer;
    private final IRoom room;
    private final Date checkInDate;
    private final Date checkOutDate;

    private ReservationStatus status;

    private Date actualCheckIn;
    private Date actualCheckOut;

    private Bill bill;

    private final List<ServiceItem> extraServices = new ArrayList<>();
    private final List<Penalty> penalties = new ArrayList<>();

    public Reservation(Customer customer, IRoom room,
                       Date checkInDate, Date checkOutDate) {

        this.reservationId = UUID.randomUUID().toString();
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;

        this.status = ReservationStatus.NEW;
        this.bill = new Bill();
    }

    public String getReservationId() {
        return reservationId;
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

    public ReservationStatus getStatus() {
        return status;
    }

    public Bill getBill() {
        return bill;
    }

    public void checkIn() {
        this.status = ReservationStatus.CHECKED_IN;
        this.actualCheckIn = new Date();
    }

    public void checkOut() {
        this.status = ReservationStatus.CHECKED_OUT;
        this.actualCheckOut = new Date();
    }

    public boolean isCheckedIn() {
        return status == ReservationStatus.CHECKED_IN;
    }

    public boolean isCheckedOut() {
        return status == ReservationStatus.CHECKED_OUT;
    }

    public boolean isCanceled() {
        return status == ReservationStatus.CANCELED;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELED;
    }

    public int getNights() {
        long ms = checkOutDate.getTime() - checkInDate.getTime();
        return (int) Math.ceil(ms / (1000.0 * 60 * 60 * 24));
    }

    public double getBaseRoomCost() {
        return room.getRoomPrice() * getNights();
    }

    public void addService(ServiceItem service) {
        extraServices.add(service);
        bill.addCharge(service.getName(), service.getPrice());
    }

    public void addPenalty(Penalty penalty) {
        penalties.add(penalty);
        bill.addCharge(penalty.getReason(), penalty.getAmount());
    }

    public List<ServiceItem> getExtraServices() {
        return extraServices;
    }

    public List<Penalty> getPenalties() {
        return penalties;
    }

    public void calculateTotalBill() {
        bill.clear();

        bill.addCharge("Room Cost (" + getNights() + " nights)", getBaseRoomCost());

        for (ServiceItem s : extraServices) {
            bill.addCharge(s.getName(), s.getPrice());
        }

        for (Penalty p : penalties) {
            bill.addCharge("Penalty: " + p.getReason(), p.getAmount());
        }

        double tax = bill.getSubtotal() * 0.10;
        bill.addCharge("City Tax (10%)", tax);
    }

    private String formatDate(Date date) {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm").format(date);
    }

    @Override
    public String toString() {
        return "\nReservation {" +
                "\n  ID: " + reservationId +
                "\n  Customer: " + customer.getEmail() +
                "\n  Room: " + room.getRoomNumber() +
                "\n  Check-In: " + formatDate(checkInDate) +
                "\n  Check-Out: " + formatDate(checkOutDate) +
                "\n  Status: " + status +
                "\n}";
    }
}
