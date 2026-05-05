package hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Booking entity – links Guest ↔ Room with dates. Serializable for File I/O.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum BookingStatus { CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED }

    private int           bookingId;
    private int           guestId;
    private int           roomNumber;
    private LocalDate     checkIn;
    private LocalDate     checkOut;
    private BookingStatus status;
    private double        totalAmount;
    private String        guestName;   // denormalized for display

    public Booking(int bookingId, int guestId, String guestName,
                   int roomNumber, LocalDate checkIn, LocalDate checkOut,
                   double pricePerNight) {
        this.bookingId  = bookingId;
        this.guestId    = guestId;
        this.guestName  = guestName;
        this.roomNumber = roomNumber;
        this.checkIn    = checkIn;
        this.checkOut   = checkOut;
        this.status     = BookingStatus.CONFIRMED;
        long nights     = ChronoUnit.DAYS.between(checkIn, checkOut);
        this.totalAmount = nights * pricePerNight;
    }

    // Getters
    public int           getBookingId()   { return bookingId; }
    public int           getGuestId()     { return guestId; }
    public String        getGuestName()   { return guestName; }
    public int           getRoomNumber()  { return roomNumber; }
    public LocalDate     getCheckIn()     { return checkIn; }
    public LocalDate     getCheckOut()    { return checkOut; }
    public BookingStatus getStatus()      { return status; }
    public double        getTotalAmount() { return totalAmount; }

    public void setStatus(BookingStatus status) { this.status = status; }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return String.format("Booking#%d | Guest:%s | Room:%d | %s→%s | ₹%.0f | %s",
                bookingId, guestName, roomNumber, checkIn, checkOut, totalAmount, status);
    }
}
