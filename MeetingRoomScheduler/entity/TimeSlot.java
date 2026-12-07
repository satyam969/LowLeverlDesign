package entity;


import java.time.LocalDateTime;

public class TimeSlot {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime){
        this.startTime=startTime;
        this.endTime=endTime;
    }
    public LocalDateTime getStartTime(){
        return startTime;
    }
    public LocalDateTime getEndTime(){
        return endTime;
    }
    public boolean overlaps(TimeSlot other){
        return this.startTime.isBefore(other.endTime) && this.endTime.isAfter(other.startTime);
    }
}
