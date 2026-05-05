package hotel.db;

import hotel.model.*;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DataStore – File I/O based persistence using Java Object Serialization.
 *
 * Demonstrates:
 *  • File I/O  : reads/writes serialized data to .dat files
 *  • JDBC note : In a production system this layer would use JDBC + SQL;
 *                here we use serialization to avoid external dependencies.
 *
 * All data is stored in the working directory as:
 *   guests.dat, rooms.dat, bookings.dat, staff.dat
 */
public class DataStore {

    private static final String GUESTS_FILE   = "guests.dat";
    private static final String ROOMS_FILE    = "rooms.dat";
    private static final String BOOKINGS_FILE = "bookings.dat";
    private static final String STAFF_FILE    = "staff.dat";

    private static DataStore instance;

    // In-memory maps (loaded from files)
    private Map<Integer, Guest>   guests   = new LinkedHashMap<>();
    private Map<Integer, Room>    rooms    = new LinkedHashMap<>();
    private Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private Map<Integer, Staff>   staffMap = new LinkedHashMap<>();

    // Auto-increment ID counters
    private AtomicInteger guestSeq   = new AtomicInteger(1);
    private AtomicInteger bookingSeq = new AtomicInteger(1);
    private AtomicInteger staffSeq   = new AtomicInteger(1);

    private DataStore() throws Exception {
        loadAll();
        if (rooms.isEmpty()) seedDefaultRooms();
        if (staffMap.isEmpty()) seedDefaultStaff();
    }

