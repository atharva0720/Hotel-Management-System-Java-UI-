package hotel.exception;

/**
 * Custom exceptions – demonstrates Exception Handling concept.
 */
public class HotelException extends Exception {
    public HotelException(String message)            { super(message); }
    public HotelException(String message, Throwable cause) { super(message, cause); }
}
