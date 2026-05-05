package hotel.service;

import hotel.model.Booking;
import hotel.model.Room;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ReportService – implements Reportable interface.
 * Demonstrates File I/O: writes reports to disk as .txt files.
 */
public class ReportService implements Reportable {

    private final BookingService bookingService = new BookingService();
    private final RoomService    roomService    = new RoomService();

    @Override
    public String generateReport() throws Exception {
        List<Booking> bookings = bookingService.findAll();
        List<Room>    rooms    = roomService.findAll();

        long available  = rooms.stream().filter(Room::isAvailable).count();
        long occupied   = rooms.stream().filter(r -> r.getStatus() == Room.Status.OCCUPIED).count();
        long maintenance= rooms.stream().filter(r -> r.getStatus() == Room.Status.MAINTENANCE).count();
        double revenue  = bookings.stream()
                .filter(b -> b.getStatus() != Booking.BookingStatus.CANCELLED)
                .mapToDouble(Booking::getTotalAmount).sum();

        String sep   = "=".repeat(60);
        String line  = "-".repeat(60);
        String ts    = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        StringBuilder sb = new StringBuilder();
        sb.append(sep).append("\n");
        sb.append("       GRAND HOTEL – MANAGEMENT REPORT\n");
        sb.append("       Generated: ").append(ts).append("\n");
        sb.append(sep).append("\n\n");

        sb.append("ROOM SUMMARY\n").append(line).append("\n");
        sb.append(String.format("  Total Rooms   : %d%n", rooms.size()));
        sb.append(String.format("  Available     : %d%n", available));
        sb.append(String.format("  Occupied      : %d%n", occupied));
        sb.append(String.format("  Maintenance   : %d%n", maintenance));
        sb.append("\n");

        sb.append("BOOKING SUMMARY\n").append(line).append("\n");
        sb.append(String.format("  Total Bookings: %d%n", bookings.size()));
        sb.append(String.format("  Total Revenue : ₹%.2f%n", revenue));
        sb.append("\n");

        sb.append("RECENT BOOKINGS\n").append(line).append("\n");
        bookings.stream().limit(10).forEach(b ->
            sb.append(String.format("  #%-4d %-15s Room:%-4d %s→%s ₹%.0f [%s]%n",
                b.getBookingId(), b.getGuestName(), b.getRoomNumber(),
                b.getCheckIn(), b.getCheckOut(), b.getTotalAmount(), b.getStatus()))
        );
        sb.append("\n").append(sep).append("\n");

        String report = sb.toString();

        // --- File I/O: write report to disk ---
        String filename = "report_" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write(report);
        }

        return report + "\n[Report saved to: " + filename + "]";
    }
}
