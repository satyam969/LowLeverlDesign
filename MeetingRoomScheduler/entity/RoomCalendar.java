package entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import enums.BookingStatus;

public class RoomCalendar {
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
                if (existing.getId().equals(booking.getId()) &&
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
                if (!existing.getId().equals(booking.getId()) &&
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