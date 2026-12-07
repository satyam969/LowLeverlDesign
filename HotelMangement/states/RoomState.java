package states;

import context.Room;

public interface RoomState {
    void maintenance(Room context);
    void markDirty(Room context);
    void clean(Room context);
    boolean isOperational();
} 
