package hotel.service;

import hotel.db.DataStore;
import hotel.exception.HotelException;
import hotel.model.Guest;
import java.util.List;

public class GuestService implements Manageable<Guest> {
    @Override public void add(Guest g) throws Exception {
        try { DataStore.getInstance().addGuest(g); }
        catch (Exception e) { throw new HotelException("Failed to add guest: " + e.getMessage(), e); }
    }
    @Override public void update(Guest g) throws Exception {
        try { DataStore.getInstance().updateGuest(g); }
        catch (Exception e) { throw new HotelException("Failed to update guest: " + e.getMessage(), e); }
    }
    @Override public void delete(int id) throws Exception {
        try { DataStore.getInstance().deleteGuest(id); }
        catch (Exception e) { throw new HotelException("Failed to delete guest: " + e.getMessage(), e); }
    }
    @Override public Guest findById(int id) throws Exception {
        try { return DataStore.getInstance().findGuest(id); }
        catch (Exception e) { throw new HotelException("Failed to find guest: " + e.getMessage(), e); }
    }
    @Override public List<Guest> findAll() throws Exception {
        try { return DataStore.getInstance().allGuests(); }
        catch (Exception e) { throw new HotelException("Failed to list guests: " + e.getMessage(), e); }
    }
}
