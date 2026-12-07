package entity;
import java.util.Set;
import enums.Amenity;

public class MeetingRoom {
    private String roomId;
    private RoomCalendar calender;
    private Set<Amenity> amenities;
    private int capacity;
    public MeetingRoom(String roomId, RoomCalendar calender, Set<Amenity> amenities, int capacity) {
        this.roomId = roomId;
        this.calender = calender;
        this.amenities = amenities;
        this.capacity = capacity;
    }
    public String getRoomId() {
        return roomId;
    }
    public int getCapacity() {
        return capacity;
    }
    public Set<Amenity> getAmenity(){
        return amenities;
    }
    public RoomCalendar getCalender(){
        return calender;
    }
    public boolean supports(int minCapacity, Set<Amenity> requiredAmenities) {
        return capacity >= minCapacity && amenities.containsAll(requiredAmenities);
    }
}