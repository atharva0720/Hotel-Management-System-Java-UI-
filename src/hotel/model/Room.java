package hotel.model;

import java.io.Serializable;

/**
 * Room entity – core hotel resource. Serializable for File I/O.
 */
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum RoomType { SINGLE, DOUBLE, SUITE, DELUXE }
    public enum Status   { AVAILABLE, OCCUPIED, MAINTENANCE }

    private int      roomNumber;
    private RoomType type;
    private double   pricePerNight;
    private Status   status;
    private String   amenities;

    public Room(int roomNumber, RoomType type, double pricePerNight, String amenities) {
        this.roomNumber    = roomNumber;
        this.type          = type;
        this.pricePerNight = pricePerNight;
        this.status        = Status.AVAILABLE;
        this.amenities     = amenities;
    }

    // Getters
    public int      getRoomNumber()    { return roomNumber; }
    public RoomType getType()          { return type; }
    public double   getPricePerNight() { return pricePerNight; }
    public Status   getStatus()        { return status; }
    public String   getAmenities()     { return amenities; }

    // Setters
    public void setStatus(Status status)             { this.status = status; }
    public void setPricePerNight(double price)        { this.pricePerNight = price; }
    public void setAmenities(String amenities)        { this.amenities = amenities; }

    public boolean isAvailable() { return status == Status.AVAILABLE; }

    @Override
    public String toString() {
        return String.format("Room %d | %s | ₹%.0f/night | %s | %s",
                roomNumber, type, pricePerNight, status, amenities);
    }
}
