import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class MeetingRoomBookingSystemDemo {
    public static void main(String[] args) {
        MeetingRoomManager roomManager = new MeetingRoomManager();
        NotificationService notificationService = new NotificationService();
        MeetingSchedulerService scheduler = new MeetingSchedulerService(roomManager, notificationService);

        MeetingRoom roomA = new MeetingRoom(
                "Room-A",
                8,
                new HashSet<>(Arrays.asList(Amenity.PROJECTOR, Amenity.WHITEBOARD))
        );

        MeetingRoom roomB = new MeetingRoom(
                "Room-B",
                20,
                new HashSet<>(Arrays.asList(
                        Amenity.PROJECTOR,
                        Amenity.WHITEBOARD,
                        Amenity.VIDEO_CONFERENCING))
        );

        roomManager.addMeetingRoom(roomA);
        roomManager.addMeetingRoom(roomB);

        User user1 = new User("U1", "Priya", "priya@test.com");
        User user2 = new User("U2", "Raj", "raj@test.com");

        LocalDateTime start = LocalDateTime.of(2026, 6, 18, 14, 0);
        LocalDateTime end   = LocalDateTime.of(2026, 6, 18, 16, 0);

        System.out.println("=== SEARCH AVAILABLE ROOMS ===");
        List<MeetingRoom> available = scheduler.searchAvailableRooms(
                start,
                end,
                5,
                new HashSet<>(Collections.singletonList(Amenity.PROJECTOR))
        );
        for (MeetingRoom room : available) {
            System.out.println(room);
        }

        System.out.println("\n=== CREATE BOOKING ===");
        Booking booking1 = scheduler.createBooking("Room-A", user1, start, end);
        System.out.println(booking1);

        System.out.println("\n=== TRY OVERLAPPING BOOKING ===");
        Booking booking2 = scheduler.createBooking(
                "Room-A",
                user2,
                LocalDateTime.of(2026, 6, 18, 15, 0),
                LocalDateTime.of(2026, 6, 18, 17, 0)
        );
        System.out.println("Second booking success? " + (booking2 != null));

        System.out.println("\n=== WAITLIST ===");
        scheduler.addToWaitlist(
                "Room-A",
                user2,
                LocalDateTime.of(2026, 6, 18, 15, 0),
                LocalDateTime.of(2026, 6, 18, 17, 0)
        );

        System.out.println("\n=== RECURRING BOOKING ===");
        List<Booking> recurring = scheduler.createRecurringBooking(
                "Room-B",
                user1,
                LocalDateTime.of(2026, 6, 19, 10, 0),
                LocalDateTime.of(2026, 6, 19, 11, 0),
                new RecurrenceRule(RecurrenceType.DAILY, 3)
        );
        for (Booking b : recurring) {
            System.out.println(b);
        }

        System.out.println("\n=== MODIFY BOOKING ===");
        boolean modified = scheduler.modifyBooking(
                booking1.getBookingId(),
                LocalDateTime.of(2026, 6, 18, 12, 0),
                LocalDateTime.of(2026, 6, 18, 13, 0)
        );
        System.out.println("Modified? " + modified);

        System.out.println("\n=== CANCEL BOOKING ===");
        boolean cancelled = scheduler.cancelBooking(booking1.getBookingId());
        System.out.println("Cancelled? " + cancelled);

        System.out.println("\n=== SEND REMINDERS ===");
        scheduler.sendReminders(LocalDateTime.of(2026, 6, 19, 9, 40));
    }
}

enum Amenity {
    PROJECTOR,
    WHITEBOARD,
    VIDEO_CONFERENCING
}

enum BookingStatus {
    CONFIRMED,
    CANCELLED,
    WAITLISTED
}

enum RecurrenceType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY
}

class User {
    private final String userId;
    private final String name;
    private final String email;

    public User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}

class TimeSlot {
    private final LocalDateTime start;
    private final LocalDateTime end;

    public TimeSlot(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Invalid timeslot");
        }
        this.start = start;
        this.end = end;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public boolean overlaps(TimeSlot other) {
        return this.start.isBefore(other.end) && this.end.isAfter(other.start);
    }

    @Override
    public String toString() {
        return "[" + start + " -> " + end + "]";
    }
}

class RecurrenceRule {
    private final RecurrenceType type;
    private final int occurrences;

