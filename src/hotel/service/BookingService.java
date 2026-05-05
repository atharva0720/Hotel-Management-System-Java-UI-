package hotel.service;

import hotel.db.DataStore;
import hotel.exception.HotelException;
import hotel.exception.RoomNotAvailableException;
import hotel.model.Booking;
import hotel.model.Room;
import java.util.List;

public class BookingService implements Manageable<Booking> {
    private final RoomService roomService = new RoomService();

    @Override public void add(Booking b) throws Exception {
        Room room = roomService.findById(b.getRoomNumber());
        if (room == null) throw new HotelException("Room " + b.getRoomNumber() + " does not exist.");
        if (!room.isAvailable()) throw new RoomNotAvailableException(b.getRoomNumber());
        try {
            DataStore.getInstance().addBooking(b);
            roomService.updateStatus(b.getRoomNumber(), Room.Status.OCCUPIED);
        } catch (HotelException ex) {
            throw ex;
        } catch (Exception e) {
            throw new HotelException("Failed to create booking: " + e.getMessage(), e);
        }
    }

    @Override public void update(Booking b) throws Exception {
        try { DataStore.getInstance().updateBooking(b); }
        catch (Exception e) { throw new HotelException("Failed to update booking: " + e.getMessage(), e); }
    }

    @Override public void delete(int bookingId) throws Exception {
        Booking b = findById(bookingId);
        if (b != null) {
            try {
                DataStore.getInstance().deleteBooking(bookingId);
                if (b.getStatus() != Booking.BookingStatus.CHECKED_OUT)
                    roomService.updateStatus(b.getRoomNumber(), Room.Status.AVAILABLE);
            } catch (Exception e) { throw new HotelException("Failed to cancel booking: " + e.getMessage(), e); }
        }
    }

    @Override public Booking findById(int bookingId) throws Exception {
        try { return DataStore.getInstance().findBooking(bookingId); }
        catch (Exception e) { throw new HotelException("Failed to find booking: " + e.getMessage(), e); }
    }

    @Override public List<Booking> findAll() throws Exception {
        try { return DataStore.getInstance().allBookings(); }
        catch (Exception e) { throw new HotelException("Failed to list bookings: " + e.getMessage(), e); }
    }

    public void checkIn(int bookingId) throws Exception {
        Booking b = findById(bookingId);
        if (b == null) throw new HotelException("Booking #" + bookingId + " not found.");
        b.setStatus(Booking.BookingStatus.CHECKED_IN);
        update(b);
    }

    public void checkOut(int bookingId) throws Exception {
        Booking b = findById(bookingId);
        if (b == null) throw new HotelException("Booking #" + bookingId + " not found.");
        b.setStatus(Booking.BookingStatus.CHECKED_OUT);
        update(b);
        roomService.updateStatus(b.getRoomNumber(), Room.Status.AVAILABLE);
    }
}
