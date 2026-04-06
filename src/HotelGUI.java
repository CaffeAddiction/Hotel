import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

public class HotelGUI extends JFrame {

    // Modern Renkler
    private static final Color BG_DARK = new Color(30, 30, 46);
    private static final Color BG_SURFACE = new Color(36, 36, 54);
    private static final Color BG_CARD = new Color(45, 45, 68);
    private static final Color BG_INPUT = new Color(55, 55, 80);
    private static final Color BG_MAIN = new Color(24, 24, 37);
    private static final Color ACCENT_BLUE = new Color(86, 156, 255);
    private static final Color ACCENT_GREEN = new Color(76, 191, 115);
    private static final Color ACCENT_RED = new Color(243, 95, 95);
    private static final Color ACCENT_ORANGE = new Color(255, 170, 51);
    private static final Color ACCENT_PURPLE = new Color(160, 110, 240);
    private static final Color TEXT_PRIMARY = new Color(220, 220, 240);
    private static final Color TEXT_SECONDARY = new Color(140, 140, 170);
    private static final Color TEXT_MUTED = new Color(100, 100, 130);
    private static final Color BORDER_COLOR = new Color(60, 60, 85);
    private static final Color ROOM_FREE = new Color(50, 120, 70);
    private static final Color ROOM_OCCUPIED = new Color(160, 50, 50);
    private static final Color ROOM_SELECTED = new Color(70, 100, 180);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private CustomerData customerData;
    private RoomData roomData;
    private StaffData staffData;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeNavBtn;

    // Tablo modelleri
    private DefaultTableModel roomTableModel, customerTableModel, staffTableModel, searchResultModel;

    // Doluluk labellari
    private JLabel lblTotal, lblOccupied, lblEmpty, lblRate;

    // Kat gorunum paneli
    private JPanel floorViewPanel;

    public HotelGUI() {
        customerData = new CustomerData();
        roomData = new RoomData();
        staffData = new StaffData();

        setTitle("DEUCENG Hotel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);

        setLayout(new BorderLayout(0, 0));
        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        loadTestData();
        refreshAll();
    }

    // ===================== TEST VERILERI =====================
    private void loadTestData() {
        // Kat 1 - Regular
        roomData.addRoom(101, "Regular", true, false, 200);
        roomData.addRoom(102, "Regular", true, false, 200);
        roomData.addRoom(103, "Regular", false, false, 150);
        roomData.addRoom(104, "Regular", true, false, 180);
        // Kat 2 - Deluxe
        roomData.addRoom(201, "Deluxe", true, true, 350);
        roomData.addRoom(202, "Deluxe", true, true, 350);
        roomData.addRoom(203, "Deluxe", true, true, 400);
        // Kat 3 - Suite
        roomData.addRoom(301, "Suite", true, true, 500);
        roomData.addRoom(302, "Suite", true, true, 600);

        String[][] musteriler = {
            {"Ahmet", "Yilmaz", "Ataturk Cad. 12", "+905551234567", "E", "15.03.1985", "Konak", "Izmir"},
            {"Ayse", "Demir", "Cumhuriyet Blv. 5", "+905329876543", "K", "22.07.1990", "Alsancak", "Izmir"},
            {"Mehmet", "Kara", "Istiklal Sk. 8", "+905441112233", "E", "01.11.1978", "Kadikoy", "Istanbul"},
            {"Fatma", "Celik", "Zafer Mah. 3", "+905067778899", "K", "10.05.1995", "Cankaya", "Ankara"},
            {"Ali", "Ozturk", "Deniz Sk. 22", "+905213334455", "E", "30.12.1988", "Bornova", "Izmir"},
            {"Zehra", "Aksoy", "Gul Mah. 7", "+905551119999", "K", "18.06.1992", "Buca", "Izmir"},
        };
        for (String[] m : musteriler) {
            Customers c = new Customers(m[0], m[1], m[2], m[3], m[4], m[5], m[6], m[7]);
            customerData.addCustomer(c, new PhoneDetails(m[3]));
        }

        Staff s1 = new Staff("Hasan", "Yildiz", "Merkez Mah.", "+905001112233", "E", "05.06.1980", "Izmir", "Konak", "administrator", 15000);
        Staff s2 = new Staff("Zeynep", "Kose", "Kordon Sk.", "+905002223344", "K", "12.09.1992", "Izmir", "Alsancak", "receptionist", 10000);
        Staff s3 = new Staff("Veli", "Sahin", "Gul Mah.", "+905003334455", "E", "20.01.1987", "Izmir", "Buca", "housekeeper", 8500);
        staffData.addEmployee(s1);
        staffData.addEmployee(s2);
        staffData.addEmployee(s3);

        // Rezervasyonlar
        LocalDate today = LocalDate.now();
        RoomData.room[findIdx(101)].addBooking(0, today.minusDays(2), today.plusDays(3));
        RoomData.room[findIdx(201)].addBooking(1, today.minusDays(1), today.plusDays(5));
        RoomData.room[findIdx(301)].addBooking(2, today, today.plusDays(7));
        RoomData.room[findIdx(103)].addBooking(3, today.plusDays(2), today.plusDays(6));
        RoomData.room[findIdx(202)].addBooking(4, today.minusDays(3), today.plusDays(1));
    }

    private int findIdx(int roomNo) { return RoomData.findRoomByNumber(roomNo); }

    // ===================== SIDEBAR =====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_DARK);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        // Logo
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(25, 22, 30, 22));
        logoPanel.setMaximumSize(new Dimension(230, 85));
        JLabel logo = new JLabel("DEUCENG");
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setForeground(ACCENT_BLUE);
        JLabel subLogo = new JLabel("Hotel Management");
        subLogo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLogo.setForeground(TEXT_MUTED);
        logoPanel.add(logo, BorderLayout.NORTH);
        logoPanel.add(subLogo, BorderLayout.SOUTH);
        sidebar.add(logoPanel);

