import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HotelReservationSystem extends JFrame {

    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();

    private DefaultTableModel roomModel, bookingModel;
    private JTable roomTable, bookingTable;

    private JComboBox<String> categoryBox;
    private JLabel totalRoomsLabel, availableRoomsLabel, bookedRoomsLabel;

    private static final String ROOM_FILE = "rooms.dat";
    private static final String BOOKING_FILE = "bookings.dat";

    public HotelReservationSystem() {
        setTitle("Hotel Reservation System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadData();

        if (rooms.isEmpty()) {
            addDefaultRooms();
            saveData();
        }

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Hotel Reservation System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(25, 70, 140));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Rooms"));

        categoryBox = new JComboBox<>(new String[]{"All", "Standard", "Deluxe", "Suite"});
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Room Category:"));
        searchPanel.add(categoryBox);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        topPanel.add(searchPanel, BorderLayout.SOUTH);

        roomModel = new DefaultTableModel(
                new String[]{"Room No", "Category", "Price", "Status"}, 0
        );

        bookingModel = new DefaultTableModel(
                new String[]{"Booking ID", "Customer Name", "Room No", "Category", "Amount Paid"}, 0
        );

        roomTable = new JTable(roomModel);
        bookingTable = new JTable(bookingModel);

        styleTable(roomTable);
        styleTable(bookingTable);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.add("Available Rooms", new JScrollPane(roomTable));
        tabs.add("Booking Details", new JScrollPane(bookingTable));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 10));
        statsPanel.setBackground(new Color(245, 247, 250));

        totalRoomsLabel = createStatsLabel("Total Rooms: 0");
        availableRoomsLabel = createStatsLabel("Available Rooms: 0");
        bookedRoomsLabel = createStatsLabel("Booked Rooms: 0");

        statsPanel.add(totalRoomsLabel);
        statsPanel.add(availableRoomsLabel);
        statsPanel.add(bookedRoomsLabel);

        JButton bookButton = new JButton("Book Selected Room");
        JButton cancelButton = new JButton("Cancel Selected Booking");
        JButton refreshButton = new JButton("Refresh");

        styleButton(bookButton);
        styleButton(cancelButton);
        styleButton(refreshButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(245, 247, 250));
        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(refreshButton);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.add(statsPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshTables();

        searchButton.addActionListener(e -> searchRooms());
        showAllButton.addActionListener(e -> refreshTables());
        bookButton.addActionListener(e -> bookRoom());
        cancelButton.addActionListener(e -> cancelBooking());
        refreshButton.addActionListener(e -> refreshTables());
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private JLabel createStatsLabel(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return label;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
    }

    private void addDefaultRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(103, "Standard", 1500));

        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(203, "Deluxe", 2500));

        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
        rooms.add(new Room(303, "Suite", 4000));
    }

    private void refreshTables() {
        roomModel.setRowCount(0);
        bookingModel.setRowCount(0);

        for (Room room : rooms) {
            roomModel.addRow(new Object[]{
                    room.getRoomNumber(),
                    room.getCategory(),
                    room.getPrice(),
                    room.isAvailable() ? "Available" : "Booked"
            });
        }

        for (Booking booking : bookings) {
            bookingModel.addRow(new Object[]{
                    booking.getBookingId(),
                    booking.getCustomerName(),
                    booking.getRoomNumber(),
                    booking.getCategory(),
                    booking.getAmountPaid()
            });
        }

        updateStats();
    }

    private void searchRooms() {
        String selectedCategory = categoryBox.getSelectedItem().toString();

        roomModel.setRowCount(0);

        for (Room room : rooms) {
            if (selectedCategory.equals("All") ||
                    room.getCategory().equalsIgnoreCase(selectedCategory)) {

                roomModel.addRow(new Object[]{
                        room.getRoomNumber(),
                        room.getCategory(),
                        room.getPrice(),
                        room.isAvailable() ? "Available" : "Booked"
                });
            }
        }
    }

    private void updateStats() {
        int available = 0;
        int booked = 0;

        for (Room room : rooms) {
            if (room.isAvailable()) {
                available++;
            } else {
                booked++;
            }
        }

        totalRoomsLabel.setText("Total Rooms: " + rooms.size());
        availableRoomsLabel.setText("Available Rooms: " + available);
        bookedRoomsLabel.setText("Booked Rooms: " + booked);
    }

    private void bookRoom() {
        int selectedRow = roomTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }

        int roomNumber = Integer.parseInt(roomModel.getValueAt(selectedRow, 0).toString());

        Room selectedRoom = null;

        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null || !selectedRoom.isAvailable()) {
            JOptionPane.showMessageDialog(this, "Selected room is already booked.");
            return;
        }

        String customerName = JOptionPane.showInputDialog(this, "Enter Customer Name:");

        if (customerName == null || customerName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name cannot be empty.");
            return;
        }

        int payment = JOptionPane.showConfirmDialog(
                this,
                "Customer Name: " + customerName +
                        "\nRoom No: " + selectedRoom.getRoomNumber() +
                        "\nCategory: " + selectedRoom.getCategory() +
                        "\nAmount: ₹" + selectedRoom.getPrice() +
                        "\n\nConfirm Payment?",
                "Payment Simulation",
                JOptionPane.YES_NO_OPTION
        );

        if (payment == JOptionPane.YES_OPTION) {
            selectedRoom.setAvailable(false);

            int bookingId = generateBookingId();

            Booking booking = new Booking(
                    bookingId,
                    customerName,
                    selectedRoom.getRoomNumber(),
                    selectedRoom.getCategory(),
                    selectedRoom.getPrice()
            );

            bookings.add(booking);
            saveData();
            refreshTables();

            JOptionPane.showMessageDialog(this,
                    "Room booked successfully!\nBooking ID: " + bookingId);
        } else {
            JOptionPane.showMessageDialog(this, "Payment cancelled. Booking not completed.");
        }
    }

    private int generateBookingId() {
        int maxId = 1000;

        for (Booking booking : bookings) {
            if (booking.getBookingId() > maxId) {
                maxId = booking.getBookingId();
            }
        }

        return maxId + 1;
    }

    private void cancelBooking() {
        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking from Booking Details tab.");
            return;
        }

        int bookingId = Integer.parseInt(bookingModel.getValueAt(selectedRow, 0).toString());

        Booking bookingToCancel = null;

        for (Booking booking : bookings) {
            if (booking.getBookingId() == bookingId) {
                bookingToCancel = booking;
                break;
            }
        }

        if (bookingToCancel == null) {
            JOptionPane.showMessageDialog(this, "Booking not found.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel Booking ID: " + bookingId + "?",
                "Cancel Reservation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            for (Room room : rooms) {
                if (room.getRoomNumber() == bookingToCancel.getRoomNumber()) {
                    room.setAvailable(true);
                    break;
                }
            }

            bookings.remove(bookingToCancel);
            saveData();
            refreshTables();

            JOptionPane.showMessageDialog(this, "Reservation cancelled successfully.");
        }
    }

    private void saveData() {
        try {
            ObjectOutputStream roomOut = new ObjectOutputStream(new FileOutputStream(ROOM_FILE));
            roomOut.writeObject(rooms);
            roomOut.close();

            ObjectOutputStream bookingOut = new ObjectOutputStream(new FileOutputStream(BOOKING_FILE));
            bookingOut.writeObject(bookings);
            bookingOut.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data.");
        }
    }

    private void loadData() {
        try {
            ObjectInputStream roomIn = new ObjectInputStream(new FileInputStream(ROOM_FILE));
            rooms = (ArrayList<Room>) roomIn.readObject();
            roomIn.close();

            ObjectInputStream bookingIn = new ObjectInputStream(new FileInputStream(BOOKING_FILE));
            bookings = (ArrayList<Booking>) bookingIn.readObject();
            bookingIn.close();

        } catch (Exception e) {
            rooms = new ArrayList<>();
            bookings = new ArrayList<>();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HotelReservationSystem().setVisible(true);
        });
    }
}