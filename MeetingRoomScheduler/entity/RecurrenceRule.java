package entity;

import java.util.ArrayList;
import java.util.List;

import enums.RecurrenceType;

public class RecurrenceRule {
    int occurences;
    RecurrenceType type;
    public RecurrenceRule(int occurences,RecurrenceType type){
        this.occurences=occurences;
        this.type=type;
    }
    public List<TimeSlot> generateTimeSlots(TimeSlot initialSlot) {
        List<TimeSlot> timeSlots = new ArrayList<>();
        timeSlots.add(initialSlot);
        for (int i = 0; i < occurences; i++) {
            switch(type) {
                case DAILY:
                    timeSlots.add(new TimeSlot(initialSlot.getStartTime().plusDays(i + 1),
                            initialSlot.getEndTime().plusDays(i + 1)));
                    break;
                case WEEKLY:
                    timeSlots.add(new TimeSlot(initialSlot.getStartTime().plusWeeks(i + 1),
                            initialSlot.getEndTime().plusWeeks(i + 1)));
                    break;
                case MONTHLY:
                    timeSlots.add(new TimeSlot(initialSlot.getStartTime().plusMonths(i + 1),
                            initialSlot.getEndTime().plusMonths(i + 1)));
                    break;
                default:
                    break;
            }
        }
        return timeSlots;
    }
}
