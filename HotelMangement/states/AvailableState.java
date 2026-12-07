package states;

import context.Room;

public class AvailableState implements RoomState {
    @Override
    public void maintenance(Room context) {
        context.setState(new MaintenanceState());
        System.out.println("Room " + context.getNumber() + " is now under MAINTENANCE.");
    }

    @Override
    public void markDirty(Room context) {
        context.setState(new DirtyState());
        System.out.println("Room " + context.getNumber() + " is now marked DIRTY.");
    }

    @Override
    public void clean(Room context) {
        System.out.println("Room " + context.getNumber() + " is already clean and AVAILABLE.");
    }

    @Override
    public boolean isOperational() {
        return true;
    }
}

