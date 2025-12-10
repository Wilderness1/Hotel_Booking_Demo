import api.HotelResource;
import model.reservation.Reservation;
import model.room.IRoom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Scanner;

public class MainMenu {

    private static final String DEFAULT_DATE_FORMAT = "MM/dd/yyyy";
    private static final HotelResource hotelResource = HotelResource.getSingleton();
    private static final Scanner scanner = new Scanner(System.in);

    public static void mainMenu() {
        String input;

        while (true) {
            printMainMenu();
            input = scanner.nextLine();

            switch (input) {
                case "1":
                    findAndReserveRoom();
                    break;
                case "2":
                    seeMyReservation();
                    break;
                case "3":
                    createAccount();
                    break;
                case "4":
                    checkInMenu();
                    break;
                case "5":
                    checkOutMenu();
                    break;
                case "6":
                    cancelReservationMenu();
                    break;
                case "7":
                    AdminMenu.adminMenu();
                    break;
                case "8":
                    System.out.println("Exiting system...");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void findAndReserveRoom() {
        System.out.println("Enter Check-In Date (MM/dd/yyyy):");
        Date checkIn = getDateInput();

        System.out.println("Enter Check-Out Date (MM/dd/yyyy):");
        Date checkOut = getDateInput();

        if (checkIn == null || checkOut == null) {
            System.out.println("Invalid dates. Returning to main menu.");
            return;
        }

        Collection<IRoom> availableRooms = hotelResource.findARoom(checkIn, checkOut);

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available on these dates.");
            return;
        }

        System.out.println("\nAvailable Rooms:");
        availableRooms.forEach(System.out::println);

        System.out.println("\nWould you like to reserve? (y/n)");
        if (!scanner.nextLine().equalsIgnoreCase("y")) return;

        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        if (hotelResource.getCustomer(email) == null) {
            System.out.println("Customer not found. Please create an account first.");
            return;
        }

        System.out.println("Enter room number to reserve:");
        String roomNum = scanner.nextLine();

        if (hotelResource.getRoom(roomNum) == null) {
            System.out.println("Invalid room number.");
            return;
        }

        Reservation res = hotelResource.bookARoom(email, hotelResource.getRoom(roomNum), checkIn, checkOut);
        System.out.println("Reservation created successfully!");
        System.out.println(res);
    }

    private static void seeMyReservation() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        Collection<Reservation> reservations = hotelResource.getCustomersReservations(email);

        if (reservations == null || reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        reservations.forEach(r -> System.out.println("\n" + r));
    }

    private static void createAccount() {
        System.out.println("Enter Email format: name@domain.com");
        String email = scanner.nextLine();

        System.out.println("Enter First Name:");
        String firstName = scanner.nextLine();

        System.out.println("Enter Last Name:");
        String lastName = scanner.nextLine();

        try {
            hotelResource.createACustomer(email, firstName, lastName);
            System.out.println("Account created successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static void checkInMenu() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        boolean success = hotelResource.checkIn(email);

        if (!success) {
            System.out.println("Check-in failed. No active reservation found OR already checked in.");
        } else {
            System.out.println("Checked in successfully!");
        }
    }


    private static void checkOutMenu() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        System.out.println("Hours early check-in (0 if none):");
        int early = integerInput();

        System.out.println("Hours late check-out (0 if none):");
        int late = integerInput();

        System.out.println("Lost key? (y/n):");
        boolean lostKey = scanner.nextLine().equalsIgnoreCase("y");

        System.out.println("Extra guests (0 if none):");
        int extraGuests = integerInput();

        double bill = hotelResource.checkOut(email, late, early, lostKey, extraGuests);

        if (bill == -1) {
            System.out.println("No active reservation.");
        } else if (bill == -2) {
            System.out.println("You must check-in before checking out.");
        } else if (bill == -3) {
            System.out.println("Already checked-out.");
        } else {
            System.out.println("Checkout successful! Total Bill: $" + bill);
        }
    }



    private static void cancelReservationMenu() {
        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        Reservation res = hotelResource.getActiveReservation(email);

        if (res == null) {
            System.out.println("No active reservation.");
            return;
        }

        res.setCanceled(true);
        System.out.println("Reservation was successfully canceled. 30% cancellation fee will apply at checkout.");
    }


    private static Date getDateInput() {
        try {
            return new SimpleDateFormat(DEFAULT_DATE_FORMAT).parse(scanner.nextLine());
        } catch (ParseException e) {
            System.out.println("Invalid date format.");
            return null;
        }
    }

    private static int integerInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            return 0;
        }
    }

    public static void printMainMenu() {
        System.out.print(
                "\nHOTEL RESERVATION SYSTEM\n" +
                "----------------------------------------\n" +
                "1. Find and Reserve a Room\n" +
                "2. See My Reservations\n" +
                "3. Create an Account\n" +
                "4. Check-In\n" +
                "5. Check-Out / Billing\n" +
                "6. Cancel Reservation\n" +
                "7. Admin Menu\n" +
                "8. Exit\n" +
                "----------------------------------------\n" +
                "Select an option:\n"
        );
    }
}
