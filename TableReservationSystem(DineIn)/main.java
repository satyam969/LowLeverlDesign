import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.UUID;

// ==========================================
// 1. Enums & Utility Classes
// ==========================================
enum TableSize { SMALL, MEDIUM, LARGE }

class TimeSlot {
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDateTime getStart() { return startTime; }
    public LocalDateTime getEnd() { return endTime; }

    public boolean overlapsWith(TimeSlot other) {
        return this.startTime.isBefore(other.getEnd()) && this.endTime.isAfter(other.getStart());
    }
    
    @Override
    public String toString() {
        return startTime.toLocalTime() + " to " + endTime.toLocalTime();
    }
}

// ==========================================
// 2. The Calendar & Thread-Safe Table
// ==========================================
class TableCalendar {
    private List<TimeSlot> reservedSlots = new ArrayList<>();

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot reserved : reservedSlots) {
            if (reserved.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public void addSlot(TimeSlot slot) { reservedSlots.add(slot); }
    public void removeSlot(TimeSlot slot) { reservedSlots.remove(slot); }
}

class Table {
    private String id;
    private String restaurantId;
    private TableSize size;
    private double basePrice;
    
    private TableCalendar calendar = new TableCalendar();
    private ReentrantLock lock = new ReentrantLock();

    public Table(String id, String restaurantId, TableSize size, double basePrice) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.size = size;
        this.basePrice = basePrice;
    }

    public String getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public double getBasePrice() { return basePrice; }

    // ATOMIC BOOKING: Eliminates the TOCTOU race condition
    public boolean tryBookSlot(TimeSlot slot) {
        lock.lock();
        try {
            if (calendar.isAvailable(slot)) {
                calendar.addSlot(slot);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }
    
    // Frees the slot if a reservation is cancelled
    public void freeSlot(TimeSlot slot) {
        lock.lock();
        try {
            calendar.removeSlot(slot);
        } finally {
            lock.unlock();
        }
    }
}

// ==========================================
// 3. Pricing Strategy (Strategy Pattern)
// ==========================================
interface PricingStrategy {
    double calculatePrice(double basePrice);
}

class StandardPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) { return basePrice; }
}

class HappyHoursPricingStrategy implements PricingStrategy {
    private static final double DISCOUNT = 0.20;
    @Override
    public double calculatePrice(double basePrice) { 
        return basePrice - (basePrice * DISCOUNT); 
    }
}

// ==========================================
// 4. Reservation Lifecycle (State Pattern)
// ==========================================
interface ReservationState {
    void confirm(Reservation reservation);
    void cancel(Reservation reservation);
    void markCompleted(Reservation reservation);
}

class PendingState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        reservation.setState(new ConfirmedState());
        System.out.println("Reservation [" + reservation.getId() + "] CONFIRMED.");
    }

    @Override
    public void cancel(Reservation reservation) {
        reservation.getTable().freeSlot(reservation.getSlot());
        reservation.setState(new CancelledState());
        System.out.println("Reservation [" + reservation.getId() + "] CANCELLED by user.");
    }

    @Override
    public void markCompleted(Reservation reservation) {
        throw new IllegalStateException("Cannot complete a pending reservation.");
    }
}

class ConfirmedState implements ReservationState {
    @Override
    public void confirm(Reservation reservation) {
        throw new IllegalStateException("Already confirmed.");
    }

    @Override
    public void cancel(Reservation reservation) {
        reservation.getTable().freeSlot(reservation.getSlot());
        reservation.setState(new CancelledState());
        System.out.println("Reservation [" + reservation.getId() + "] CANCELLED. Refund initiated.");
    }

    @Override
    public void markCompleted(Reservation reservation) {
        reservation.setState(new CompletedState());
        System.out.println("Reservation [" + reservation.getId() + "] COMPLETED. Hope you enjoyed your meal!");
    }
}

