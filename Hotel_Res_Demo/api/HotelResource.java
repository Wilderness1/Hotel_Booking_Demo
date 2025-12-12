package api;

import model.customer.Customer;
import model.reservation.Reservation;
import model.room.IRoom;
import model.reservation.Penalty;
import model.reservation.ServiceItem;

import service.customer.CustomerService;
import service.reservation.ReservationService;

import java.util.Collection;
import java.util.Date;

public class HotelResource {

    private static final HotelResource SINGLETON = new HotelResource();

    private final CustomerService customerService = CustomerService.getSingleton();
    private final ReservationService reservationService = ReservationService.getSingleton();

    public static HotelResource getSingleton() {
        return SINGLETON;
    }


    public Customer getCustomer(String email) {
        return customerService.getCustomer(email);
    }

    public void createACustomer(String email, String firstName, String lastName) {
        customerService.addCustomer(email, firstName, lastName);
    }

    public IRoom getRoom(String roomNumber) {
        return reservationService.getARoom(roomNumber);
    }

    public Collection<IRoom> findARoom(Date checkIn, Date checkOut) {
        return reservationService.findRooms(checkIn, checkOut);
    }

    public Collection<IRoom> findAlternativeRooms(Date checkIn, Date checkOut) {
        return reservationService.findAlternativeRooms(checkIn, checkOut);
    }

    public Date addDefaultPlusDays(Date date) {
        return reservationService.addDefaultPlusDays(date);
    }

    public Reservation bookARoom(String customerEmail, IRoom room, Date checkIn, Date checkOut) {
        Customer customer = customerService.getCustomer(customerEmail);

        if (customer == null) {
            throw new IllegalArgumentException("Customer does not exist: " + customerEmail);
        }

        return reservationService.reserveARoom(customer, room, checkIn, checkOut);
    }

    public Collection<Reservation> getCustomersReservations(String customerEmail) {
        Customer customer = customerService.getCustomer(customerEmail);
        if (customer == null) return null;

        return reservationService.getCustomersReservation(customer);
    }

    public Reservation getActiveReservation(String email) {
        return reservationService.getActiveReservation(email);
    }

    public boolean checkIn(String email) {
        return reservationService.checkIn(email);
    }

    public double checkOut(String email, int hoursLate, int hoursEarly, boolean lostKey, int extraGuests) {
        return reservationService.checkOut(email, hoursLate, hoursEarly, lostKey, extraGuests);
    }

    public boolean addExtraService(String email, ServiceItem item) {
        Reservation res = getActiveReservation(email);
        if (res == null) return false;

        res.addService(item);
        return true;
    }

    public boolean addPenalty(String email, Penalty penalty) {
        Reservation res = getActiveReservation(email);
        if (res == null) return false;

        res.addPenalty(penalty);
        return true;
    }


    public void printAllReservations() {
        reservationService.printAllReservation();
    }

}
