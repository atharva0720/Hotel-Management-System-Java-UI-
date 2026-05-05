package hotel.exception;

public class RoomNotAvailableException extends HotelException {
    public RoomNotAvailableException(int roomNumber) {
        super("Room " + roomNumber + " is not available for booking.");
    }
}