        // Separator
        sidebar.add(createSeparator());
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        // Nav items
        JLabel navLabel = new JLabel("   MENU");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        navLabel.setForeground(TEXT_MUTED);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        navLabel.setMaximumSize(new Dimension(230, 20));
        sidebar.add(navLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        String[][] items = {
            {"Oda Gorunumu", "floorview"},
            {"Rezervasyon", "reservation"},
            {"Musteriler", "customers"},
            {"Personel", "staff"},
        };
        for (String[] item : items) {
            sidebar.add(createNavButton(item[0], item[1]));
            sidebar.add(Box.createRigidArea(new Dimension(0, 3)));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createSeparator());

        JLabel ver = new JLabel("   v3.0 Modern UI");
        ver.setFont(new Font("SansSerif", Font.PLAIN, 10));
        ver.setForeground(TEXT_MUTED);
        ver.setAlignmentX(Component.LEFT_ALIGNMENT);
        ver.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        ver.setMaximumSize(new Dimension(230, 35));
        sidebar.add(ver);

        return sidebar;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(230, 1));
        sep.setForeground(BORDER_COLOR);
        return sep;
    }

    private JButton createNavButton(String text, String panelName) {
        JButton btn = new JButton("    " + text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(BG_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(230, 42));
        btn.setPreferredSize(new Dimension(230, 42));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != activeNavBtn) { btn.setBackground(BG_SURFACE); btn.setForeground(TEXT_PRIMARY); }
            }
            public void mouseExited(MouseEvent e) {
                if (btn != activeNavBtn) { btn.setBackground(BG_DARK); btn.setForeground(TEXT_SECONDARY); }
            }
        });

        btn.addActionListener(e -> {
            if (activeNavBtn != null) { activeNavBtn.setBackground(BG_DARK); activeNavBtn.setForeground(TEXT_SECONDARY); }
            activeNavBtn = btn;
            btn.setBackground(ACCENT_BLUE);
            btn.setForeground(Color.WHITE);
            cardLayout.show(contentPanel, panelName);
            refreshAll();
        });

        if (panelName.equals("floorview")) {
            activeNavBtn = btn;
            btn.setBackground(ACCENT_BLUE);
            btn.setForeground(Color.WHITE);
        }

        return btn;
    }

    // ===================== MAIN AREA =====================
    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG_MAIN);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_DARK);
        topBar.setPreferredSize(new Dimension(0, 50));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        JLabel topTitle = new JLabel("Hotel Yonetim Paneli");
        topTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        topTitle.setForeground(TEXT_PRIMARY);
        topBar.add(topTitle, BorderLayout.WEST);

        JLabel dateLabel = new JLabel("Bugun: " + LocalDate.now().format(DATE_FMT));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dateLabel.setForeground(TEXT_MUTED);
        topBar.add(dateLabel, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_MAIN);

        contentPanel.add(createFloorViewPanel(), "floorview");
        contentPanel.add(createReservationPanel(), "reservation");
        contentPanel.add(createCustomerPanel(), "customers");
        contentPanel.add(createStaffPanel(), "staff");

        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    // ===================== KAT GORUNUM PANELI =====================
    private JPanel createFloorViewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Ozet kartlari
        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 12, 0));
        summaryRow.setOpaque(false);
        summaryRow.setPreferredSize(new Dimension(0, 90));

        lblTotal = createStatValue("0");
        lblOccupied = createStatValue("0");
        lblEmpty = createStatValue("0");
        lblRate = createStatValue("%0");

        summaryRow.add(createStatCard("Toplam Oda", lblTotal, ACCENT_BLUE));
        summaryRow.add(createStatCard("Dolu", lblOccupied, ACCENT_RED));
        summaryRow.add(createStatCard("Bos", lblEmpty, ACCENT_GREEN));
        summaryRow.add(createStatCard("Doluluk", lblRate, ACCENT_PURPLE));

        // Kat gorunumu
        floorViewPanel = new JPanel();
        floorViewPanel.setLayout(new BoxLayout(floorViewPanel, BoxLayout.Y_AXIS));
        floorViewPanel.setBackground(BG_MAIN);

        JScrollPane scroll = new JScrollPane(floorViewPanel);
        scroll.setBackground(BG_MAIN);
        scroll.getViewport().setBackground(BG_MAIN);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Oda ekleme butonu
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBar.setOpaque(false);
        JButton btnAddRoom = createModernButton("+ Oda Ekle", ACCENT_BLUE);
        btnAddRoom.addActionListener(e -> showAddRoomDialog());
        actionBar.add(btnAddRoom);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(summaryRow, BorderLayout.NORTH);
        top.add(actionBar, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshFloorView() {
        floorViewPanel.removeAll();
        Set<Integer> floors = RoomData.getFloors();

        int totalDolu = 0, totalBos = 0;
        for (int i = 0; i < RoomData.Room_id; i++) {
            if (RoomData.room[i].isOccupiedToday()) totalDolu++;
            else totalBos++;
        }
        lblTotal.setText(String.valueOf(RoomData.Room_id));
        lblOccupied.setText(String.valueOf(totalDolu));
        lblEmpty.setText(String.valueOf(totalBos));
        lblRate.setText(RoomData.Room_id > 0 ? String.format("%%%.0f", totalDolu * 100.0 / RoomData.Room_id) : "%0");

        for (int floor : floors) {
            List<Rooms> rooms = RoomData.getRoomsByFloor(floor);

            JPanel floorPanel = new JPanel(new BorderLayout(10, 10));
            floorPanel.setBackground(BG_CARD);
            floorPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));
            floorPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            floorPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel floorLabel = new JLabel("Kat " + floor);
            floorLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            floorLabel.setForeground(TEXT_PRIMARY);

            String floorType = rooms.isEmpty() ? "" : rooms.get(0).getType();
            JLabel typeLabel = new JLabel("  " + floorType);
            typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            typeLabel.setForeground(TEXT_MUTED);

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            headerPanel.setOpaque(false);
            headerPanel.add(floorLabel);
            headerPanel.add(typeLabel);

            JPanel roomsGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
            roomsGrid.setOpaque(false);

            for (Rooms r : rooms) {
                JButton roomBtn = createRoomButton(r);
                roomsGrid.add(roomBtn);
            }

            floorPanel.add(headerPanel, BorderLayout.NORTH);
            floorPanel.add(roomsGrid, BorderLayout.CENTER);

            floorViewPanel.add(floorPanel);
            floorViewPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        floorViewPanel.revalidate();
        floorViewPanel.repaint();
    }

    private JButton createRoomButton(Rooms r) {
        boolean occupied = r.isOccupiedToday();
        String custName = "";
        if (occupied) {
            int cid = r.getCurrentCustomerId();
            if (cid >= 0 && cid < CustomerData.Customer_id) {
                custName = CustomerData.customer[cid].getName().substring(0, 1) + ". " +
                           CustomerData.customer[cid].getSurname();
            }
        }

        String html = "<html><center><b>" + r.getRoomNumber() + "</b><br><font size=2>" +
                (occupied ? custName : "Bos") + "</font></center></html>";

        JButton btn = new JButton(html);
        btn.setPreferredSize(new Dimension(100, 60));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(occupied ? ROOM_OCCUPIED : ROOM_FREE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            Color base = occupied ? ROOM_OCCUPIED : ROOM_FREE;
            public void mouseEntered(MouseEvent e) { btn.setBackground(base.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(base); }
        });

        btn.addActionListener(e -> showRoomDetailDialog(r));

        return btn;
    }

    // ===================== ODA DETAY DIALOG =====================
    private void showRoomDetailDialog(Rooms r) {
        JDialog dialog = new JDialog(this, "Oda " + r.getRoomNumber() + " Detay", true);
        dialog.setSize(550, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_SURFACE);
        dialog.setLayout(new BorderLayout(15, 15));

        // Baslik
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        JLabel title = new JLabel("Oda " + r.getRoomNumber());
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel status = new JLabel(r.isOccupiedToday() ? "  DOLU" : "  BOS");
        status.setFont(new Font("SansSerif", Font.BOLD, 13));
        status.setForeground(r.isOccupiedToday() ? ACCENT_RED : ACCENT_GREEN);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        titleRow.add(title);
        titleRow.add(status);
        header.add(titleRow, BorderLayout.NORTH);

        // Bilgiler
        String info = String.format("Kat: %d  |  Tip: %s  |  %s  |  %s  |  %.2f TL/gece",
                r.getFloor(), r.getType(), r.getAC(), r.getB(), r.getPrice());
        JLabel infoLabel = new JLabel(info);
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoLabel.setForeground(TEXT_SECONDARY);
        header.add(infoLabel, BorderLayout.SOUTH);

        // Rezervasyon tablosu
        String[] cols = {"Musteri", "Giris", "Cikis", "Gun", "Durum"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        LocalDate today = LocalDate.now();
        for (Rooms.Booking b : r.getBookings()) {
            String cName = (b.customerId >= 0 && b.customerId < CustomerData.Customer_id)
                ? CustomerData.customer[b.customerId].getName() + " " + CustomerData.customer[b.customerId].getSurname()
                : "Bilinmeyen";
            long days = ChronoUnit.DAYS.between(b.checkIn, b.checkOut);
            String durum;
            if (today.isBefore(b.checkIn)) durum = "Yaklasan";
            else if (today.isBefore(b.checkOut)) durum = "Aktif";
            else durum = "Tamamlandi";

            model.addRow(new Object[]{cName, b.checkIn.format(DATE_FMT), b.checkOut.format(DATE_FMT), days, durum});
        }

        JTable table = createDarkTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 25));
        JLabel rezLabel = new JLabel("Rezervasyonlar");
        rezLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        rezLabel.setForeground(TEXT_PRIMARY);
        rezLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        tablePanel.add(rezLabel, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        // 30 gunluk takvim gorunumu
        JPanel calendarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        calendarPanel.setOpaque(false);
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));

        JLabel calLabel = new JLabel("Sonraki 30 Gun:  ");
        calLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        calLabel.setForeground(TEXT_SECONDARY);
        calendarPanel.add(calLabel);

        for (int d = 0; d < 30; d++) {
            LocalDate date = today.plusDays(d);
            boolean occ = r.isOccupiedOn(date);
            JPanel dayBox = new JPanel();
            dayBox.setPreferredSize(new Dimension(14, 14));
            dayBox.setBackground(occ ? ACCENT_RED : ACCENT_GREEN);
            dayBox.setToolTipText(date.format(DATE_FMT) + (occ ? " - Dolu" : " - Bos"));
            calendarPanel.add(dayBox);
        }

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        legendPanel.setOpaque(false);
        legendPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 10, 25));
        legendPanel.add(createLegendItem("Bos", ACCENT_GREEN));
        legendPanel.add(createLegendItem("Dolu", ACCENT_RED));

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.add(calendarPanel);
        bottomPanel.add(legendPanel);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(tablePanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel box = new JPanel();
        box.setPreferredSize(new Dimension(10, 10));
        box.setBackground(color);
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lbl.setForeground(TEXT_SECONDARY);
        item.add(box);
        item.add(lbl);
        return item;
    }

    // ===================== ODA EKLE DIALOG =====================
    private void showAddRoomDialog() {
        JDialog dialog = new JDialog(this, "Yeni Oda Ekle", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_SURFACE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField tfNo = createDarkField(15);
        JComboBox<String> cbType = createDarkCombo(new String[]{"Regular", "Deluxe", "Suite"});
        JCheckBox chkAC = new JCheckBox("Klima"); chkAC.setForeground(TEXT_PRIMARY); chkAC.setOpaque(false);
        JCheckBox chkBal = new JCheckBox("Balkon"); chkBal.setForeground(TEXT_PRIMARY); chkBal.setOpaque(false);
        JTextField tfPrice = createDarkField(15);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; form.add(darkLabel("Oda No:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfNo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(darkLabel("Tip:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(cbType, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; form.add(darkLabel("Ozellikler:"), gbc);
        JPanel chkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); chkRow.setOpaque(false);
        chkRow.add(chkAC); chkRow.add(chkBal);
        gbc.gridx = 1; gbc.weightx = 1; form.add(chkRow, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; form.add(darkLabel("Fiyat (TL):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfPrice, gbc);

        JButton btnSave = createModernButton("Kaydet", ACCENT_GREEN);
        gbc.gridx = 1; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                int no = Integer.parseInt(tfNo.getText().trim());
                double price = Double.parseDouble(tfPrice.getText().trim());
                roomData.addRoom(no, (String)cbType.getSelectedItem(), chkAC.isSelected(), chkBal.isSelected(), price);
                refreshAll();
                dialog.dispose();
            } catch (NumberFormatException ex) { showError("Sayi formati hatali!"); }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }

    // ===================== REZERVASYON PANELI =====================
    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Sol: Rezervasyon ekleme
        JPanel leftCard = createDarkCard("Yeni Rezervasyon");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> cbCustomer = createDarkCombo(new String[]{});
        JComboBox<String> cbRoom = createDarkCombo(new String[]{});
        JTextField tfCheckIn = createDarkField(12);
        tfCheckIn.setToolTipText("GG.AA.YYYY");
        JTextField tfCheckOut = createDarkField(12);
        tfCheckOut.setToolTipText("GG.AA.YYYY");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; form.add(darkLabel("Musteri:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.gridwidth = 2; form.add(cbCustomer, gbc); gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(darkLabel("Giris Tarihi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfCheckIn, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; form.add(darkLabel("Cikis Tarihi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfCheckOut, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; form.add(darkLabel("Oda:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.gridwidth = 2; form.add(cbRoom, gbc); gbc.gridwidth = 1;

        JButton btnFind = createModernButton("Bos Odalari Goster", ACCENT_BLUE);
        JButton btnReserve = createModernButton("Rezervasyon Yap", ACCENT_GREEN);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnFind);
        btnRow.add(btnReserve);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        form.add(btnRow, gbc);

        leftCard.add(form, BorderLayout.CENTER);

        // Sag: Tarih araligi arama
        JPanel rightCard = createDarkCard("Tarih Araligi Arama");
        JPanel searchForm = new JPanel(new GridBagLayout());
        searchForm.setOpaque(false);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(8, 8, 8, 8);
        g2.fill = GridBagConstraints.HORIZONTAL;

        JTextField tfFrom = createDarkField(12);
        JTextField tfTo = createDarkField(12);

        g2.gridx = 0; g2.gridy = 0; g2.weightx = 0; searchForm.add(darkLabel("Baslangic:"), g2);
        g2.gridx = 1; g2.weightx = 1; searchForm.add(tfFrom, g2);
        g2.gridx = 0; g2.gridy = 1; g2.weightx = 0; searchForm.add(darkLabel("Bitis:"), g2);
        g2.gridx = 1; g2.weightx = 1; searchForm.add(tfTo, g2);

        JButton btnSearch = createModernButton("Bos Odalari Ara", ACCENT_BLUE);
        JButton btnMostFree = createModernButton("En Cok Bos Oda", ACCENT_ORANGE);
        JPanel sBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sBtnRow.setOpaque(false);
        sBtnRow.add(btnSearch);
        sBtnRow.add(btnMostFree);
        g2.gridx = 0; g2.gridy = 2; g2.gridwidth = 2; searchForm.add(sBtnRow, g2);

        rightCard.add(searchForm, BorderLayout.NORTH);

        // Arama sonuclari tablosu
        String[] sCols = {"Oda No", "Kat", "Tip", "Klima", "Balkon", "Fiyat", "Bos Gun"};
        searchResultModel = new DefaultTableModel(sCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable sTable = createDarkTable(searchResultModel);
        JScrollPane sScroll = new JScrollPane(sTable);
        sScroll.setBorder(BorderFactory.createEmptyBorder());
        sScroll.getViewport().setBackground(BG_CARD);
        rightCard.add(sScroll, BorderLayout.CENTER);

        // Ustuste yerlestir
        JPanel topRow = new JPanel(new GridLayout(1, 2, 15, 0));
        topRow.setOpaque(false);
        topRow.add(leftCard);
        topRow.add(rightCard);

        // Musteri ve oda combolarini doldur
        Runnable fillCustomers = () -> {
            cbCustomer.removeAllItems();
            for (int i = 0; i < CustomerData.Customer_id; i++) {
                cbCustomer.addItem((i + 1) + " - " + CustomerData.customer[i].getName() + " " + CustomerData.customer[i].getSurname());
            }
        };
        fillCustomers.run();

        btnFind.addActionListener(e -> {
            try {
                LocalDate ci = LocalDate.parse(tfCheckIn.getText().trim(), DATE_FMT);
                LocalDate co = LocalDate.parse(tfCheckOut.getText().trim(), DATE_FMT);
                if (!co.isAfter(ci)) { showError("Cikis tarihi giristen sonra olmali!"); return; }
                cbRoom.removeAllItems();
                List<Rooms> avail = RoomData.getAvailableRooms(ci, co);
                if (avail.isEmpty()) { showError("Bu tarih araliginda bos oda yok!"); return; }
                for (Rooms rm : avail) {
                    cbRoom.addItem("Oda " + rm.getRoomNumber() + " (" + rm.getType() + " - " + rm.getPrice() + " TL)");
                }
            } catch (DateTimeParseException ex) { showError("Tarih formati: GG.AA.YYYY"); }
        });

        btnReserve.addActionListener(e -> {
            try {
                if (cbCustomer.getSelectedItem() == null || cbRoom.getSelectedItem() == null) {
                    showError("Musteri ve oda secin! Once 'Bos Odalari Goster' tiklayin."); return;
                }
                LocalDate ci = LocalDate.parse(tfCheckIn.getText().trim(), DATE_FMT);
                LocalDate co = LocalDate.parse(tfCheckOut.getText().trim(), DATE_FMT);
                int custIdx = Integer.parseInt(((String)cbCustomer.getSelectedItem()).split(" - ")[0]) - 1;
                String roomStr = ((String)cbRoom.getSelectedItem()).replace("Oda ", "");
                int roomNo = Integer.parseInt(roomStr.split(" ")[0]);
                int roomIdx = RoomData.findRoomByNumber(roomNo);
                if (roomIdx >= 0 && RoomData.room[roomIdx].addBooking(custIdx, ci, co)) {
                    showSuccess("Rezervasyon basarili! Oda " + roomNo + " - " +
                            ci.format(DATE_FMT) + " / " + co.format(DATE_FMT));
                    refreshAll();
                } else {
                    showError("Rezervasyon yapilamadi! Oda bu tarihte dolu.");
                }
            } catch (Exception ex) { showError("Bilgileri kontrol edin! Tarih: GG.AA.YYYY"); }
        });

        btnSearch.addActionListener(e -> {
            try {
                LocalDate from = LocalDate.parse(tfFrom.getText().trim(), DATE_FMT);
                LocalDate to = LocalDate.parse(tfTo.getText().trim(), DATE_FMT);
                if (!to.isAfter(from)) { showError("Bitis baslangictan sonra olmali!"); return; }
                searchResultModel.setRowCount(0);
                List<Rooms> avail = RoomData.getAvailableRooms(from, to);
                long totalDays = ChronoUnit.DAYS.between(from, to);
                for (Rooms rm : avail) {
                    searchResultModel.addRow(new Object[]{
                        rm.getRoomNumber(), rm.getFloor(), rm.getType(), rm.getAC(), rm.getB(),
                        String.format("%.2f TL", rm.getPrice()), totalDays
                    });
                }
                if (avail.isEmpty()) showError("Bu aralikta bos oda yok!");
            } catch (DateTimeParseException ex) { showError("Tarih formati: GG.AA.YYYY"); }
        });

        btnMostFree.addActionListener(e -> {
            try {
                LocalDate from = LocalDate.parse(tfFrom.getText().trim(), DATE_FMT);
                LocalDate to = LocalDate.parse(tfTo.getText().trim(), DATE_FMT);
                if (!to.isAfter(from)) { showError("Bitis baslangictan sonra olmali!"); return; }
                searchResultModel.setRowCount(0);
                // Tum odalari bos gun sayisina gore sirala
                long totalDays = ChronoUnit.DAYS.between(from, to);
                int[][] roomFree = new int[RoomData.Room_id][2]; // [idx, freeDays]
                for (int i = 0; i < RoomData.Room_id; i++) {
                    roomFree[i][0] = i;
                    roomFree[i][1] = RoomData.room[i].getFreeDays(from, to);
                }
                java.util.Arrays.sort(roomFree, (a, b) -> b[1] - a[1]);
                for (int[] rf : roomFree) {
                    Rooms rm = RoomData.room[rf[0]];
                    searchResultModel.addRow(new Object[]{
                        rm.getRoomNumber(), rm.getFloor(), rm.getType(), rm.getAC(), rm.getB(),
                        String.format("%.2f TL", rm.getPrice()), rf[1] + "/" + totalDays
                    });
                }
            } catch (DateTimeParseException ex) { showError("Tarih formati: GG.AA.YYYY"); }
        });

        panel.add(topRow, BorderLayout.CENTER);
        return panel;
    }

    // ===================== MUSTERI PANELI =====================
    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel formCard = createDarkCard("Yeni Musteri Ekle");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField tfName = createDarkField(15);
        JTextField tfSurname = createDarkField(15);
        JComboBox<String> cbGender = createDarkCombo(new String[]{"E", "K"});
        JTextField tfBirth = createDarkField(15);
        JTextField tfAddress = createDarkField(15);
        JTextField tfDistrict = createDarkField(15);
        JTextField tfCity = createDarkField(15);
        JTextField tfPhone = createDarkField(15);

        int row = 0;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Ad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Soyad:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfSurname, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Cinsiyet:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(cbGender, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Dogum:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfBirth, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Adres:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfAddress, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Ilce:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfDistrict, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Sehir:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfCity, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Telefon:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfPhone, gbc);

        JButton btnAdd = createModernButton("Musteri Ekle", ACCENT_GREEN);
        row++;
        gbc.gridy = row; gbc.gridx = 3; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        form.add(btnAdd, gbc);

        formCard.add(form, BorderLayout.CENTER);

        // Arama
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchRow.setOpaque(false);
        JTextField tfSearch = createDarkField(20);
        JButton btnSearch = createModernButton("Ara", ACCENT_BLUE);
        JButton btnAll = createModernButton("Tumunu Goster", new Color(100, 100, 130));
        searchRow.add(darkLabel("Ara:"));
        searchRow.add(tfSearch);
        searchRow.add(btnSearch);
        searchRow.add(btnAll);

        // Tablo
        String[] cols = {"No", "Ad", "Soyad", "Cinsiyet", "Dogum", "Adres", "Sehir", "Telefon"};
        customerTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createDarkTable(customerTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = createDarkCard("Musteri Listesi");
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.add(formCard);
        topPanel.add(searchRow);

        btnAdd.addActionListener(e -> {
            String name = tfName.getText().trim();
            String surname = tfSurname.getText().trim();
            if (name.isEmpty() || surname.isEmpty()) { showError("Ad ve soyad bos olamaz!"); return; }
            Customers c = new Customers(name, surname, tfAddress.getText().trim(),
                    tfPhone.getText().trim(), (String) cbGender.getSelectedItem(),
                    tfBirth.getText().trim(), tfDistrict.getText().trim(), tfCity.getText().trim());
            customerData.addCustomer(c, new PhoneDetails(tfPhone.getText().trim()));
            refreshCustomerTable(null);
            tfName.setText(""); tfSurname.setText(""); tfBirth.setText("");
            tfAddress.setText(""); tfDistrict.setText(""); tfCity.setText(""); tfPhone.setText("");
        });

        btnSearch.addActionListener(e -> {
            String p = tfSearch.getText().trim();
            refreshCustomerTable(p.isEmpty() ? null : p.replaceAll(" ", "").toUpperCase());
        });
        btnAll.addActionListener(e -> { tfSearch.setText(""); refreshCustomerTable(null); });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ===================== PERSONEL PANELI =====================
    private JPanel createStaffPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel formCard = createDarkCard("Yeni Personel Ekle");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField tfName = createDarkField(15);
        JTextField tfSurname = createDarkField(15);
        JComboBox<String> cbGender = createDarkCombo(new String[]{"E", "K"});
        JTextField tfBirth = createDarkField(15);
        JTextField tfAddress = createDarkField(15);
        JTextField tfDistrict = createDarkField(15);
        JTextField tfCity = createDarkField(15);
        JTextField tfPhone = createDarkField(15);
        JComboBox<String> cbTask = createDarkCombo(new String[]{"administrator", "receptionist", "housekeeper"});
        JTextField tfSalary = createDarkField(15);

        int row = 0;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Ad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Soyad:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfSurname, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Cinsiyet:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(cbGender, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Dogum:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfBirth, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Adres:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfAddress, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Ilce:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfDistrict, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Sehir:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(tfCity, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Telefon:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfPhone, gbc);

        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0; form.add(darkLabel("Gorev:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; form.add(cbTask, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(darkLabel("Maas:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; form.add(tfSalary, gbc);

        JButton btnAdd = createModernButton("Ekle", ACCENT_GREEN);
        JButton btnDel = createModernButton("Secili Sil", ACCENT_RED);
        JPanel btnRow2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow2.setOpaque(false);
        btnRow2.add(btnDel);
        btnRow2.add(btnAdd);
        row++;
        gbc.gridy = row; gbc.gridx = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(btnRow2, gbc);

        formCard.add(form, BorderLayout.CENTER);

        String[] cols = {"No", "Ad", "Soyad", "Cinsiyet", "Dogum", "Gorev", "Maas (TL)"};
        staffTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createDarkTable(staffTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = createDarkCard("Personel Listesi");
        tableCard.add(scroll, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            String name = tfName.getText().trim();
            String surname = tfSurname.getText().trim();
            if (name.isEmpty() || surname.isEmpty()) { showError("Ad ve soyad bos olamaz!"); return; }
            try {
                double salary = Double.parseDouble(tfSalary.getText().trim());
                Staff emp = new Staff(name, surname, tfAddress.getText().trim(),
                        tfPhone.getText().trim(), (String) cbGender.getSelectedItem(),
                        tfBirth.getText().trim(), tfCity.getText().trim(),
                        tfDistrict.getText().trim(), (String) cbTask.getSelectedItem(), salary);
                staffData.addEmployee(emp);
                refreshStaffTable();
                tfName.setText(""); tfSurname.setText(""); tfBirth.setText("");
                tfAddress.setText(""); tfDistrict.setText(""); tfCity.setText("");
                tfPhone.setText(""); tfSalary.setText("");
            } catch (NumberFormatException ex) { showError("Maas sayi olmalidir!"); }
        });

        btnDel.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { showError("Tablodan personel secin!"); return; }
            int no = (int) staffTableModel.getValueAt(r, 0);
            if (JOptionPane.showConfirmDialog(this, "Personel #" + no + " silinsin mi?", "Onay",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                staffData.deleteEmployee(no);
                refreshStaffTable();
            }
        });

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    // ===================== DARK THEME UI HELPERS =====================

    private JPanel createDarkCard(String title) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(TEXT_PRIMARY);
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        titleLbl.setForeground(TEXT_MUTED);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(titleLbl);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JLabel createStatValue(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 26));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JLabel darkLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private JTextField createDarkField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setMinimumSize(new Dimension(120, 32));
        tf.setPreferredSize(new Dimension(180, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return tf;
    }

    private JComboBox<String> createDarkCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setPreferredSize(new Dimension(180, 32));
        return cb;
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btn.addMouseListener(new MouseAdapter() {
            Color base = bgColor;
            public void mouseEntered(MouseEvent e) { btn.setBackground(base.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(base); }
        });
        return btn;
    }

    private JTable createDarkTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(ACCENT_BLUE.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(BG_SURFACE);
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) {
                    setBackground(r % 2 == 0 ? BG_CARD : BG_SURFACE);
                    setForeground(TEXT_PRIMARY);
                }
                if (val != null) {
                    String v = val.toString();
                    if (v.equals("DOLU") || v.equals("Aktif")) { setForeground(ACCENT_RED); setFont(getFont().deriveFont(Font.BOLD)); }
                    else if (v.equals("BOS") || v.equals("Tamamlandi")) { setForeground(ACCENT_GREEN); setFont(getFont().deriveFont(Font.BOLD)); }
                    else if (v.equals("Yaklasan")) { setForeground(ACCENT_ORANGE); setFont(getFont().deriveFont(Font.BOLD)); }
                }
                return comp;
            }
        });
        return table;
    }

    // ===================== REFRESH =====================

    private void refreshAll() {
        refreshFloorView();
        refreshCustomerTable(null);
        refreshStaffTable();
    }

    private void refreshCustomerTable(String pattern) {
        if (customerTableModel == null) return;
        customerTableModel.setRowCount(0);
        for (int i = 0; i < CustomerData.Customer_id; i++) {
            if (pattern != null) {
                String fullname = CustomerData.customer[i].getName().toUpperCase() + CustomerData.customer[i].getSurname().toUpperCase();
                boolean match = false;
                if (pattern.contains("*")) {
                    String pre = pattern.substring(0, pattern.indexOf("*"));
                    String after = pattern.substring(pattern.indexOf("*") + 1);
                    match = fullname.startsWith(pre) && fullname.endsWith(after);
                } else if (pattern.contains("?")) {
                    if (pattern.length() == fullname.length()) {
                        match = true;
                        for (int j = 0; j < pattern.length(); j++) {
                            if (pattern.charAt(j) != '?' && pattern.charAt(j) != fullname.charAt(j)) { match = false; break; }
                        }
                    }
                } else {
                    match = fullname.contains(pattern);
                }
                if (!match) continue;
            }
            customerTableModel.addRow(new Object[]{
                i + 1, CustomerData.customer[i].getName(), CustomerData.customer[i].getSurname(),
                CustomerData.customer[i].getGender(), CustomerData.customer[i].getBirthdate(),
                CustomerData.customer[i].getAdress(), CustomerData.customer[i].getCity(),
                CustomerData.customer[i].getPhone()
            });
        }
    }

    private void refreshStaffTable() {
        if (staffTableModel == null) return;
        staffTableModel.setRowCount(0);
        for (int i = 0; i < StaffData.getEmployeeCount(); i++) {
            Staff emp = StaffData.getEmployee(i);
            if (emp != null && emp.getName() != null) {
                staffTableModel.addRow(new Object[]{
                    i + 1, emp.getName(), emp.getSurname(), emp.getGender(),
                    emp.getBirthdate(), emp.getTask(), String.format("%.2f", emp.getSalary())
                });
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Basarili", JOptionPane.INFORMATION_MESSAGE);
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new HotelGUI().setVisible(true));
    }
}
