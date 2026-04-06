import java.time.LocalDate;
import java.util.*;

public class RoomData {

    public static Rooms[] room;
    public static int Room_id;

    public RoomData() {
        room = new Rooms[200];
        Room_id = 0;
    }

    public void addRoom(int roomNumber, String type, boolean aircondition, boolean balcony, double price) {
        for (int i = 0; i < Room_id; i++) {
            if (room[i].getRoomNumber() == roomNumber) {
                System.out.println("Hata: " + roomNumber + " numarali oda zaten mevcut!");
                return;
            }
        }
        if (Room_id >= room.length) {
            System.out.println("Hata: Maksimum oda kapasitesine ulasildi!");
            return;
        }
        room[Room_id] = new Rooms(roomNumber, type, aircondition, balcony, price);
        Room_id++;
        // Oda numarasina gore sirala
        Arrays.sort(room, 0, Room_id, Comparator.comparingInt(Rooms::getRoomNumber));
    }

    public static int findRoomByNumber(int roomNumber) {
        for (int i = 0; i < Room_id; i++) {
            if (room[i].getRoomNumber() == roomNumber) return i;
        }
        return -1;
    }

    // Tarih araliginda bos odalari bul
    public static List<Rooms> getAvailableRooms(LocalDate from, LocalDate to) {
        List<Rooms> available = new ArrayList<>();
        for (int i = 0; i < Room_id; i++) {
            if (room[i].isAvailable(from, to)) available.add(room[i]);
        }
        return available;
    }

    // Tum katlari bul
    public static Set<Integer> getFloors() {
        TreeSet<Integer> floors = new TreeSet<>();
        for (int i = 0; i < Room_id; i++) {
            floors.add(room[i].getFloor());
        }
        return floors;
    }

    // Belirli kattaki odalari bul
    public static List<Rooms> getRoomsByFloor(int floor) {
        List<Rooms> result = new ArrayList<>();
        for (int i = 0; i < Room_id; i++) {
            if (room[i].getFloor() == floor) result.add(room[i]);
        }
        return result;
    }

    // Tarih araliginda en cok bos olan odayi bul
    public static Rooms getMostAvailableRoom(LocalDate from, LocalDate to) {
        Rooms best = null;
        int maxFree = -1;
        for (int i = 0; i < Room_id; i++) {
            int free = room[i].getFreeDays(from, to);
            if (free > maxFree) {
                maxFree = free;
                best = room[i];
            }
        }
        return best;
    }
}
