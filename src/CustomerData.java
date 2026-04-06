public class CustomerData {

    public static Customers[] customer;
    public PhoneDetails[] phonedetails;
    public static int Customer_id;

    public CustomerData() {
        customer = new Customers[200];
        phonedetails = new PhoneDetails[200];
        Customer_id = 0;
    }

    public void addCustomer(Customers b, PhoneDetails pd) {
        customer[Customer_id] = b;
        phonedetails[Customer_id] = pd;
        Customer_id++;
        System.out.println("Musteri #" + Customer_id + " (" + b.getName() + " " + b.getSurname() + ") eklendi.");
    }

    public void list() {
        if (Customer_id == 0) {
            System.out.println("Henuz musteri eklenmedi.\n");
            return;
        }
        System.out.println("\n====== MUSTERI LISTESI ======");
        System.out.println(String.format("%-6s %-10s %-10s %-8s %-12s %-15s %-15s", "No", "Ad", "Soyad", "Cinsiyet", "Dogum", "Adres", "Telefon"));
        System.out.println("--------------------------------------------------------------------------------");
        for (int i = 0; i < Customer_id; i++) {
            System.out.println(String.format("%-6d %-10s %-10s %-8s %-12s %-15s %-15s",
                    i + 1, customer[i].getName(), customer[i].getSurname(),
                    customer[i].getGender(), customer[i].getBirthdate(),
                    customer[i].getAdress(), customer[i].getPhone()));
        }
        System.out.println();
    }

    public void searchCustomer(String pattern) {
        System.out.println("\n++++++ Arama Sonuclari ++++++\n");
        boolean found = false;
        for (int i = 0; i < Customer_id; i++) {
            String fullname = customer[i].getName().toUpperCase() + customer[i].getSurname().toUpperCase();

            if (pattern.contains("*")) {
                String preword = pattern.substring(0, pattern.indexOf("*"));
                String afterword = pattern.substring(pattern.indexOf("*") + 1);
                if (fullname.startsWith(preword) && fullname.endsWith(afterword)) {
                    System.out.println(display(i));
                    found = true;
                }
            } else if (pattern.contains("?")) {
                if (pattern.length() != fullname.length()) continue;
                boolean match = true;
                for (int j = 0; j < pattern.length(); j++) {
                    if (pattern.charAt(j) != '?' && pattern.charAt(j) != fullname.charAt(j)) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    System.out.println(display(i));
                    found = true;
                }
            } else {
                // Direkt isim/soyisim arama
                if (fullname.contains(pattern.toUpperCase())) {
                    System.out.println(display(i));
                    found = true;
                }
            }
        }
        if (!found) System.out.println("Sonuc bulunamadi.");
    }

    public String display(int i) {
        return String.format("    Musteri #%d %-8s %-8s %-10s %-10s %-10s %-10s", i + 1, customer[i].getName(), customer[i].getSurname(),
                customer[i].getGender(), customer[i].getBirthdate(), customer[i].getAdress(), customer[i].getPhone());
    }
}
