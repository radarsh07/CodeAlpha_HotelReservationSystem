import java.io.Serializable;

public class Booking implements Serializable {

    private int bookingId;
    private String customerName;
    private int roomNumber;
    private String category;
    private double amountPaid;

    public Booking(int bookingId, String customerName, int roomNumber, String category, double amountPaid) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.amountPaid = amountPaid;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getAmountPaid() {
        return amountPaid;
    }
}