package entity;

import enums.BookingStatus;

public class Booking {
    private String Id;
    private User organizer;
    private TimeSlot slot;
    private MeetingRoom room;
    private BookingStatus status;
    public Booking(String Id,User organizer,TimeSlot slot,MeetingRoom room){
        this.organizer=organizer;
        this.slot=slot;
        this.room=room;
        this.Id=Id;
    }
    public User getOrganizer(){
        return organizer;
    }
    public TimeSlot getSlot(){
        return slot;
    }
    public MeetingRoom getRoom(){
        return room;
    }
    public BookingStatus getStatus(){
        return status;
    }
    public String getId(){
        return Id;
    }
    public void setSlot(TimeSlot slot){
        this.slot=slot;
    }
    public void setStatus(BookingStatus status){
        this.status=status;
    }
}
