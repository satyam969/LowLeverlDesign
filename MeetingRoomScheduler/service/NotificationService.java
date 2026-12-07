package service;

import java.time.LocalDateTime;

import entity.Booking;
import entity.MeetingRoom;
import entity.TimeSlot;
import entity.User;
import enums.BookingStatus;

class NotificationService {

    public void notifyConfirmed(Booking booking) {
        System.out.println("[CONFIRMED] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getId()
                + " room=" + booking.getRoom().getRoomId()
                + " slot=" + booking.getSlot());
    }

    public void notifyCancelled(Booking booking) {
        System.out.println("[CANCELLED] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getId());
    }

    public void notifyReminder(Booking booking) {
        System.out.println("[REMINDER] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getId()
                + " startsAt=" + booking.getSlot().getStartTime());
    }

    public void notifyWaitlisted(User user, MeetingRoom room, TimeSlot slot) {
        System.out.println("[WAITLISTED] " + user.getEmail()
                + " room=" + room.getRoomId()
                + " slot=" + slot);
    }

    public void notifyWaitlistAvailable(User user, MeetingRoom room, TimeSlot slot) {
        System.out.println("[WAITLIST AVAILABLE] " + user.getEmail()
                + " room=" + room.getRoomId()
                + " slot=" + slot);
    }

    public void sendReminderIfDue(Booking booking, LocalDateTime now) {
        if (booking.getStatus() == BookingStatus.CONFIRMED &&
                booking.getSlot().getStartTime().minusMinutes(30).isBefore(now) &&
                booking.getSlot().getStartTime().isAfter(now)) {
            notifyReminder(booking);
        }
    }
}