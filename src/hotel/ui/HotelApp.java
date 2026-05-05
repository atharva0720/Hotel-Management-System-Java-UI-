package hotel.ui;

import hotel.model.*;
import hotel.service.*;
import hotel.util.BackupThread;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

/**
 * HotelApp – Main GUI using Java Swing (AWT/Swing).
 * Tabbed interface covering all hotel operations.
 */
public class HotelApp extends JFrame {

    // ── Services ────────────────────────────────────────────────────────────
    private final GuestService   guestService   = new GuestService();
    private final RoomService    roomService    = new RoomService();
    private final BookingService bookingService = new BookingService();
    private final StaffService   staffService   = new StaffService();
    private final ReportService  reportService  = new ReportService();

    // ── Colors & Fonts ──────────────────────────────────────────────────────
    private static final Color BG_DARK    = new Color(18, 24, 38);
    private static final Color BG_CARD    = new Color(28, 36, 54);
    private static final Color BG_SIDEBAR = new Color(22, 30, 46);
    private static final Color ACCENT     = new Color(212, 175, 55);   // Gold
    private static final Color ACCENT2    = new Color(100, 160, 255);  // Blue
    private static final Color SUCCESS    = new Color(72, 199, 142);
    private static final Color DANGER     = new Color(255, 99, 99);
    private static final Color TEXT_MAIN  = new Color(230, 230, 240);
    private static final Color TEXT_DIM   = new Color(130, 140, 160);

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_HEAD   = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);

    // ── Status bar & backup ─────────────────────────────────────────────────
    private JLabel statusLabel;
    private BackupThread backupThread;

    // ── Table models ────────────────────────────────────────────────────────
    private DefaultTableModel guestModel, roomModel, bookingModel, staffModel;

    // ── Constructor ─────────────────────────────────────────────────────────
    public HotelApp() {
        setTitle("🏨 Grand Hotel Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildTabbedPane(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        startBackupThread();
        refreshAll();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Header
    // ═══════════════════════════════════════════════════════════════════════
 private JPanel buildHeader() {
    JPanel p = new JPanel(new BorderLayout());
    p.setBackground(BG_SIDEBAR);
    p.setBorder(new MatteBorder(0, 0, 2, 0, ACCENT));
    p.setPreferredSize(new Dimension(0, 75)); // increased height

    JLabel title = new JLabel("🏨 Grand Hotel Management System");
    title.setFont(FONT_TITLE);
    title.setForeground(ACCENT);
    title.setBorder(new EmptyBorder(10, 20, 10, 10)); // proper padding
    title.setVerticalAlignment(SwingConstants.CENTER);

    p.add(title, BorderLayout.WEST);

    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
    right.setOpaque(false);

    JButton btnReport = styledButton("📊 Generate Report", new Color(0, 150, 136));
    btnReport.addActionListener(e -> generateReport());
    right.add(btnReport);

    JButton btnRefresh = styledButton("🔄 Refresh", new Color(80, 80, 100));
    btnRefresh.addActionListener(e -> refreshAll());
    right.add(btnRefresh);

    p.add(right, BorderLayout.EAST);
    return p;
}

    // ═══════════════════════════════════════════════════════════════════════
    // Tabbed pane
    // ═══════════════════════════════════════════════════════════════════════
    private JTabbedPane buildTabbedPane() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_MAIN);
        tabs.setFont(FONT_HEAD);
        tabs.setOpaque(false);

        tabs.addTab("🏠  Dashboard",  buildDashboard());
        tabs.addTab("👥  Guests",     buildGuestPanel());
        tabs.addTab("🛏  Rooms",      buildRoomPanel());
        tabs.addTab("📋  Bookings",   buildBookingPanel());
        tabs.addTab("👔  Staff",      buildStaffPanel());

        return tabs;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Dashboard
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildDashboard() {
        JPanel p = darkPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lbl = new JLabel("Hotel Overview");
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(ACCENT);
        p.add(lbl, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 15, 15));
        cards.setOpaque(false);

        // We'll store references to update them on refresh
        cards.setName("dashCards");
        p.add(cards, BorderLayout.CENTER);

        JPanel info = darkPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel hint = new JLabel("  ℹ  Use the tabs above to manage Guests, Rooms, Bookings, and Staff.");
        hint.setFont(FONT_SMALL);
        hint.setForeground(TEXT_DIM);
        info.add(hint);
        p.add(info, BorderLayout.SOUTH);

        // Tag it so we can locate it for refresh
        p.putClientProperty("dashboard", cards);
        return p;
    }

    private void refreshDashboard(JPanel root) {
        try {
            long guests   = guestService.findAll().size();
            long staff    = staffService.findAll().size();
            List<Room> rooms = roomService.findAll();
            long total    = rooms.size();
            long avail    = rooms.stream().filter(Room::isAvailable).count();
            long occupied = rooms.stream().filter(r -> r.getStatus()==Room.Status.OCCUPIED).count();
            List<Booking> bookings = bookingService.findAll();
            long bTotal   = bookings.size();
            double rev    = bookings.stream()
                .filter(b -> b.getStatus()!=Booking.BookingStatus.CANCELLED)
                .mapToDouble(Booking::getTotalAmount).sum();

            JPanel cards = (JPanel) root.getClientProperty("dashboard");
            if (cards == null) return;
            cards.removeAll();
            cards.add(dashCard("👥 Total Guests",   String.valueOf(guests),  ACCENT2));
            cards.add(dashCard("🛏 Total Rooms",    String.valueOf(total),   ACCENT));
            cards.add(dashCard("✅ Available Rooms", String.valueOf(avail),  SUCCESS));
            cards.add(dashCard("🔴 Occupied Rooms",  String.valueOf(occupied),DANGER));
            cards.add(dashCard("📋 Total Bookings",  String.valueOf(bTotal), new Color(170,100,255)));
            cards.add(dashCard("💰 Total Revenue",   "₹"+String.format("%.0f",rev), SUCCESS));
            cards.revalidate();
            cards.repaint();
        } catch (Exception ex) { showError(ex); }
    }

    private JPanel dashCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(accent, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_DIM);

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 28));
        val.setForeground(accent);

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Guest Panel
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildGuestPanel() {
        JPanel p = darkPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form
        JPanel form = darkCard();
        form.setLayout(new GridLayout(0, 4, 10, 8));
        form.setBorder(titledBorder("Add / Edit Guest"));

        JTextField tfName    = styledField(); JTextField tfPhone = styledField();
        JTextField tfEmail   = styledField(); JTextField tfProof  = styledField();
        JTextField tfId      = styledField(); tfId.setEditable(false);
        tfId.setToolTipText("Auto-generated ID");

        form.add(label("Name *")); form.add(tfName);
        form.add(label("Phone *")); form.add(tfPhone);
        form.add(label("Email")); form.add(tfEmail);
        form.add(label("ID Proof")); form.add(tfProof);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd  = styledButton("➕ Add Guest",    SUCCESS);
        JButton btnUpd  = styledButton("✏ Update",       ACCENT2);
        JButton btnDel  = styledButton("🗑 Delete",       DANGER);
        JButton btnClr  = styledButton("✖ Clear",        TEXT_DIM);
        btnRow.add(btnAdd); btnRow.add(btnUpd); btnRow.add(btnDel); btnRow.add(btnClr);

        JPanel top = darkPanel(new BorderLayout());
        top.add(form,   BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID","Name","Phone","Email","ID Proof"};
        guestModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(guestModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // Button actions
        btnAdd.addActionListener(e -> {
            try {
                validateNotEmpty(tfName, "Name"); validateNotEmpty(tfPhone, "Phone");
                Guest g = new Guest(0, tfName.getText().trim(), tfPhone.getText().trim(),
                                    tfEmail.getText().trim(), tfProof.getText().trim());
                guestService.add(g);
                setStatus("Guest added: " + g.getName());
                clearFields(tfName, tfPhone, tfEmail, tfProof, tfId);
                refreshGuests();
            } catch (Exception ex) { showError(ex); }
        });

        btnUpd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a guest to update."); return; }
            try {
                int id = (int) guestModel.getValueAt(row, 0);
                Guest g = new Guest(id, tfName.getText().trim(), tfPhone.getText().trim(),
                                    tfEmail.getText().trim(), tfProof.getText().trim());
                guestService.update(g);
                setStatus("Guest updated: " + g.getName());
                refreshGuests();
            } catch (Exception ex) { showError(ex); }
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a guest to delete."); return; }
            int id = (int) guestModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete guest #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try { guestService.delete(id); setStatus("Guest #"+id+" deleted."); refreshGuests(); }
                catch (Exception ex) { showError(ex); }
            }
        });

        btnClr.addActionListener(e -> clearFields(tfName, tfPhone, tfEmail, tfProof, tfId));

        // Row selection → populate form
        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                tfId.setText(String.valueOf(guestModel.getValueAt(row, 0)));
                tfName.setText((String) guestModel.getValueAt(row, 1));
                tfPhone.setText((String) guestModel.getValueAt(row, 2));
                tfEmail.setText((String) guestModel.getValueAt(row, 3));
                tfProof.setText((String) guestModel.getValueAt(row, 4));
            }
        });

        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Room Panel
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildRoomPanel() {
        JPanel p = darkPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel form = darkCard();
        form.setLayout(new GridLayout(0, 4, 10, 8));
        form.setBorder(titledBorder("Add / Edit Room"));

        JTextField tfNum   = styledField();
        JComboBox<Room.RoomType> cbType = styledCombo(Room.RoomType.values());
        JTextField tfPrice = styledField();
        JComboBox<Room.Status> cbStatus = styledCombo(Room.Status.values());
        JTextField tfAmen  = styledField();

        form.add(label("Room Number *")); form.add(tfNum);
        form.add(label("Type"));          form.add(cbType);
        form.add(label("Price/Night (₹)")); form.add(tfPrice);
        form.add(label("Status"));        form.add(cbStatus);
        form.add(label("Amenities"));     form.add(tfAmen);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = styledButton("➕ Add Room",    SUCCESS);
        JButton btnUpd = styledButton("✏ Update",       ACCENT2);
        JButton btnDel = styledButton("🗑 Delete",       DANGER);
        JButton btnClr = styledButton("✖ Clear",        TEXT_DIM);
        btnRow.add(btnAdd); btnRow.add(btnUpd); btnRow.add(btnDel); btnRow.add(btnClr);

        JPanel top = darkPanel(new BorderLayout());
        top.add(form,   BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        String[] cols = {"Room#","Type","Price/Night","Status","Amenities"};
        roomModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(roomModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            try {
                validateNotEmpty(tfNum, "Room Number"); validateNotEmpty(tfPrice, "Price");
                int roomNo = Integer.parseInt(tfNum.getText().trim());
                Room r = new Room(roomNo,
                    (Room.RoomType) cbType.getSelectedItem(),
                    Double.parseDouble(tfPrice.getText().trim()),
                    tfAmen.getText().trim());
                r.setStatus((Room.Status) cbStatus.getSelectedItem());
                roomService.add(r);
                setStatus("Room " + roomNo + " added.");
                clearFields(tfNum, tfPrice, tfAmen);
                refreshRooms();
            } catch (NumberFormatException ex) {
                showWarn("Enter valid numbers for Room # and Price.");
            } catch (Exception ex) { showError(ex); }
        });

        btnUpd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a room to update."); return; }
            try {
                int roomNo = (int) roomModel.getValueAt(row, 0);
                Room r = new Room(roomNo,
                    (Room.RoomType) cbType.getSelectedItem(),
                    Double.parseDouble(tfPrice.getText().trim()),
                    tfAmen.getText().trim());
                r.setStatus((Room.Status) cbStatus.getSelectedItem());
                roomService.update(r);
                setStatus("Room " + roomNo + " updated.");
                refreshRooms();
            } catch (Exception ex) { showError(ex); }
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a room to delete."); return; }
            int roomNo = (int) roomModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete room " + roomNo + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try { roomService.delete(roomNo); setStatus("Room "+roomNo+" deleted."); refreshRooms(); }
                catch (Exception ex) { showError(ex); }
            }
        });

        btnClr.addActionListener(e -> clearFields(tfNum, tfPrice, tfAmen));

        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                tfNum.setText(String.valueOf(roomModel.getValueAt(row, 0)));
                cbType.setSelectedItem(Room.RoomType.valueOf((String)roomModel.getValueAt(row,1)));
                tfPrice.setText(String.valueOf(roomModel.getValueAt(row, 2)));
                cbStatus.setSelectedItem(Room.Status.valueOf((String)roomModel.getValueAt(row,3)));
                tfAmen.setText((String) roomModel.getValueAt(row, 4));
            }
        });

        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Booking Panel
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildBookingPanel() {
        JPanel p = darkPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel form = darkCard();
        form.setLayout(new GridLayout(0, 4, 10, 8));
        form.setBorder(titledBorder("New Booking"));

        JTextField tfGuestId   = styledField();
        JTextField tfRoom      = styledField();
        JTextField tfCheckIn   = styledField(); tfCheckIn.setText(LocalDate.now().toString());
        JTextField tfCheckOut  = styledField(); tfCheckOut.setText(LocalDate.now().plusDays(1).toString());

        form.add(label("Guest ID *"));       form.add(tfGuestId);
        form.add(label("Room Number *"));    form.add(tfRoom);
        form.add(label("Check-In (yyyy-MM-dd) *")); form.add(tfCheckIn);
        form.add(label("Check-Out (yyyy-MM-dd) *")); form.add(tfCheckOut);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnBook     = styledButton("📋 Book Room",   SUCCESS);
        JButton btnCheckIn  = styledButton("✅ Check-In",    ACCENT2);
        JButton btnCheckOut = styledButton("🚪 Check-Out",   ACCENT);
        JButton btnCancel   = styledButton("❌ Cancel Booking", DANGER);
        btnRow.add(btnBook); btnRow.add(btnCheckIn); btnRow.add(btnCheckOut); btnRow.add(btnCancel);

        JPanel top = darkPanel(new BorderLayout());
        top.add(form,   BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        String[] cols = {"Booking#","Guest","Room#","Check-In","Check-Out","Nights","Amount (₹)","Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(bookingModel);
        // Color rows by status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String status = (String) bookingModel.getValueAt(r, 7);
                setBackground(sel ? new Color(60, 80, 120) : BG_CARD);
                setForeground(switch (status) {
                    case "CHECKED_IN"  -> SUCCESS;
                    case "CHECKED_OUT" -> TEXT_DIM;
                    case "CANCELLED"   -> DANGER;
                    default            -> TEXT_MAIN;
                });
                return comp;
            }
        });
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        btnBook.addActionListener(e -> {
            try {
                validateNotEmpty(tfGuestId, "Guest ID"); validateNotEmpty(tfRoom, "Room Number");
                int gid  = Integer.parseInt(tfGuestId.getText().trim());
                int rnum = Integer.parseInt(tfRoom.getText().trim());
                LocalDate ci = LocalDate.parse(tfCheckIn.getText().trim());
                LocalDate co = LocalDate.parse(tfCheckOut.getText().trim());
                if (!co.isAfter(ci)) throw new Exception("Check-out must be after check-in.");

                Guest guest = guestService.findById(gid);
                if (guest == null) throw new Exception("Guest ID " + gid + " not found.");
                Room room = roomService.findById(rnum);
                if (room == null) throw new Exception("Room " + rnum + " not found.");

                Booking b = new Booking(0, gid, guest.getName(), rnum, ci, co, room.getPricePerNight());
                bookingService.add(b);
                setStatus("Booking confirmed for " + guest.getName() + " in room " + rnum);
                clearFields(tfGuestId, tfRoom);
                tfCheckIn.setText(LocalDate.now().toString());
                tfCheckOut.setText(LocalDate.now().plusDays(1).toString());
                refreshAll();
            } catch (Exception ex) { showError(ex); }
        });

        btnCheckIn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a booking to check in."); return; }
            try {
                int bid = (int) bookingModel.getValueAt(row, 0);
                bookingService.checkIn(bid);
                setStatus("Checked in: Booking #" + bid);
                refreshBookings();
            } catch (Exception ex) { showError(ex); }
        });

        btnCheckOut.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a booking to check out."); return; }
            try {
                int bid = (int) bookingModel.getValueAt(row, 0);
                bookingService.checkOut(bid);
                setStatus("Checked out: Booking #" + bid);
                refreshAll();
            } catch (Exception ex) { showError(ex); }
        });

        btnCancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a booking to cancel."); return; }
            int bid = (int) bookingModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel booking #" + bid + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try { bookingService.delete(bid); setStatus("Booking #"+bid+" cancelled."); refreshAll(); }
                catch (Exception ex) { showError(ex); }
            }
        });

        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Staff Panel
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildStaffPanel() {
        JPanel p = darkPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel form = darkCard();
        form.setLayout(new GridLayout(0, 4, 10, 8));
        form.setBorder(titledBorder("Add / Edit Staff"));

        JTextField tfName   = styledField(); JTextField tfPhone = styledField();
        JTextField tfEmail  = styledField(); JTextField tfDesg  = styledField();
        JTextField tfSalary = styledField();

        form.add(label("Name *"));        form.add(tfName);
        form.add(label("Phone *"));       form.add(tfPhone);
        form.add(label("Email"));         form.add(tfEmail);
        form.add(label("Designation")); form.add(tfDesg);
        form.add(label("Salary (₹)"));  form.add(tfSalary);

        JPanel btnRow = darkPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = styledButton("➕ Add Staff",  SUCCESS);
        JButton btnUpd = styledButton("✏ Update",      ACCENT2);
        JButton btnDel = styledButton("🗑 Delete",      DANGER);
        JButton btnClr = styledButton("✖ Clear",       TEXT_DIM);
        btnRow.add(btnAdd); btnRow.add(btnUpd); btnRow.add(btnDel); btnRow.add(btnClr);

        JPanel top = darkPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        String[] cols = {"ID","Name","Phone","Email","Designation","Salary (₹)"};
        staffModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(staffModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // Store ref for row-click population
        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                tfName.setText((String) staffModel.getValueAt(row, 1));
                tfPhone.setText((String) staffModel.getValueAt(row, 2));
                tfEmail.setText((String) staffModel.getValueAt(row, 3));
                tfDesg.setText((String) staffModel.getValueAt(row, 4));
                tfSalary.setText(String.valueOf(staffModel.getValueAt(row, 5)));
            }
        });

        btnAdd.addActionListener(e -> {
            try {
                validateNotEmpty(tfName, "Name"); validateNotEmpty(tfPhone, "Phone");
                Staff s = new Staff(0, tfName.getText().trim(), tfPhone.getText().trim(),
                    tfEmail.getText().trim(), tfDesg.getText().trim(),
                    tfSalary.getText().isEmpty() ? 0 : Double.parseDouble(tfSalary.getText().trim()));
                staffService.add(s);
                setStatus("Staff added: " + s.getName());
                clearFields(tfName, tfPhone, tfEmail, tfDesg, tfSalary);
                refreshStaff();
            } catch (NumberFormatException ex) {
                showWarn("Enter a valid salary amount.");
            } catch (Exception ex) { showError(ex); }
        });

        btnUpd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a staff member to update."); return; }
            try {
                int id = (int) staffModel.getValueAt(row, 0);
                Staff s = new Staff(id, tfName.getText().trim(), tfPhone.getText().trim(),
                    tfEmail.getText().trim(), tfDesg.getText().trim(),
                    tfSalary.getText().isEmpty() ? 0 : Double.parseDouble(tfSalary.getText().trim()));
                staffService.update(s);
                setStatus("Staff #" + id + " updated.");
                refreshStaff();
            } catch (Exception ex) { showError(ex); }
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showWarn("Select a staff member to delete."); return; }
            int id = (int) staffModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete staff #"+id+"?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try { staffService.delete(id); setStatus("Staff #"+id+" deleted."); refreshStaff(); }
                catch (Exception ex) { showError(ex); }
            }
        });

        btnClr.addActionListener(e -> clearFields(tfName, tfPhone, tfEmail, tfDesg, tfSalary));
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Status bar
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_SIDEBAR);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, new Color(50, 60, 80)));
        bar.setPreferredSize(new Dimension(0, 26));

        statusLabel = new JLabel("  ✔  System ready.");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_DIM);
        bar.add(statusLabel, BorderLayout.WEST);

        JLabel credit = new JLabel("Grand Hotel Management System  ");
        credit.setFont(FONT_SMALL);
        credit.setForeground(TEXT_DIM);
        bar.add(credit, BorderLayout.EAST);
        return bar;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Refresh helpers
    // ═══════════════════════════════════════════════════════════════════════
    private void refreshAll() {
        refreshGuests();
        refreshRooms();
        refreshBookings();
        refreshStaff();
        // Find dashboard panel and refresh
        JTabbedPane tabs = (JTabbedPane) ((BorderLayout)getContentPane().getLayout())
            .getLayoutComponent(BorderLayout.CENTER);
        if (tabs != null) {
            JPanel dash = (JPanel) tabs.getComponentAt(0);
            refreshDashboard(dash);
        }
    }

    private void refreshGuests() {
        try {
            guestModel.setRowCount(0);
            for (Guest g : guestService.findAll())
                guestModel.addRow(new Object[]{g.getId(), g.getName(), g.getPhone(), g.getEmail(), g.getIdProof()});
        } catch (Exception ex) { showError(ex); }
    }

    private void refreshRooms() {
        try {
            roomModel.setRowCount(0);
            for (Room r : roomService.findAll())
                roomModel.addRow(new Object[]{r.getRoomNumber(), r.getType().name(),
                    r.getPricePerNight(), r.getStatus().name(), r.getAmenities()});
        } catch (Exception ex) { showError(ex); }
    }

    private void refreshBookings() {
        try {
            bookingModel.setRowCount(0);
            for (Booking b : bookingService.findAll())
                bookingModel.addRow(new Object[]{b.getBookingId(), b.getGuestName(),
                    b.getRoomNumber(), b.getCheckIn(), b.getCheckOut(),
                    b.getNights(), b.getTotalAmount(), b.getStatus().name()});
        } catch (Exception ex) { showError(ex); }
    }

    private void refreshStaff() {
        try {
            staffModel.setRowCount(0);
            for (Staff s : staffService.findAll())
                staffModel.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(),
                    s.getEmail(), s.getDesignation(), s.getSalary()});
        } catch (Exception ex) { showError(ex); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Report
    // ═══════════════════════════════════════════════════════════════════════
    private void generateReport() {
        try {
            String report = reportService.generateReport();
            JTextArea ta = new JTextArea(report);
            ta.setEditable(false);
            ta.setFont(new Font("Courier New", Font.PLAIN, 12));
            ta.setBackground(BG_DARK);
            ta.setForeground(TEXT_MAIN);
            JScrollPane sp = new JScrollPane(ta);
            sp.setPreferredSize(new Dimension(700, 420));
            JOptionPane.showMessageDialog(this, sp, "📊 Hotel Report", JOptionPane.INFORMATION_MESSAGE);
            setStatus("Report generated and saved to file.");
        } catch (Exception ex) { showError(ex); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Backup thread
    // ═══════════════════════════════════════════════════════════════════════
    private void startBackupThread() {
        backupThread = new BackupThread(5, msg -> SwingUtilities.invokeLater(() -> setStatus(msg)));
        backupThread.start();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // UI helpers
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    private JPanel darkCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_DIM);
        return l;
    }

    private JTextField styledField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBackground(new Color(38, 48, 70));
        tf.setForeground(TEXT_MAIN);
        tf.setCaretColor(ACCENT);
        tf.setBorder(new CompoundBorder(
            new LineBorder(new Color(60, 75, 100)),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(FONT_BODY);
        cb.setBackground(new Color(38, 48, 70));
        cb.setForeground(TEXT_MAIN);
        return cb;
    }

    private JButton styledButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(color.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(color); }
        });
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(BG_CARD);
        t.setForeground(TEXT_MAIN);
        t.setFont(FONT_BODY);
        t.setRowHeight(26);
        t.setSelectionBackground(new Color(60, 80, 120));
        t.setSelectionForeground(Color.WHITE);
        t.setGridColor(new Color(45, 55, 80));
        t.setShowGrid(true);
        t.getTableHeader().setBackground(BG_SIDEBAR);
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setFont(FONT_HEAD);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        return t;
    }

    private TitledBorder titledBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
            new LineBorder(ACCENT, 1, true), " " + title + " ");
        tb.setTitleColor(ACCENT);
        tb.setTitleFont(FONT_HEAD);
        return tb;
    }

    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    private void validateNotEmpty(JTextField f, String name) throws Exception {
        if (f.getText().trim().isEmpty())
            throw new Exception(name + " is required.");
    }

    private void setStatus(String msg) {
        statusLabel.setText("  •  " + msg);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("⚠  " + ex.getMessage());
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Main
    // ═══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            HotelApp app = new HotelApp();
            app.setVisible(true);
        });
    }
}