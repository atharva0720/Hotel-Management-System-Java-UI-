package hotel.service;

import hotel.db.DataStore;
import hotel.exception.HotelException;
import hotel.model.Room;
import java.util.List;
import java.util.stream.Collectors;

public class RoomService implements Manageable<Room> {
    @Override public void add(Room r) throws Exception {
        try { DataStore.getInstance().addRoom(r); }
        catch (Exception e) { throw new HotelException("Failed to add room: " + e.getMessage(), e); }
    }
    @Override public void update(Room r) throws Exception {
        try { DataStore.getInstance().updateRoom(r); }
        catch (Exception e) { throw new HotelException("Failed to update room: " + e.getMessage(), e); }
    }
    @Override public void delete(int roomNumber) throws Exception {
        try { DataStore.getInstance().deleteRoom(roomNumber); }
        catch (Exception e) { throw new HotelException("Failed to delete room: " + e.getMessage(), e); }
    }
    @Override public Room findById(int roomNumber) throws Exception {
        try { return DataStore.getInstance().findRoom(roomNumber); }
        catch (Exception e) { throw new HotelException("Failed to find room: " + e.getMessage(), e); }
    }
    @Override public List<Room> findAll() throws Exception {
        try { return DataStore.getInstance().allRooms(); }
        catch (Exception e) { throw new HotelException("Failed to list rooms: " + e.getMessage(), e); }
    }
    public List<Room> findAvailable() throws Exception {
        return findAll().stream().filter(Room::isAvailable).collect(Collectors.toList());
    }
    public void updateStatus(int roomNumber, Room.Status status) throws Exception {
        Room r = findById(roomNumber);
        if (r != null) { r.setStatus(status); update(r); }
    }
}
