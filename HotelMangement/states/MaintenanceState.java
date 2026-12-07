package states;

import context.Room;

public class MaintenanceState implements RoomState {
    @Override
    public void maintenance(Room context) {
        System.out.println("Room " + context.getNumber() + " is already under MAINTENANCE.");
    }

    @Override
    public void markDirty(Room context) {
        throw new IllegalStateException("Room " + context.getNumber() + " is under MAINTENANCE.");
    }

    @Override
    public void clean(Room context) {
        context.setState(new AvailableState());
        System.out.println("Room " + context.getNumber() + " maintenance complete, now AVAILABLE.");
    }

    @Override
    public boolean isOperational() {
        return false;
    }
}

