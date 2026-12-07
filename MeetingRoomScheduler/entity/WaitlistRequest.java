package entity;

public class WaitlistRequest {
    private final User user;
    private final TimeSlot slot;

    public WaitlistRequest(User user, TimeSlot slot) {
        this.user = user;
        this.slot = slot;
    }

    public User getUser() {
        return user;
    }

    public TimeSlot getSlot(){
        return slot;
    }
}
