
import api.HotelResource;
import model.customer.Customer;
import model.reservation.Reservation;
import model.reservation.Penalty;
import model.reservation.ServiceItem;
import model.room.IRoom;
import model.room.Room;
import model.room.enums.RoomType;

import service.customer.CustomerService;
import service.reservation.ReservationService;

import java.util.Collection;
import java.util.Scanner;

public class AdminMenu {

    private static final Scanner scanner = new Scanner(System.in);

    private static final CustomerService customerService = CustomerService.getSingleton();
    private static final ReservationService reservationService = ReservationService.getSingleton();
    private static final HotelResource hotelResource = HotelResource.getSingleton();

    public static void adminMenu() {

        while (true) {
            printAdminMenu();
            String input = scanner.nextLine();

            switch (input) {
                case "1": showAllCustomers(); break;
                case "2": showAllRooms(); break;
                case "3": showAllReservations(); break;
                case "4": addRoom(); break;
                case "5": addServiceToReservation(); break;
                case "6": addPenaltyToReservation(); break;
                case "7": viewBill(); break;
                case "8": return;

                default:
                    System.out.println("Invalid option.");
                    break;
            }
        }
    }

    private static void printAdminMenu() {
        System.out.println("\n===== ADMIN MENU =====");
        System.out.println("1. See All Customers");
        System.out.println("2. See All Rooms");
        System.out.println("3. See All Reservations");
        System.out.println("4. Add a Room");
        System.out.println("5. Add Extra Service to Reservation");
        System.out.println("6. Add Penalty to Reservation");
        System.out.println("7. View Bill of Active Reservation");
        System.out.println("8. Back to Main Menu");
        System.out.print("Choose option: ");
    }

    private static void showAllCustomers() {
        Collection<Customer> customers = customerService.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        customers.forEach(System.out::println);
    }

    private static void showAllRooms() {
        Collection<IRoom> rooms = reservationService.getAllRooms();

        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }

        rooms.forEach(System.out::println);
    }

    private static void showAllReservations() {
        reservationService.printAllReservation();
    }

    private static void addRoom() {
        System.out.println("Enter Room Number:");
        String roomNum = scanner.nextLine();

        System.out.println("Enter Price:");
        double price = Double.parseDouble(scanner.nextLine());

        System.out.println("Enter Type (1 = Single, 2 = Double):");
        int type = Integer.parseInt(scanner.nextLine());

        RoomType roomType = (type == 1) ? RoomType.SINGLE : RoomType.DOUBLE;

        int floor = Character.getNumericValue(roomNum.charAt(0));

        Room room = new Room(roomNum, price, roomType, floor);

        reservationService.addRoom(room);

        System.out.println("Room added successfully!");
    }

    private static void addServiceToReservation() {
        System.out.println("Enter customer email:");
        String email = scanner.nextLine();

        Reservation r = hotelResource.getActiveReservation(email);
        if (r == null) {
            System.out.println("No active reservation found.");
            return;
        }

        System.out.println("Service name:");
        String name = scanner.nextLine();

        System.out.println("Service price:");
        double price = Double.parseDouble(scanner.nextLine());

        r.addService(new ServiceItem(name, price));

        System.out.println("Service added!");
    }

    private static void addPenaltyToReservation() {
        System.out.println("Enter customer email:");
        String email = scanner.nextLine();

        Reservation r = hotelResource.getActiveReservation(email);
        if (r == null) {
            System.out.println("No active reservation found.");
            return;
        }

        System.out.println("Penalty reason:");
        String reason = scanner.nextLine();

        System.out.println("Penalty amount:");
        double amount = Double.parseDouble(scanner.nextLine());

        r.addPenalty(new Penalty(reason, amount));

        System.out.println("Penalty added!");
    }

    private static void viewBill() {
        System.out.println("Enter customer email:");
        String email = scanner.nextLine();

        Reservation r = hotelResource.getActiveReservation(email);
        if (r == null) {
            System.out.println("No active reservation.");
            return;
        }

        r.calculateTotalBill();
        System.out.println(r.getBill());
    }
}
