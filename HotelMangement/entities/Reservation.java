package entities;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import context.Room;
import enums.ReserveStatus;

public class Reservation {
    private String reservationId;
    private Guest guest;
    private Room room;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private ReserveStatus status;
    private double totalPrice;

    public Reservation(String reservationId, Guest guest, Room room, LocalDateTime checkIn, LocalDateTime checkOut) {
        this.reservationId = reservationId;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        long days = ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());
        if (days <= 0) days = 1;
        this.totalPrice = room.finalPrice() * days;
        this.status = ReserveStatus.PENDING;
    }

    public void confirm() {
        if (status == ReserveStatus.PENDING) {
            status = ReserveStatus.CONFIRMED;
            room.addToCalendar(this);
            System.out.println("Reservation " + reservationId + " CONFIRMED for Room " + room.getNumber() + " from " + checkIn + " to " + checkOut);
        }
    }

    public void checkIn() {
        if (status == ReserveStatus.CONFIRMED || status == ReserveStatus.PENDING) {
            status = ReserveStatus.CHECKED_IN;
            System.out.println("Guest " + guest.getName() + " checked into Room " + room.getNumber());
        } else {
            throw new IllegalStateException("Cannot check in reservation with status: " + status);
        }
    }

    public void complete() {
        if (status == ReserveStatus.CHECKED_IN) {
            status = ReserveStatus.COMPLETED;
            room.markDirty();
            System.out.println("Guest " + guest.getName() + " checked out from Room " + room.getNumber() + ". Room marked DIRTY.");
        } else {
            throw new IllegalStateException("Cannot check out reservation that is not checked in.");
        }
    }

    public void cancel() {
        status = ReserveStatus.CANCELLED;
        room.getCalendar().removeReservation(this);
        System.out.println("Reservation " + reservationId + " CANCELLED. Room " + room.getNumber() + " slot freed.");
    }

    public String getReservationId() {
        return reservationId;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDateTime getCheckIn() {
        return checkIn;
    }

    public LocalDateTime getCheckOut() {
        return checkOut;
    }

    public ReserveStatus getStatus() {
        return status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}

