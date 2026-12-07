package context;

import java.time.LocalDateTime;

import entities.Calender;
import entities.Reservation;
import enums.RoomStatus;
import enums.RoomType;
import enums.ReserveStatus;
import states.AvailableState;
import states.MaintenanceState;
import states.DirtyState;
import states.RoomState;
import strategy.PricingStrategy;

public class Room {
    private int number;
    private RoomType type;
    private RoomState state; // Operational state (Available, Dirty, Maintenance)
    private double basePrice;
    private Calender calendar;
    private PricingStrategy pricing;

    public Room(int number, RoomType type, double basePrice, PricingStrategy pricing) {
        this.number = number;
        this.type = type;
        this.basePrice = basePrice;
        this.pricing = pricing;
        this.calendar = new Calender();
        this.state = new AvailableState();
    }

    public boolean isAvailable(LocalDateTime checkIn, LocalDateTime checkOut) {
        // Room must be operationally available AND have no calendar conflicts for the given time range
        return state.isOperational() && calendar.isAvailable(checkIn, checkOut);
    }

    public RoomStatus getCurrentStatus(LocalDateTime currentTime) {
        // 1. Physical / Operational state takes precedence (Maintenance or Dirty)
        if (state instanceof MaintenanceState) {
            return RoomStatus.MAINTENANCE;
        }
        if (state instanceof DirtyState) {
            return RoomStatus.DIRTY;
        }

        // 2. Check calendar for any active reservation at currentTime
        Reservation activeRes = calendar.getActiveReservationAt(currentTime);
        if (activeRes != null) {
            if (activeRes.getStatus() == ReserveStatus.CHECKED_IN) {
                return RoomStatus.OCCUPIED;
            } else if (activeRes.getStatus() == ReserveStatus.CONFIRMED || activeRes.getStatus() == ReserveStatus.PENDING) {
                return RoomStatus.RESERVED;
            }
        }

        // 3. Otherwise available
        return RoomStatus.AVAILABLE;
    }

    public void addToCalendar(Reservation r) {
        calendar.addReservation(r);
    }

    public void setState(RoomState nextState) {
        this.state = nextState;
    }

    public void maintenance() {
        state.maintenance(this);
    }

    public void markDirty() {
        state.markDirty(this);
    }

    public void clean() {
        state.clean(this);
    }

    public double finalPrice() {
        return pricing.calculatePrice(basePrice);
    }

    public Calender getCalendar() {
        return calendar;
    }

    public int getNumber() {
        return number;
    }

    public RoomType getType() {
        return type;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public RoomState getState() {
        return state;
    }

    @Override
    public String toString() {
        return "Room{number=" + number + ", type=" + type + ", basePrice=" + basePrice + ", operationalState=" + state.getClass().getSimpleName() + "}";
    }
}

