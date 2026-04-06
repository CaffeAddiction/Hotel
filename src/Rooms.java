import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Rooms {

    private int roomNumber;
    private String type;
    private boolean aircondition, balcony;
    private double price;

    // Rezervasyonlar
    private List<Booking> bookings;

    public Rooms(int roomNumber, String type, boolean aircondition, boolean balcony, double price) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.aircondition = aircondition;
        this.balcony = balcony;
        this.price = price;
        this.bookings = new ArrayList<>();
    }

    public int getRoomNumber() { return roomNumber; }
    public int getFloor() { return roomNumber / 100; }
    public String getType() { return type; }
    public boolean getAircondition() { return aircondition; }
    public boolean getBalcony() { return balcony; }
    public double getPrice() { return price; }

    public String getAC() { return aircondition ? "Klima" : "Klimasiz"; }
    public String getB() { return balcony ? "Balkon" : "Balkonsuz"; }

    // Bugunku durumu kontrol
    public boolean isOccupiedToday() {
        return isOccupiedOn(LocalDate.now());
    }

    public boolean isOccupiedOn(LocalDate date) {
        for (Booking b : bookings) {
            if (!date.isBefore(b.checkIn) && date.isBefore(b.checkOut)) return true;
        }
        return false;
    }

    // Tarih araliginda musait mi
    public boolean isAvailable(LocalDate from, LocalDate to) {
        for (Booking b : bookings) {
            if (from.isBefore(b.checkOut) && to.isAfter(b.checkIn)) return false;
        }
        return true;
    }

    // Rezervasyon ekle
    public boolean addBooking(int customerId, LocalDate checkIn, LocalDate checkOut) {
        if (!isAvailable(checkIn, checkOut)) return false;
        bookings.add(new Booking(customerId, checkIn, checkOut));
        return true;
    }

    // Rezervasyon sil
    public boolean removeBooking(int customerId, LocalDate checkIn) {
        return bookings.removeIf(b -> b.customerId == customerId && b.checkIn.equals(checkIn));
    }

    // Bugunki musteri
    public int getCurrentCustomerId() {
        LocalDate today = LocalDate.now();
        for (Booking b : bookings) {
            if (!today.isBefore(b.checkIn) && today.isBefore(b.checkOut)) return b.customerId;
        }
        return -1;
    }

    // Belirli tarihteki musteri
    public int getCustomerIdOn(LocalDate date) {
        for (Booking b : bookings) {
            if (!date.isBefore(b.checkIn) && date.isBefore(b.checkOut)) return b.customerId;
        }
        return -1;
    }

    public List<Booking> getBookings() { return bookings; }

    // Belirli tarih araliginda bos gun sayisi
    public int getFreeDays(LocalDate from, LocalDate to) {
        int free = 0;
        for (LocalDate d = from; d.isBefore(to); d = d.plusDays(1)) {
            if (!isOccupiedOn(d)) free++;
        }
        return free;
    }

    // Toplam bos gun (bu ay)
    public int getFreeDaysThisMonth() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = start.plusMonths(1);
        return getFreeDays(start, end);
    }

    // ===================== Booking Inner Class =====================
    public static class Booking {
        public int customerId;
        public LocalDate checkIn;
        public LocalDate checkOut;

        public Booking(int customerId, LocalDate checkIn, LocalDate checkOut) {
            this.customerId = customerId;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
        }
    }
}
