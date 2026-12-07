package manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import entity.MeetingRoom;

public class MeetingRoomManager {
    private final Map<String, MeetingRoom> rooms = new ConcurrentHashMap<>();

    public void addMeetingRoom(MeetingRoom room) {
        rooms.put(room.getRoomId(), room);
    }

    public MeetingRoom getMeetingRoom(String roomId) {
        return rooms.get(roomId);
    }

    public List<MeetingRoom> getAllMeetingRooms() {
        return new ArrayList<>(rooms.values());
    }
}