class CancelledState implements ReservationState {
    @Override
    public void confirm(Reservation r) { throw new IllegalStateException("Cannot confirm cancelled reservation."); }
    @Override
    public void cancel(Reservation r) { throw new IllegalStateException("Already cancelled."); }
    @Override
    public void markCompleted(Reservation r) { throw new IllegalStateException("Cannot complete cancelled reservation."); }
}

class CompletedState implements ReservationState {
    @Override
    public void confirm(Reservation r) { throw new IllegalStateException("Already completed."); }
    @Override
    public void cancel(Reservation r) { throw new IllegalStateException("Cannot cancel a completed past reservation."); }
    @Override
    public void markCompleted(Reservation r) { throw new IllegalStateException("Already completed."); }
}

class Reservation {
    private String id;
    private Table table;
    private TimeSlot slot;
    private double finalPrice;
    private ReservationState state;

    public Reservation(String id, Table table, TimeSlot slot, double finalPrice) {
        this.id = id;
        this.table = table;
        this.slot = slot;
        this.finalPrice = finalPrice;
        this.state = new PendingState(); // Initial State
    }

    public void setState(ReservationState state) { this.state = state; }
    public String getId() { return id; }
    public Table getTable() { return table; }
    public TimeSlot getSlot() { return slot; }
    
    // Delegating actions to the state object
    public void confirm() { state.confirm(this); }
    public void cancel() { state.cancel(this); }
    public void markCompleted() { state.markCompleted(this); }
}

// ==========================================
// 5. The Execution Service
// ==========================================
class ReservationService {
    public Reservation bookTable(Table table, TimeSlot slot, PricingStrategy pricingStrategy) {
        boolean isBooked = table.tryBookSlot(slot);
        
        if (isBooked) {
            double finalPrice = pricingStrategy.calculatePrice(table.getBasePrice());
            return new Reservation(
                UUID.randomUUID().toString().substring(0, 8), 
                table, 
                slot, 
                finalPrice
            );
        }
        
        System.out.println("Booking failed. Table " + table.getId() + " is not available for slot " + slot);
        return null; 
    }
}

// ==========================================
// 6. Main Execution (Dry Run)
// ==========================================
public class Main {
    public static void main(String[] args) {
        // 1. Setup Restaurant Data
        Table table1 = new Table("T-01", "REST-100", TableSize.MEDIUM, 500.0);
        ReservationService service = new ReservationService();
        PricingStrategy happyHours = new HappyHoursPricingStrategy();

        LocalDateTime today7PM = LocalDateTime.of(2026, 10, 15, 19, 0);
        LocalDateTime today8PM = LocalDateTime.of(2026, 10, 15, 20, 0);
        TimeSlot dinnerSlot = new TimeSlot(today7PM, today8PM);

        System.out.println("--- SCENARIO 1: Successful Booking & Completion ---");
        Reservation r1 = service.bookTable(table1, dinnerSlot, happyHours);
        if (r1 != null) {
            r1.confirm();
            r1.markCompleted();
        }

        System.out.println("\n--- SCENARIO 2: Concurrency & Double Booking Prevention ---");
        LocalDateTime today730PM = LocalDateTime.of(2026, 10, 15, 19, 30);
        LocalDateTime today830PM = LocalDateTime.of(2026, 10, 15, 20, 30);
        TimeSlot overlappingSlot = new TimeSlot(today730PM, today830PM);
        
        // Attempting to book an overlapping time on the same table
        Reservation r2 = service.bookTable(table1, overlappingSlot, happyHours); 

        System.out.println("\n--- SCENARIO 3: Cancellation Frees Up The Table ---");
        TimeSlot lateSlot = new TimeSlot(today830PM, today830PM.plusHours(1));
        Reservation r3 = service.bookTable(table1, lateSlot, happyHours);
        if (r3 != null) {
            r3.cancel(); // Frees the table
        }
        
        // Now another user can book that exact slot
        Reservation r4 = service.bookTable(table1, lateSlot, new StandardPricingStrategy());
        if (r4 != null) {
            System.out.println("Successfully booked the previously cancelled slot! Reservation ID: " + r4.getId());
        }
    }
}
