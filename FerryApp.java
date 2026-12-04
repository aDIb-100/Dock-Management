import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.IOException;

public class FerryApp extends JFrame {
    // ----- colors used everywhere -----
    private static final Color BLUE  = new Color(21, 71, 128);
    private static final Color GREEN = new Color(46, 125, 50);
    private static final Color RED   = new Color(198, 40, 40);
    private static final Color ORANGE = new Color(239, 108, 0);
    private static final Color BG    = new Color(240, 244, 248);

    private Ferry ferry = new Ferry(40000);      // 40 ton limit
    private Authority authority = new Authority();

    private String[] types = {"Motorcycle", "CNG Auto-rickshaw", "Private Car",
                              "Microbus", "Pickup", "Bus", "Truck"};
    private JComboBox<String> typeBox = new JComboBox<>(types);
    private JTextField plateField = new JTextField(12);
    private JTextField driverField = new JTextField(12);
    private JCheckBox licenseBox = new JCheckBox("Driver has a valid license", true);
    private JLabel previewLabel = new JLabel();

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Type", "Plate", "Driver", "Weight (kg)", "Toll (Tk)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private JTable table = new JTable(tableModel);

    private JLabel messageLabel = new JLabel("Ready. Add the first vehicle.");
    private JLabel vehiclesValue = new JLabel("0");
    private JLabel loadValue = new JLabel("0 kg");
    private JLabel tollValue = new JLabel("0 Tk");
    private JProgressBar loadBar = new JProgressBar(0, 100);

