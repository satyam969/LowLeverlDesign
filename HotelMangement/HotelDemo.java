import context.Room;
import entities.Guest;
import entities.Reservation;
import enums.RoomType;
import strategy.OnSeasonStrategy;
import strategy.OffSeasonStrategy;

import java.time.LocalDateTime;
import java.util.List;

public class HotelDemo {
    public static void main(String[] args) {
        HotelSystem hotel = HotelSystem.getInstance();

        // Add rooms with pricing strategy
        Room room101 = new Room(101, RoomType.SINGLE, 100, new OnSeasonStrategy());
        hotel.addRoom(room101);
        hotel.addRoom(new Room(102, RoomType.DOUBLE, 150, new OffSeasonStrategy()));
        hotel.addRoom(new Room(201, RoomType.SUITE,  300, new OnSeasonStrategy()));

        // Add guest
        Guest guest1 = new Guest("G001", "Alice", "alice@example.com", "9999999999");
        hotel.addGuest(guest1);

        // Define booking dates (July 1 to July 5)
        LocalDateTime checkIn1  = LocalDateTime.of(2024, 7, 1, 14, 0);
        LocalDateTime checkOut1 = LocalDateTime.of(2024, 7, 5, 11, 0);

        System.out.println("=== Room 101 Status BEFORE Reservation (on July 2nd) ===");
        System.out.println("Status at 2024-07-02 15:00: " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 2, 15, 0)));

        // Make reservation for Room 101 (July 1 - July 5)
        System.out.println("\n=== Making Reservation (July 1 - July 5) ===");
        hotel.makeReservation(guest1, room101, checkIn1, checkOut1);

        System.out.println("\n=== Room 101 Status AFTER Reservation (Confirmed, but before check-in) ===");
        System.out.println("Status at 2024-07-02 15:00: " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 2, 15, 0)));

        // Check-in (Guest checks in during stay window, e.g. July 2nd)
        System.out.println("\n=== Check-In on July 2nd ===");
        String resId1 = guest1.getReservations().get(0).getReservationId();
        hotel.checkIn(resId1);

        System.out.println("\n=== Room 101 Status AFTER Check-In ===");
        System.out.println("Status at 2024-07-02 15:00 (During Stay): " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 2, 15, 0)));
        System.out.println("Status at 2024-07-08 15:00 (After Checkout window): " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 8, 15, 0)));

        // Check-out
        System.out.println("\n=== Check-Out ===");
        hotel.checkOut(resId1);

        System.out.println("\n=== Room 101 Status AFTER Check-Out (Room marked DIRTY) ===");
        System.out.println("Status at 2024-07-02 15:00 (Dirty): " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 2, 15, 0)));

        // Clean the room
        System.out.println("\n=== Cleaning Room 101 ===");
        room101.clean();
        System.out.println("Status at 2024-07-02 15:00 (After Cleaning): " + room101.getCurrentStatus(LocalDateTime.of(2024, 7, 2, 15, 0)));
    }
}


