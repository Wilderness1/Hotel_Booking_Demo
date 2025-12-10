package service.reservation;

import model.customer.Customer;
import model.reservation.Reservation;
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
    
    private void initializeDefaultRooms() {
        for (int floor = 1; floor <= 3; floor++) {
            for (int roomNum = 1; roomNum <= 5; roomNum++) {
                String roomNumber = floor + "0" + roomNum;

                Double price = 100.0 * floor;
                RoomType type = (roomNum % 2 == 0) ? RoomType.DOUBLE : RoomType.SINGLE;

                Room newRoom = new Room(roomNumber, price, type, floor);
                addRoom(newRoom);
            }
        }
    }

    public static ReservationService getSingleton() {
        return SINGLETON;
    }

    public void addRoom(final IRoom room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public IRoom getARoom(final String roomNumber) {
        return rooms.get(roomNumber);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public Reservation reserveARoom(final Customer customer, final IRoom room,
                                    final Date checkInDate, final Date checkOutDate) {

        final Reservation reservation = new Reservation(customer, room, checkInDate, checkOutDate);

        Collection<Reservation> customerReservations = reservations.get(customer.getEmail());
        if (customerReservations == null) {
            customerReservations = new LinkedList<>();
        }

        customerReservations.add(reservation);
        reservations.put(customer.getEmail(), customerReservations);

        return reservation;
    }

    public Collection<IRoom> findRooms(final Date checkInDate, final Date checkOutDate) {
        return findAvailableRooms(checkInDate, checkOutDate);
    }

    public Collection<IRoom> findAlternativeRooms(final Date checkInDate, final Date checkOutDate) {
        return findAvailableRooms(addDefaultPlusDays(checkInDate), addDefaultPlusDays(checkOutDate));
    }

    private Collection<IRoom> findAvailableRooms(final Date checkInDate, final Date checkOutDate) {
        final Collection<Reservation> allReservations = getAllReservations();
        final Collection<IRoom> notAvailableRooms = new LinkedList<>();

        for (Reservation reservation : allReservations) {
            if (reservationOverlaps(reservation, checkInDate, checkOutDate)) {
                notAvailableRooms.add(reservation.getRoom());
            }
        }

        return rooms.values().stream()
                .filter(room -> notAvailableRooms.stream()
                        .noneMatch(notAvailableRoom -> notAvailableRoom.equals(room)))
                .collect(Collectors.toList());
    }

    public Date addDefaultPlusDays(final Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, RECOMMENDED_ROOMS_DEFAULT_PLUS_DAYS);
        return calendar.getTime();
    }

    private boolean reservationOverlaps(final Reservation reservation,
                                        final Date checkInDate, final Date checkOutDate) {

        return checkInDate.before(reservation.getCheckOutDate())
                && checkOutDate.after(reservation.getCheckInDate());
    }

    public Collection<Reservation> getCustomersReservation(final Customer customer) {
        return reservations.get(customer.getEmail());
    }

    private Collection<Reservation> getAllReservations() {
        final Collection<Reservation> allReservations = new LinkedList<>();

        for (Collection<Reservation> reservations : reservations.values()) {
            allReservations.addAll(reservations);
        }

        return allReservations;
    }

    public double calculateLateCheckout(int hoursLate) {
        return hoursLate * 20.0;
    }

    public double calculateEarlyCheckIn(int hoursEarly) {
        return hoursEarly * 15.0;
    }

    public double calculateCancellationFee(double baseCost) {
        return baseCost * 0.30;
    }

    public double calculateLostKeyFee() {
        return 50.0;
    }

    public double calculateExtraGuestFee(int extraGuests) {
        return extraGuests * 25.0;
    }

    public Reservation getActiveReservation(String email) {
        Collection<Reservation> customerRes = reservations.get(email);
        if (customerRes == null) return null;

        return customerRes.stream()
                .filter(r -> !r.isCheckedOut() && !r.isCanceled())
                .findFirst()
                .orElse(null);
    }

    public boolean checkIn(String email) {
        Reservation res = getActiveReservation(email);
        if (res == null) return false;
        if (res.isCheckedIn()) return false;

        res.setCheckedIn(true);
        return true;
    }

    public double checkOut(String email,
                           int hoursLate,
                           int hoursEarly,
                           boolean lostKey,
                           int extraGuests) {

        Reservation res = getActiveReservation(email);

        if (res == null) return -1;
        if (!res.isCheckedIn()) return -2; 
        if (res.isCheckedOut()) return -3;

        double baseCost = res.calculateRoomCost();

        res.setHoursLate(hoursLate);
        res.setHoursEarly(hoursEarly);
        res.setLostKey(lostKey);
        res.setExtraGuests(extraGuests);

        double lateFee = calculateLateCheckout(hoursLate);
        double earlyFee = calculateEarlyCheckIn(hoursEarly);
        double lostKeyFee = lostKey ? calculateLostKeyFee() : 0.0;
        double extraGuestFee = calculateExtraGuestFee(extraGuests);
        double cancellationFee = res.isCanceled() ? calculateCancellationFee(baseCost) : 0.0;

        double totalBill = baseCost + lateFee + earlyFee + lostKeyFee + extraGuestFee + cancellationFee;

        res.setCheckedOut(true);
        return totalBill;
    }

    public void printAllReservation() {
        Collection<Reservation> all = getAllReservations();

        if (all.isEmpty()) {
            System.out.println("No reservations found.");
        } else {
            for (Reservation r : all) {
                System.out.println(r + "\n");
            }
        }
    }
}
