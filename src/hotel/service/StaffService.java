package hotel.service;

import hotel.db.DataStore;
import hotel.exception.HotelException;
import hotel.model.Staff;
import java.util.List;

public class StaffService implements Manageable<Staff> {
    @Override public void add(Staff s) throws Exception {
        try { DataStore.getInstance().addStaff(s); }
        catch (Exception e) { throw new HotelException("Failed to add staff: " + e.getMessage(), e); }
    }
    @Override public void update(Staff s) throws Exception {
        try { DataStore.getInstance().updateStaff(s); }
        catch (Exception e) { throw new HotelException("Failed to update staff: " + e.getMessage(), e); }
    }
    @Override public void delete(int id) throws Exception {
        try { DataStore.getInstance().deleteStaff(id); }
        catch (Exception e) { throw new HotelException("Failed to delete staff: " + e.getMessage(), e); }
    }
    @Override public Staff findById(int id) throws Exception {
        try { return DataStore.getInstance().findStaff(id); }
        catch (Exception e) { throw new HotelException("Failed to find staff: " + e.getMessage(), e); }
    }
    @Override public List<Staff> findAll() throws Exception {
        try { return DataStore.getInstance().allStaff(); }
        catch (Exception e) { throw new HotelException("Failed to list staff: " + e.getMessage(), e); }
    }
}