    public FerryApp() {
        setTitle("Ferry Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 12, 0, 12));
        center.add(buildFormPanel(), BorderLayout.WEST);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        typeBox.addActionListener(e -> updatePreview());
        updatePreview();
        updateStatus();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // ---------- UI building ----------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("Ferry Management System");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel sub = new JLabel("Weight limit: " + String.format("%,.0f", ferry.getMaxWeight()) + " kg");
        sub.setForeground(new Color(200, 220, 240));

        header.add(title, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(card("Vehicle at the ghat"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.weightx = 1;

        int row = 0;
        g.gridy = row++; form.add(new JLabel("Vehicle type"), g);
        g.gridy = row++; form.add(typeBox, g);
        previewLabel.setForeground(Color.GRAY);
        g.gridy = row++; form.add(previewLabel, g);
        g.gridy = row++; form.add(new JLabel("Plate number"), g);
        g.gridy = row++; form.add(plateField, g);
        g.gridy = row++; form.add(new JLabel("Driver name"), g);
        g.gridy = row++; form.add(driverField, g);
        licenseBox.setOpaque(false);
        g.gridy = row++; form.add(licenseBox, g);

        JButton boardBtn = makeButton("Check & Board", GREEN);
        boardBtn.addActionListener(e -> boardVehicle());
        g.gridy = row++; g.insets = new Insets(12, 5, 5, 5);
        form.add(boardBtn, g);

        getRootPane().setDefaultButton(boardBtn);   // Enter key = Check & Board
        return form;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(card("Vehicles on the ferry"));

        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);                 // click a header to sort
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);                 // white background even when empty
        table.getColumnModel().getColumn(0).setPreferredWidth(150);   // wider Type column
        table.setSelectionBackground(new Color(187, 222, 251));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader head = table.getTableHeader();
        head.setBackground(BLUE);
        head.setForeground(Color.WHITE);
        head.setFont(head.getFont().deriveFont(Font.BOLD));

        // striped rows, numbers aligned to the right
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, focus, r, c);
                setHorizontalAlignment(c >= 3 ? RIGHT : LEFT);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(520, 280));
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new GridLayout(4, 1, 6, 6));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(0, 12, 12, 12));

        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.BOLD));

        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("Vehicles", vehiclesValue));
        stats.add(statCard("Total load", loadValue));
        stats.add(statCard("Toll collected", tollValue));

        loadBar.setStringPainted(true);

        JButton removeBtn = makeButton("Remove Selected", RED);
        JButton endBtn = makeButton("End Trip & Save", BLUE);
        JButton historyBtn = makeButton("View History", new Color(96, 125, 139));
        removeBtn.addActionListener(e -> removeSelected());
        endBtn.addActionListener(e -> endTrip());
        historyBtn.addActionListener(e -> showHistory());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(removeBtn);
        buttons.add(endBtn);
        buttons.add(historyBtn);

        bottom.add(messageLabel);
        bottom.add(stats);
        bottom.add(loadBar);
        bottom.add(buttons);
        return bottom;
    }

    // small helpers for styling
    private Border card(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(200, 210, 220)), title),
                new EmptyBorder(6, 6, 6, 6));
    }

    private JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    private JPanel statCard(String name, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 220)),
                new EmptyBorder(6, 10, 6, 10)));
        JLabel n = new JLabel(name);
        n.setForeground(Color.GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 18f));
        value.setForeground(BLUE);
        p.add(n);
        p.add(value);
        return p;
    }

    // ---------- actions ----------
    private Vehicle makeVehicle(String type, String plate, String driver, boolean ok) {
        switch (type) {
            case "Motorcycle":        return new Motorcycle(plate, driver, ok);
            case "CNG Auto-rickshaw": return new CNG(plate, driver, ok);
            case "Private Car":       return new Car(plate, driver, ok);
            case "Microbus":          return new Microbus(plate, driver, ok);
            case "Pickup":            return new Pickup(plate, driver, ok);
            case "Bus":               return new Bus(plate, driver, ok);
            default:                  return new Truck(plate, driver, ok);
        }
    }

    private void boardVehicle() {
        String plate = plateField.getText().trim();
        String driver = driverField.getText().trim();
        if (plate.isEmpty() || driver.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter plate number and driver name.");
            return;
        }
        Vehicle v = makeVehicle((String) typeBox.getSelectedItem(), plate, driver,
                                licenseBox.isSelected());
        String result = authority.board(v, ferry);
        showMessage(result, result.startsWith("BOARDED"));

        plateField.setText("");
        driverField.setText("");
        plateField.requestFocusInWindow();
        refreshTable();
        updateStatus();
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle in the table first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);   // needed because the table can be sorted
        Vehicle v = ferry.getVehicles().get(modelRow);
        ferry.remove(v);
        showMessage("REMOVED: " + v.getType() + " " + v.getPlate(), true);
        refreshTable();
        updateStatus();
    }

    private void endTrip() {
        if (ferry.getVehicleCount() == 0) {
            JOptionPane.showMessageDialog(this, "No vehicles on the ferry. Nothing to save.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Save this trip and start a new one?", "End trip",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            TripHistory.save(ferry);
            ferry.reset();
            showMessage("Trip saved to trips.txt. New trip started.", true);
            refreshTable();
            updateStatus();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the trip: " + e.getMessage());
        }
    }

    private void showHistory() {
        JTextArea area = new JTextArea(TripHistory.read(), 18, 50);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Trip History", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- helpers ----------
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : ferry.getVehicles()) {
            tableModel.addRow(new Object[]{v.getType(), v.getPlate(), v.getDriver(),
                                           (int) v.getWeight(), v.getToll()});
        }
    }

    private void showMessage(String text, boolean good) {
        messageLabel.setText(text);
        messageLabel.setForeground(good ? GREEN : RED);
    }

    // shows the weight and toll of the selected type before boarding
    private void updatePreview() {
        Vehicle sample = makeVehicle((String) typeBox.getSelectedItem(), "", "", true);
        previewLabel.setText("Weight " + (int) sample.getWeight() + " kg  |  Toll "
                + sample.getToll() + " Tk");
    }

    private void updateStatus() {
        int percent = (int) (ferry.getCurrentWeight() * 100 / ferry.getMaxWeight());
        loadBar.setValue(percent);
        loadBar.setString(percent + "% full");
        if (percent >= 90)      loadBar.setForeground(RED);
        else if (percent >= 70) loadBar.setForeground(ORANGE);
        else                    loadBar.setForeground(GREEN);

        vehiclesValue.setText(String.valueOf(ferry.getVehicleCount()));
        loadValue.setText(String.format("%,.0f / %,.0f kg",
                ferry.getCurrentWeight(), ferry.getMaxWeight()));
        tollValue.setText(ferry.getTotalToll() + " Tk");
    }
}
