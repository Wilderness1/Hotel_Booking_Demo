package service.reservation;

import model.customer.Customer;
import model.reservation.Reservation;
import model.reservation.Penalty;
import model.room.IRoom;
import model.room.Room;
import model.room.enums.RoomType;

import java.util.*;
import java.util.stream.Collectors;

public class ReservationService {

    private static final ReservationService SINGLETON = new ReservationService();
    private static final int RECOMMENDED_ROOMS_DEFAULT_PLUS_DAYS = 7;

    private final Map<String, IRoom> rooms = new HashMap<>();
    private final Map<String, Collection<Reservation>> reservations = new HashMap<>();

    private ReservationService() {
        initializeDefaultRooms();
    }

    public static ReservationService getSingleton() {
        return SINGLETON;
    }

    private void initializeDefaultRooms() {
        for (int floor = 1; floor <= 3; floor++) {
            for (int roomNum = 1; roomNum <= 5; roomNum++) {

                String roomNumber = floor + "0" + roomNum;
                double price = 100.0 * floor;
                RoomType type = (roomNum % 2 == 0) ? RoomType.DOUBLE : RoomType.SINGLE;

                addRoom(new Room(roomNumber, price, type, floor));
            }
        }
    }

    public void addRoom(IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public IRoom getARoom(String roomNumber) {
        return rooms.get(roomNumber);
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkInDate, Date checkOutDate) {

        Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);

        reservations.computeIfAbsent(customer.getEmail(), k -> new LinkedList<>());
        reservations.get(customer.getEmail()).add(reservation);

        return reservation;
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {
        return reservations.get(customer.getEmail());
    }

    public Collection<Reservation> getAllReservations() {
        List<Reservation> all = new LinkedList<>();
        for (Collection<Reservation> list : reservations.values()) {
            all.addAll(list);
        }
        return all;
    }

    public Reservation getActiveReservation(String email) {

        Collection<Reservation> resList = reservations.get(email);
        if (resList == null) return null;

        return resList.stream()
                .filter(r -> !r.isCanceled() && !r.isCheckedOut())
                .findFirst()
                .orElse(null);
    }

    public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        return findAvailableRooms(checkInDate, checkOutDate);
    }

    public Collection<IRoom> findAlternativeRooms(Date checkInDate, Date checkOutDate) {
        return findAvailableRooms(
                addDefaultPlusDays(checkInDate),
                addDefaultPlusDays(checkOutDate)
        );
    }

    private Collection<IRoom> findAvailableRooms(Date in, Date out) {

        List<IRoom> notAvailable = new LinkedList<>();

        for (Reservation r : getAllReservations()) {
            if (reservationOverlaps(r, in, out)) {
                notAvailable.add(r.getRoom());
            }
        }

        return rooms.values().stream()
                .filter(room -> !notAvailable.contains(room))
                .collect(Collectors.toList());
    }

    private boolean reservationOverlaps(Reservation r, Date in, Date out) {
        return in.before(r.getCheckOutDate()) &&
                out.after(r.getCheckInDate());
    }


    public boolean checkIn(String email) {
        Reservation res = getActiveReservation(email);

        if (res == null) return false;
        if (res.isCheckedIn()) return false;

        res.checkIn();
        return true;
    }

    public double checkOut(String email, int hoursLate, int hoursEarly, boolean lostKey, int extraGuests) {

        Reservation res = getActiveReservation(email);

        if (res == null) return -1;     
        if (!res.isCheckedIn()) return -2; 
        if (res.isCheckedOut()) return -3; 

        if (hoursLate > 0)
            res.addPenalty(new Penalty("Late Checkout (" + hoursLate + " hours)", calculateLateCheckout(hoursLate)));

        if (hoursEarly > 0)
            res.addPenalty(new Penalty("Early Check-In (" + hoursEarly + " hours)", calculateEarlyCheckIn(hoursEarly)));

        if (lostKey)
            res.addPenalty(new Penalty("Lost Key", calculateLostKeyFee()));

        if (extraGuests > 0)
            res.addPenalty(new Penalty("Extra Guests x" + extraGuests, calculateExtraGuestFee(extraGuests)));

        res.calculateTotalBill();
        res.checkOut();

        return res.getBill().getTotal();
    }

    public double calculateLateCheckout(int hoursLate) {
        return hoursLate * 20.0;
    }

    public double calculateEarlyCheckIn(int hoursEarly) {
        return hoursEarly * 15.0;
    }

    public double calculateLostKeyFee() {
        return 50.0;
    }

    public double calculateExtraGuestFee(int extraGuests) {
        return extraGuests * 25.0;
    }

    public Date addDefaultPlusDays(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, RECOMMENDED_ROOMS_DEFAULT_PLUS_DAYS);
        return cal.getTime();
    }

    public void printAllReservation() {
        for (Reservation r : getAllReservations()) {
            System.out.println(r + "\n");
        }
    }
}