    public static synchronized DataStore getInstance() throws Exception {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ──────────────────────────────────────────────────────────────────────
    // Generic File I/O helpers (demonstrates File I/O concept clearly)
    // ──────────────────────────────────────────────────────────────────────

    /** Serialize any map to a binary .dat file. */
    private <K, V extends Serializable> void saveMap(String filename, Map<K, V> map) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filename)))) {
            oos.writeObject(map);
        }
    }

    /** Deserialize a map from a binary .dat file. Returns empty map if file absent. */
    @SuppressWarnings("unchecked")
    private <K, V> Map<K, V> loadMap(String filename) throws Exception {
        File f = new File(filename);
        if (!f.exists()) return new LinkedHashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(f)))) {
            return (Map<K, V>) ois.readObject();
        }
    }

    private void loadAll() throws Exception {
        guests   = loadMap(GUESTS_FILE);
        rooms    = loadMap(ROOMS_FILE);
        bookings = loadMap(BOOKINGS_FILE);
        staffMap = loadMap(STAFF_FILE);

        // Restore counters from loaded data
        guests.keySet().stream()  .mapToInt(Integer::intValue).max().ifPresent(m -> guestSeq.set(m + 1));
        bookings.keySet().stream().mapToInt(Integer::intValue).max().ifPresent(m -> bookingSeq.set(m + 1));
        staffMap.keySet().stream().mapToInt(Integer::intValue).max().ifPresent(m -> staffSeq.set(m + 1));
    }

    public void saveAll() throws Exception {
        saveMap(GUESTS_FILE,   guests);
        saveMap(ROOMS_FILE,    rooms);
        saveMap(BOOKINGS_FILE, bookings);
        saveMap(STAFF_FILE,    staffMap);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Guest CRUD
    // ──────────────────────────────────────────────────────────────────────
    public int addGuest(Guest g) throws Exception {
        int id = guestSeq.getAndIncrement();
        Guest stored = new Guest(id, g.getName(), g.getPhone(), g.getEmail(), g.getIdProof());
        guests.put(id, stored);
        saveMap(GUESTS_FILE, guests);
        return id;
    }

    public void updateGuest(Guest g) throws Exception {
        guests.put(g.getId(), g);
        saveMap(GUESTS_FILE, guests);
    }

    public void deleteGuest(int id) throws Exception {
        guests.remove(id);
        saveMap(GUESTS_FILE, guests);
    }

    public Guest findGuest(int id) { return guests.get(id); }

    public List<Guest> allGuests() { return new ArrayList<>(guests.values()); }

    // ──────────────────────────────────────────────────────────────────────
    // Room CRUD
    // ──────────────────────────────────────────────────────────────────────
    public void addRoom(Room r) throws Exception {
        rooms.put(r.getRoomNumber(), r);
        saveMap(ROOMS_FILE, rooms);
    }

    public void updateRoom(Room r) throws Exception {
        rooms.put(r.getRoomNumber(), r);
        saveMap(ROOMS_FILE, rooms);
    }

    public void deleteRoom(int roomNumber) throws Exception {
        rooms.remove(roomNumber);
        saveMap(ROOMS_FILE, rooms);
    }

    public Room findRoom(int roomNumber) { return rooms.get(roomNumber); }

    public List<Room> allRooms() { return new ArrayList<>(rooms.values()); }

    // ──────────────────────────────────────────────────────────────────────
    // Booking CRUD
    // ──────────────────────────────────────────────────────────────────────
    public int addBooking(Booking b) throws Exception {
        int id = bookingSeq.getAndIncrement();
        // Rebuild with real ID
        Booking stored = new Booking(id, b.getGuestId(), b.getGuestName(),
            b.getRoomNumber(), b.getCheckIn(), b.getCheckOut(),
            b.getTotalAmount() / Math.max(1, b.getNights()));
        stored.setStatus(b.getStatus());
        bookings.put(id, stored);
        saveMap(BOOKINGS_FILE, bookings);
        return id;
    }

    public void updateBooking(Booking b) throws Exception {
        bookings.put(b.getBookingId(), b);
        saveMap(BOOKINGS_FILE, bookings);
    }

    public void deleteBooking(int id) throws Exception {
        bookings.remove(id);
        saveMap(BOOKINGS_FILE, bookings);
    }

    public Booking findBooking(int id) { return bookings.get(id); }

    public List<Booking> allBookings() {
        List<Booking> list = new ArrayList<>(bookings.values());
        list.sort((a, b) -> Integer.compare(b.getBookingId(), a.getBookingId()));
        return list;
    }

    // ──────────────────────────────────────────────────────────────────────
    // Staff CRUD
    // ──────────────────────────────────────────────────────────────────────
    public int addStaff(Staff s) throws Exception {
        int id = staffSeq.getAndIncrement();
        Staff stored = new Staff(id, s.getName(), s.getPhone(), s.getEmail(),
            s.getDesignation(), s.getSalary());
        staffMap.put(id, stored);
        saveMap(STAFF_FILE, staffMap);
        return id;
    }

    public void updateStaff(Staff s) throws Exception {
        staffMap.put(s.getId(), s);
        saveMap(STAFF_FILE, staffMap);
    }

    public void deleteStaff(int id) throws Exception {
        staffMap.remove(id);
        saveMap(STAFF_FILE, staffMap);
    }

    public Staff findStaff(int id) { return staffMap.get(id); }

    public List<Staff> allStaff() { return new ArrayList<>(staffMap.values()); }

    // ──────────────────────────────────────────────────────────────────────
    // Seed data
    // ──────────────────────────────────────────────────────────────────────
    private void seedDefaultRooms() throws Exception {
        Object[][] data = {
            {101, Room.RoomType.SINGLE,  1500.0, "AC, Wi-Fi, TV"},
            {102, Room.RoomType.SINGLE,  1500.0, "AC, Wi-Fi, TV"},
            {201, Room.RoomType.DOUBLE,  2500.0, "AC, Wi-Fi, TV, Mini-bar"},
            {202, Room.RoomType.DOUBLE,  2500.0, "AC, Wi-Fi, TV, Mini-bar"},
            {301, Room.RoomType.SUITE,   5000.0, "AC, Wi-Fi, TV, Jacuzzi, Sea View"},
            {302, Room.RoomType.DELUXE,  3500.0, "AC, Wi-Fi, TV, Balcony, City View"},
            {401, Room.RoomType.SUITE,   6000.0, "AC, Wi-Fi, TV, Private Pool"},
            {103, Room.RoomType.SINGLE,  1500.0, "AC, Wi-Fi"},
            {203, Room.RoomType.DOUBLE,  2800.0, "AC, Wi-Fi, TV, Work Desk"},
            {303, Room.RoomType.DELUXE,  4000.0, "AC, Wi-Fi, TV, Lounge Area"},
        };
        for (Object[] row : data) {
            Room r = new Room((int)row[0], (Room.RoomType)row[1], (double)row[2], (String)row[3]);
            rooms.put(r.getRoomNumber(), r);
        }
        saveMap(ROOMS_FILE, rooms);
    }

    private void seedDefaultStaff() throws Exception {
        Staff admin = new Staff(staffSeq.getAndIncrement(),
            "Admin User", "9999999999", "admin@grandhotel.com", "Manager", 75000);
        staffMap.put(admin.getId(), admin);
        saveMap(STAFF_FILE, staffMap);
    }
}
