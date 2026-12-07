package states;

import context.Room;

public class DirtyState implements RoomState {
    @Override
    public void maintenance(Room context) {
        context.setState(new MaintenanceState());
        System.out.println("Room " + context.getNumber() + " sent to MAINTENANCE from DIRTY state.");
    }

    @Override
    public void markDirty(Room context) {
        System.out.println("Room " + context.getNumber() + " is already DIRTY.");
    }

    @Override
    public void clean(Room context) {
        context.setState(new AvailableState());
        System.out.println("Room " + context.getNumber() + " cleaned, now AVAILABLE.");
    }

    @Override
    public boolean isOperational() {
        return false;
    }
}