    public RecurrenceRule(RecurrenceType type, int occurrences) {
        if (occurrences <= 0) {
            throw new IllegalArgumentException("Occurrences must be > 0");
        }
        this.type = type;
        this.occurrences = occurrences;
    }

    public RecurrenceType getType() {
        return type;
    }

    public int getOccurrences() {
        return occurrences;
    }

    public List<TimeSlot> generateSlots(TimeSlot baseSlot) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDateTime start = baseSlot.getStart();
        LocalDateTime end = baseSlot.getEnd();

        for (int i = 0; i < occurrences; i++) {
            slots.add(new TimeSlot(start, end));

            switch (type) {
                case NONE:
                    return slots;
                case DAILY:
                    start = start.plusDays(1);
                    end = end.plusDays(1);
                    break;
                case WEEKLY:
                    start = start.plusWeeks(1);
                    end = end.plusWeeks(1);
                    break;
                case MONTHLY:
                    start = start.plusMonths(1);
                    end = end.plusMonths(1);
                    break;
            }
        }
        return slots;
    }
}

class Booking {
    private final String bookingId;
    private final User organizer;
    private final MeetingRoom room;
    private TimeSlot slot;
    private BookingStatus status;
    private final boolean recurring;

    public Booking(User organizer, MeetingRoom room, TimeSlot slot, boolean recurring) {
        this.bookingId = UUID.randomUUID().toString();
        this.organizer = organizer;
        this.room = room;
        this.slot = slot;
        this.status = BookingStatus.CONFIRMED;
        this.recurring = recurring;
    }

    public String getBookingId() {
        return bookingId;
    }

    public User getOrganizer() {
        return organizer;
    }

