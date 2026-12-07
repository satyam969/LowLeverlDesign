package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import entity.Booking;
import manager.MeetingRoomManager;
import entity.MeetingRoom;
import entity.RecurrenceRule;
import entity.TimeSlot;
import entity.User;
import entity.WaitlistRequest;
import enums.Amenity;

public class MeetingSchedulerService {
    private final MeetingRoomManager roomManager;
    private final NotificationService notificationService;
    private final Map<String, Booking> bookingIndex = new ConcurrentHashMap<>();
    

    public MeetingSchedulerService(MeetingRoomManager roomManager,
                                   NotificationService notificationService) {
        this.roomManager = roomManager;
        this.notificationService = notificationService;
    }

    public List<MeetingRoom> searchAvailableRooms(LocalDateTime start,
                                                  LocalDateTime end,
                                                  int minCapacity,
                                                  Set<Amenity> requiredAmenities) {
        TimeSlot requestedSlot = new TimeSlot(start, end);
        List<MeetingRoom> result = new ArrayList<>();

        for (MeetingRoom room : roomManager.getAllMeetingRooms()) {
            if (room.supports(minCapacity, requiredAmenities) &&
                    room.getCalender().canSchedule(requestedSlot)) {
                result.add(room);
            }
        }
        return result;
    }

    public Booking createBooking(String roomId, User organizer,
                                 LocalDateTime start, LocalDateTime end) {
        MeetingRoom room = roomManager.getMeetingRoom(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Room not found");
        }

        Booking booking = new Booking("123",organizer, new TimeSlot(start, end), room);

        boolean success = room.getCalender().addBooking(booking);
        if (!success) {
            return null;
        }

        bookingIndex.put(booking.getId(), booking);
        notificationService.notifyConfirmed(booking);
        return booking;
    }

    public List<Booking> createRecurringBooking(String roomId,
                                                User organizer,
                                                LocalDateTime start,
                                                LocalDateTime end,
                                                RecurrenceRule rule) {
        MeetingRoom room = roomManager.getMeetingRoom(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Room not found");
        }

        List<Booking> created = new ArrayList<>();
        TimeSlot baseSlot = new TimeSlot(start, end);
        List<TimeSlot> allSlots = rule.generateTimeSlots(baseSlot);

        for (TimeSlot slot : allSlots) {
            Booking booking = new Booking("123",organizer, slot, room);
            boolean success = room.getCalender().addBooking(booking);
            if (success) {
                bookingIndex.put(booking.getId(), booking);
                notificationService.notifyConfirmed(booking);
                created.add(booking);
            }
        }
        return created;
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = bookingIndex.get(bookingId);
        if (booking == null) return false;

        boolean cancelled = booking.getRoom().getCalender().cancelBooking(booking);
        if (cancelled) {
            notificationService.notifyCancelled(booking);

            WaitlistRequest request = booking.getRoom().getCalender().processWaitlist();
            if (request != null) {
                notificationService.notifyWaitlistAvailable(
                        request.getUser(),
                        booking.getRoom(),
                        request.getSlot()
                );
            }
        }
        return cancelled;
    }

    public boolean modifyBooking(String bookingId,
                                 LocalDateTime newStart,
                                 LocalDateTime newEnd) {
        Booking booking = bookingIndex.get(bookingId);
        if (booking == null) return false;

        boolean modified = booking.getRoom().getCalender()
                .modifyBooking(booking, new TimeSlot(newStart, newEnd));

        if (modified) {
            notificationService.notifyConfirmed(booking);
        }
        return modified;
    }

    public void addToWaitlist(String roomId, User user,
                              LocalDateTime start, LocalDateTime end) {
        MeetingRoom room = roomManager.getMeetingRoom(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Room not found");
        }

        TimeSlot slot = new TimeSlot(start, end);
        room.getCalender().addToWaitlist(new WaitlistRequest(user, slot));
        notificationService.notifyWaitlisted(user, room, slot);
    }

    public void sendReminders(LocalDateTime now) {
        for (Booking booking : bookingIndex.values()) {
            notificationService.sendReminderIfDue(booking, now);
        }
    }
}
