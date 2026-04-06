import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HotelApp {
    public static int RoomCapacity = 200;
    public static int StaffCapacity = 500;
    public static int getRoomCapacity() { return RoomCapacity; }
    public static int getStaffCapacity() { return StaffCapacity; }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CustomerData person = new CustomerData();
        RoomData room = new RoomData();
        StaffData staff = new StaffData();

        System.out.println("\n========================================");
        System.out.println("   DEUCENG HOTEL YONETIM SISTEMI");
        System.out.println("========================================\n");
        System.out.println("GUI icin: java -cp bin HotelGUI\n");

        boolean running = true;
        while (running) {
            System.out.println("---------- ANA MENU ----------");
            System.out.println(" 1  | Oda Ekle");
            System.out.println(" 2  | Oda Listele");
            System.out.println(" 3  | Musteri Ekle");
            System.out.println(" 4  | Musteri Listele");
            System.out.println(" 5  | Rezervasyon Yap");
            System.out.println(" 6  | Personel Ekle");
            System.out.println(" 7  | Personel Listele");
            System.out.println(" 0  | Cikis");
            System.out.println("------------------------------");
            System.out.print("Seciminiz: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Oda numarasi: ");
                    int rNo = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Tip (Regular/Deluxe/Suite): ");
                    String type = scanner.nextLine().trim();
                    System.out.print("Klima (true/false): ");
                    boolean ac = Boolean.parseBoolean(scanner.nextLine().trim());
                    System.out.print("Balkon (true/false): ");
                    boolean bal = Boolean.parseBoolean(scanner.nextLine().trim());
                    System.out.print("Fiyat: ");
                    double pr = Double.parseDouble(scanner.nextLine().trim());
                    room.addRoom(rNo, type, ac, bal, pr);
                    break;
                case "2":
                    for (int i = 0; i < RoomData.Room_id; i++) {
                        System.out.printf("Oda %d - %s - %s - %s - %.2f TL%n",
                            RoomData.room[i].getRoomNumber(), RoomData.room[i].getType(),
                            RoomData.room[i].getAC(), RoomData.room[i].getB(), RoomData.room[i].getPrice());
                    }
                    break;
                case "3":
                    System.out.print("Ad: "); String name = scanner.nextLine().trim();
                    System.out.print("Soyad: "); String surname = scanner.nextLine().trim();
                    System.out.print("Cinsiyet: "); String gender = scanner.nextLine().trim();
                    System.out.print("Dogum (GG.AA.YYYY): "); String birth = scanner.nextLine().trim();
                    System.out.print("Adres: "); String addr = scanner.nextLine().trim();
                    System.out.print("Ilce: "); String dist = scanner.nextLine().trim();
                    System.out.print("Sehir: "); String city = scanner.nextLine().trim();
                    System.out.print("Telefon: "); String phone = scanner.nextLine().trim();
                    Customers c = new Customers(name, surname, addr, phone, gender, birth, dist, city);
                    person.addCustomer(c, new PhoneDetails(phone));
                    break;
                case "4":
                    person.list();
                    break;
                case "5":
                    try {
                        person.list();
                        System.out.print("Musteri No: ");
                        int cid = Integer.parseInt(scanner.nextLine().trim()) - 1;
                        System.out.print("Giris tarihi (GG.AA.YYYY): ");
                        LocalDate ci = LocalDate.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("Cikis tarihi (GG.AA.YYYY): ");
                        LocalDate co = LocalDate.parse(scanner.nextLine().trim(), FMT);
                        List<Rooms> avail = RoomData.getAvailableRooms(ci, co);
                        System.out.println("Bos odalar:");
                        for (Rooms rm : avail) {
                            System.out.printf("  Oda %d - %s - %.2f TL%n", rm.getRoomNumber(), rm.getType(), rm.getPrice());
                        }
                        System.out.print("Oda No: ");
                        int roomNo = Integer.parseInt(scanner.nextLine().trim());
                        int idx = RoomData.findRoomByNumber(roomNo);
                        if (idx >= 0 && RoomData.room[idx].addBooking(cid, ci, co)) {
                            System.out.println("Rezervasyon basarili!");
                        } else { System.out.println("Rezervasyon yapilamadi!"); }
                    } catch (Exception e) { System.out.println("Hata: " + e.getMessage()); }
                    break;
                case "6":
                    System.out.print("Ad: "); String sn = scanner.nextLine().trim();
                    System.out.print("Soyad: "); String ss = scanner.nextLine().trim();
                    System.out.print("Cinsiyet: "); String sg = scanner.nextLine().trim();
                    System.out.print("Dogum: "); String sb = scanner.nextLine().trim();
                    System.out.print("Adres: "); String sa = scanner.nextLine().trim();
                    System.out.print("Ilce: "); String sd = scanner.nextLine().trim();
                    System.out.print("Sehir: "); String sc = scanner.nextLine().trim();
                    System.out.print("Telefon: "); String sp = scanner.nextLine().trim();
                    System.out.print("Gorev: "); String st = scanner.nextLine().trim();
                    System.out.print("Maas: "); double sl = Double.parseDouble(scanner.nextLine().trim());
                    staffData_addEmp(staff, sn, ss, sa, sp, sg, sb, sc, sd, st, sl);
                    break;
                case "7":
                    staff.list();
                    break;
                case "0":
                    running = false;
                    System.out.println("Cikis yapiliyor...");
                    break;
                default:
                    System.out.println("Gecersiz secim!");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void staffData_addEmp(StaffData staff, String n, String s, String a, String p,
            String g, String b, String c, String d, String t, double sal) {
        Staff emp = new Staff(n, s, a, p, g, b, c, d, t, sal);
        staff.addEmployee(emp);
    }
}
