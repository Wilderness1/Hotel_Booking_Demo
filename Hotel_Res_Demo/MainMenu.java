import api.HotelResource;
import model.reservation.Reservation;
import model.room.IRoom;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {

    private static final String DATE_FORMAT = "mm/dd/yyyy";
    private static final HotelResource hotelResource = HotelResource.getSingleton();
    private static final Scanner scanner = new Scanner(System.in);

    public static void mainMenu() {

        while (true) {
            printMainMenu();
            String input = scanner.nextLine();

            switch (input) {
                case "1": findAndReserveRoom(); break;
                case "2": seeMyReservations(); break;
                case "3": createAccount(); break;
                case "4": checkIn(); break;
                case "5": checkOut(); break;
                case "6": cancelReservation(); break;
                case "7": viewMyBill(); break;
                case "8": AdminMenu.adminMenu(); break;
                case "9": System.out.println("Exiting system..."); return;

                default: System.out.println("Invalid option."); break;
            }
        }
    }

    private static void findAndReserveRoom() {
        System.out.println("Enter Check-In Date (MM/dd/yyyy):");
        Date checkIn = readDate();

        System.out.println("Enter Check-Out Date (MM/dd/yyyy):");
        Date checkOut = readDate();

        if (checkIn == null || checkOut == null) {
            System.out.println("Invalid dates.");
            return;
        }

        Collection<IRoom> rooms = hotelResource.findARoom(checkIn, checkOut);

        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }

        System.out.println("\nAvailable Rooms:");
        rooms.forEach(System.out::println);

        System.out.println("Would you like to book a room? (y/n)");
        if (!scanner.nextLine().equalsIgnoreCase("y")) return;

        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        if (hotelResource.getCustomer(email) == null) {
            System.out.println("Customer not found. Create an account first.");
            return;
        }

        System.out.println("Enter room number to reserve:");
        String roomNum = scanner.nextLine();

        IRoom selectedRoom = hotelResource.getRoom(roomNum);
        if (selectedRoom == null) {
            System.out.println("Room not found.");
            return;
        }

        Reservation res = hotelResource.bookARoom(email, selectedRoom, checkIn, checkOut);
        System.out.println("\nReservation created!");
        System.out.println(res);
    }

    private static void seeMyReservations() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        Collection<Reservation> list = hotelResource.getCustomersReservations(email);

        if (list == null || list.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        list.forEach(r -> System.out.println("\n" + r));
    }

    private static void createAccount() {
        System.out.println("Email:");
        String email = scanner.nextLine();

        System.out.println("First Name:");
        String firstName = scanner.nextLine();

        System.out.println("Last Name:");
        String lastName = scanner.nextLine();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void checkIn() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        if (hotelResource.checkIn(email)) {
            System.out.println("Check-in successful.");
        } else {
            System.out.println("Check-in failed. No active reservation or already checked-in.");
        }
    }

    private static void checkOut() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        System.out.println("Hours late (0 if none):");
        int late = readInt();

        System.out.println("Hours early check-in (0 if none):");
        int early = readInt();

        System.out.println("Lost key? (y/n):");
        boolean lostKey = scanner.nextLine().equalsIgnoreCase("y");

        System.out.println("Extra guests (0 if none):");
        int extraGuests = readInt();

        double bill = hotelResource.checkOut(email, late, early, lostKey, extraGuests);

        if (bill == -1) {
            System.out.println("No active reservation.");
        } else if (bill == -2) {
            System.out.println("You must check in before checkout.");
        } else if (bill == -3) {
            System.out.println("Already checked out.");
        } else {
            System.out.println("\nCheckout complete!");
            System.out.println("Total Amount (with tax): " + bill + " AZN");
        }
    }

    private static void cancelReservation() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        Reservation res = hotelResource.getActiveReservation(email);

        if (res == null) {
            System.out.println("No active reservation.");
            return;
        }

        res.cancel();
        System.out.println("Reservation canceled.");
    }


    private static void viewMyBill() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        Reservation res = hotelResource.getActiveReservation(email);

        if (res == null) {
            System.out.println("No active reservation.");
            return;
        }

        res.calculateTotalBill();
        System.out.println(res.getBill());
    }

    private static Date readDate() {
        try {
            return new SimpleDateFormat(DATE_FORMAT).parse(scanner.nextLine());
        } catch (ParseException e) {
            return null;
        }
    }

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            return 0;
        }
    }

    public static void printMainMenu() {
        System.out.println("\n===== HOTEL SYSTEM =====");
        System.out.println("1. Find & Reserve a Room");
        System.out.println("2. See My Reservations");
        System.out.println("3. Create an Account");
        System.out.println("4. Check-In");
        System.out.println("5. Check-Out");
        System.out.println("6. Cancel Reservation");
        System.out.println("7. View My Bill");
        System.out.println("8. Admin Menu");
        System.out.println("9. Exit");
        System.out.print("Choose option: ");
    }
}
