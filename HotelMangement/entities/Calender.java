package entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import enums.ReserveStatus;

public class Calender {
    private List<Reservation> reservations = new ArrayList<>();

    public boolean isAvailable(LocalDateTime checkIn, LocalDateTime checkOut) {
        for (Reservation existing : reservations) {
            // Ignore cancelled or completed reservations when checking availability for new bookings
            if (existing.getStatus() != ReserveStatus.CANCELLED && existing.getStatus() != ReserveStatus.COMPLETED) {
                if (existing.getCheckIn().isBefore(checkOut) && existing.getCheckOut().isAfter(checkIn)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Reservation getActiveReservationAt(LocalDateTime time) {
        for (Reservation existing : reservations) {
            if (existing.getStatus() != ReserveStatus.CANCELLED && existing.getStatus() != ReserveStatus.COMPLETED) {
                // Check if time falls within [checkIn, checkOut]
                if (!existing.getCheckIn().isAfter(time) && !existing.getCheckOut().isBefore(time)) {
                    return existing;
                }
            }
        }
        return null;
    }

    public void addReservation(Reservation r) {
        reservations.add(r);
    }

    public void removeReservation(Reservation r) {
        reservations.removeIf(reserv -> reserv.getReservationId().equals(r.getReservationId()));
    }
}