    public MeetingRoom getRoom() {
        return room;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public void setSlot(TimeSlot slot) {
        this.slot = slot;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public boolean isRecurring() {
        return recurring;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", organizer=" + organizer.getName() +
                ", room=" + room.getRoomId() +
                ", slot=" + slot +
                ", status=" + status +
                ", recurring=" + recurring +
                '}';
    }
}

class WaitlistRequest {
    private final User user;
    private final TimeSlot slot;

    public WaitlistRequest(User user, TimeSlot slot) {
        this.user = user;
        this.slot = slot;
    }

    public User getUser() {
        return user;
    }

    public TimeSlot getSlot() {
        return slot;
    }
}

class MeetingRoom {
    private final String roomId;
    private final int capacity;
    private final Set<Amenity> amenities;
    private final RoomCalendar calendar;
    // state can also be there 

    public MeetingRoom(String roomId, int capacity, Set<Amenity> amenities) {
        this.roomId = roomId;
        this.capacity = capacity;
        this.amenities = amenities;
        this.calendar = new RoomCalendar();
    }

    public String getRoomId() {
        return roomId;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<Amenity> getAmenities() {
        return amenities;
    }

    public RoomCalendar getCalendar() {
        return calendar;
    }

    public boolean supports(int minCapacity, Set<Amenity> requiredAmenities) {
        return capacity >= minCapacity && amenities.containsAll(requiredAmenities);
    }

    @Override
    public String toString() {
        return "MeetingRoom{" +
                "roomId='" + roomId + '\'' +
                ", capacity=" + capacity +
                ", amenities=" + amenities +
                '}';
    }
}

class RoomCalendar {
    private final List<Booking> scheduledBookings = new ArrayList<>();
    private final Queue<WaitlistRequest> waitlist = new LinkedList<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public boolean canSchedule(TimeSlot slot) {
        lock.readLock().lock();
        try {
            for (Booking booking : scheduledBookings) {
                if (booking.getStatus() == BookingStatus.CONFIRMED &&
                        booking.getSlot().overlaps(slot)) {
                    return false;
                }
            }
            return true;
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean addBooking(Booking booking) {
        lock.writeLock().lock();
        try {
            for (Booking existing : scheduledBookings) {
                if (existing.getStatus() == BookingStatus.CONFIRMED &&
                        existing.getSlot().overlaps(booking.getSlot())) {
                    return false;
                }
            }
            scheduledBookings.add(booking);
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean cancelBooking(Booking booking) {
        lock.writeLock().lock();
        try {
            boolean found = false;
            for (Booking existing : scheduledBookings) {
                if (existing.getBookingId().equals(booking.getBookingId()) &&
                        existing.getStatus() == BookingStatus.CONFIRMED) {
                    existing.setStatus(BookingStatus.CANCELLED);
                    found = true;
                    break;
                }
            }
            return found;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean modifyBooking(Booking booking, TimeSlot newSlot) {
        lock.writeLock().lock();
        try {
            for (Booking existing : scheduledBookings) {
                if (!existing.getBookingId().equals(booking.getBookingId()) &&
                        existing.getStatus() == BookingStatus.CONFIRMED &&
                        existing.getSlot().overlaps(newSlot)) {
                    return false;
                }
            }
            booking.setSlot(newSlot);
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void addToWaitlist(WaitlistRequest request) {
        lock.writeLock().lock();
        try {
            waitlist.offer(request);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public WaitlistRequest processWaitlist() {
        lock.writeLock().lock();
        try {
            Iterator<WaitlistRequest> iterator = waitlist.iterator();
            while (iterator.hasNext()) {
                WaitlistRequest request = iterator.next();
                boolean canFit = true;

                for (Booking booking : scheduledBookings) {
                    if (booking.getStatus() == BookingStatus.CONFIRMED &&
                            booking.getSlot().overlaps(request.getSlot())) {
                        canFit = false;
                        break;
                    }
                }

                if (canFit) {
                    iterator.remove();
                    return request;
                }
            }
            return null;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<Booking> getScheduledBookings() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(scheduledBookings);
        } finally {
            lock.readLock().unlock();
        }
    }
}

class MeetingRoomManager {
    private final Map<String, MeetingRoom> rooms = new ConcurrentHashMap<>();

    public void addMeetingRoom(MeetingRoom room) {
        rooms.put(room.getRoomId(), room);
    }

    public MeetingRoom getMeetingRoom(String roomId) {
        return rooms.get(roomId);
    }

    public List<MeetingRoom> getAllMeetingRooms() {
        return new ArrayList<>(rooms.values());
    }
}

class NotificationService {

    public void notifyConfirmed(Booking booking) {
        System.out.println("[CONFIRMED] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getBookingId()
                + " room=" + booking.getRoom().getRoomId()
                + " slot=" + booking.getSlot());
    }

    public void notifyCancelled(Booking booking) {
        System.out.println("[CANCELLED] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getBookingId());
    }

    public void notifyReminder(Booking booking) {
        System.out.println("[REMINDER] " + booking.getOrganizer().getEmail()
                + " bookingId=" + booking.getBookingId()
                + " startsAt=" + booking.getSlot().getStart());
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
                booking.getSlot().getStart().minusMinutes(30).isBefore(now) &&
                booking.getSlot().getStart().isAfter(now)) {
            notifyReminder(booking);
        }
    }
}

class MeetingSchedulerService {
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
                    room.getCalendar().canSchedule(requestedSlot)) {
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

        Booking booking = new Booking(organizer, room, new TimeSlot(start, end), false);

        boolean success = room.getCalendar().addBooking(booking);
        if (!success) {
            return null;
        }

        bookingIndex.put(booking.getBookingId(), booking);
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
        List<TimeSlot> allSlots = rule.generateSlots(baseSlot);

        for (TimeSlot slot : allSlots) {
            Booking booking = new Booking(organizer, room, slot, true);
            boolean success = room.getCalendar().addBooking(booking);
            if (success) {
                bookingIndex.put(booking.getBookingId(), booking);
                notificationService.notifyConfirmed(booking);
                created.add(booking);
            }
        }
        return created;
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = bookingIndex.get(bookingId);
        if (booking == null) return false;

        boolean cancelled = booking.getRoom().getCalendar().cancelBooking(booking);
        if (cancelled) {
            notificationService.notifyCancelled(booking);

            WaitlistRequest request = booking.getRoom().getCalendar().processWaitlist();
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

        boolean modified = booking.getRoom().getCalendar()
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
        room.getCalendar().addToWaitlist(new WaitlistRequest(user, slot));
        notificationService.notifyWaitlisted(user, room, slot);
    }

    public void sendReminders(LocalDateTime now) {
        for (Booking booking : bookingIndex.values()) {
            notificationService.sendReminderIfDue(booking, now);
        }
    }
}
