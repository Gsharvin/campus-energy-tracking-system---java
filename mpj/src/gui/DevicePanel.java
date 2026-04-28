package gui;

import services.EnergyService;
import utils.EnergyCalculator;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Device management panel: view all devices, add/edit/delete, log energy consumption.
 */
public class DevicePanel extends JPanel {

    private final EnergyService service;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    private static final String[] COLS =
        {"ID", "Name", "Type", "Location", "Watt Rating", "Info / Subtype", "Status"};

    public DevicePanel(EnergyService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    // ==================== HEADER ====================

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UITheme.BG_SECONDARY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE.darker());
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 64));
        p.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel title = new JLabel("\uD83D\uDD0C  Device Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        countLabel = new JLabel("0 devices");
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.ACCENT_CYAN);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        right.setOpaque(false);

        JButton addBtn = createBtn("+ Add Device", UITheme.ACCENT_CYAN);
        addBtn.addActionListener(e -> showAddDialog());

        JButton logBtn = createBtn("Log Energy", UITheme.ACCENT_GREEN);
        logBtn.addActionListener(e -> showLogEnergyDialog());

        right.add(countLabel);
        right.add(logBtn);
        right.add(addBtn);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ==================== TABLE ====================

    private JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable();

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SUBTLE));
        sp.getViewport().setBackground(UITheme.BG_CARD);
        sp.setBackground(UITheme.BG_CARD);
        return sp;
    }

    private void styleTable() {
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(UITheme.BORDER_SUBTLE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0, 212, 255, 40));
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader h = table.getTableHeader();
        h.setBackground(new Color(10, 18, 38));
        h.setForeground(UITheme.TEXT_SECONDARY);
        h.setFont(UITheme.FONT_LABEL);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SUBTLE));
        h.setReorderingAllowed(false);

        // Column widths
        int[] widths = {45, 200, 100, 160, 90, 160, 70};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        table.setDefaultRenderer(Object.class, new DeviceCellRenderer());
    }

    // ==================== TOOLBAR ====================

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UITheme.BG_SECONDARY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        bar.setOpaque(false);

        JButton editBtn   = createBtn("Edit",   UITheme.ACCENT_BLUE);
        JButton deleteBtn = createBtn("Delete", UITheme.ACCENT_RED);
        JButton refreshBtn= createBtn("Refresh",UITheme.TEXT_SECONDARY);

        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> refresh());

        bar.add(editBtn);
        bar.add(deleteBtn);
        bar.add(refreshBtn);
        return bar;
    }

    // ==================== DIALOGS ====================

    private void showAddDialog() {
        JDialog dialog = createDialog("Add New Device");

        JTextField nameField     = styledField("e.g. Computer Lab - Row A");
        JComboBox<String> typeBox= styledCombo("ELECTRICAL", "HVAC", "LIGHTING");
        JTextField locField      = styledField("e.g. Block A - Lab 101");
        JTextField wattField     = styledField("e.g. 3200");
        JTextField infoField     = styledField("e.g. Desktop Computer / 2 Ton AC / LED x40");
        JTextField dateField     = styledField("yyyy-MM-dd");

        Object[][] rows = {
            {"Device Name *",  nameField},
            {"Device Type *",  typeBox},
            {"Location *",     locField},
            {"Watt Rating *",  wattField},
            {"Extra Info",     infoField},
            {"Installed Date", dateField}
        };

        JPanel form = buildForm(rows);

        JButton saveBtn = createBtn("Add Device", UITheme.ACCENT_CYAN);
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String type = (String) typeBox.getSelectedItem();
                String loc  = locField.getText().trim();
                double w    = Double.parseDouble(wattField.getText().trim());
                String info = infoField.getText().trim();
                String date = dateField.getText().trim().isEmpty() ? "2024-01-01" : dateField.getText().trim();
                if (name.isEmpty() || loc.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Name and Location are required."); return; }
                int id = service.addDevice(name, type, loc, w, info, date);
                if (id > 0) { refresh(); dialog.dispose(); showSuccess("Device added successfully! ID: " + id); }
                else        { JOptionPane.showMessageDialog(dialog, "Failed to add device."); }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid watt rating.");
            }
        });

        showDialog(dialog, form, saveBtn);
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a device to edit."); return; }

        int    id   = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String name = tableModel.getValueAt(row, 1).toString();
        String loc  = tableModel.getValueAt(row, 3).toString();
        double w    = Double.parseDouble(tableModel.getValueAt(row, 4).toString().replace("W","").trim());
        String info = tableModel.getValueAt(row, 5).toString();

        JDialog dialog   = createDialog("Edit Device — ID " + id);
        JTextField nameF = styledField(name);  nameF.setText(name);
        JTextField locF  = styledField(loc);   locF.setText(loc);
        JTextField wattF = styledField(""+w);  wattF.setText(String.valueOf(w));
        JTextField infoF = styledField(info);  infoF.setText(info);

        Object[][] rows = {{"Device Name *", nameF}, {"Location *", locF},
                           {"Watt Rating *", wattF}, {"Extra Info",  infoF}};
        JPanel form = buildForm(rows);

        JButton saveBtn = createBtn("Save Changes", UITheme.ACCENT_BLUE);
        saveBtn.addActionListener(e -> {
            try {
                double watts = Double.parseDouble(wattF.getText().trim());
                boolean ok = service.updateDevice(id, nameF.getText().trim(),
                                                  locF.getText().trim(), watts, infoF.getText().trim());
                if (ok) { refresh(); dialog.dispose(); showSuccess("Device updated!"); }
                else    { JOptionPane.showMessageDialog(dialog, "Update failed."); }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dialog, "Invalid watts."); }
        });
        showDialog(dialog, form, saveBtn);
    }

    private void showLogEnergyDialog() {
        List<String[]> devices = service.getAllDevices();
        if (devices.isEmpty()) { JOptionPane.showMessageDialog(this, "No devices registered yet."); return; }

        JDialog dialog = createDialog("Log Energy Consumption");

        // Device picker
        String[] deviceNames = devices.stream().map(d -> "[" + d[0] + "] " + d[1]).toArray(String[]::new);
        JComboBox<String> deviceBox = styledCombo(deviceNames);
        JTextField hoursField = styledField("e.g. 8.5");
        JTextField notesField = styledField("Optional notes...");

        // Live preview label
        JLabel previewLabel = new JLabel("  Select a device and enter hours to preview");
        previewLabel.setFont(UITheme.FONT_BODY);
        previewLabel.setForeground(UITheme.ACCENT_CYAN);
        previewLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        ActionListener update = ae -> {
            int idx = deviceBox.getSelectedIndex();
            if (idx < 0 || idx >= devices.size()) return;
            try {
                double h = Double.parseDouble(hoursField.getText().trim());
                double w = Double.parseDouble(devices.get(idx)[4]);
                double kwh = EnergyCalculator.calculateKWh(w, h);
                previewLabel.setText(String.format("  Preview: %.3f kWh  |  INR %.2f  |  Level: %s",
                    kwh, EnergyCalculator.calculateCost(kwh), EnergyCalculator.getLevel(kwh)));
                previewLabel.setForeground(UITheme.getLevelColor(EnergyCalculator.getLevel(kwh)));
            } catch (Exception ignored) {}
        };
        deviceBox.addActionListener(update);
        hoursField.addActionListener(update);
        ((JTextField)hoursField).getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e){ update.actionPerformed(null); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update.actionPerformed(null); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update.actionPerformed(null); }
        });

        JPanel extraPanel = new JPanel(new BorderLayout());
        extraPanel.setOpaque(false);
        extraPanel.add(previewLabel, BorderLayout.CENTER);

        Object[][] rows = {{"Select Device *", deviceBox}, {"Hours Used *", hoursField},
                           {"Notes", notesField}, {"", extraPanel}};
        JPanel form = buildForm(rows);

        JButton logBtn = createBtn("Log Energy", UITheme.ACCENT_GREEN);
        logBtn.addActionListener(e -> {
            int idx = deviceBox.getSelectedIndex();
            if (idx < 0 || idx >= devices.size()) return;
            try {
                double h = Double.parseDouble(hoursField.getText().trim());
                String[] d = devices.get(idx);
                int id = Integer.parseInt(d[0]);
                double w = Double.parseDouble(d[4]);
                boolean ok = service.logEnergy(id, d[1], d[2], w, h, notesField.getText().trim());
                if (ok) { refresh(); dialog.dispose(); showSuccess("Energy logged successfully!"); }
                else    { JOptionPane.showMessageDialog(dialog, "Logging failed."); }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dialog, "Invalid hours value."); }
        });
        showDialog(dialog, form, logBtn);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a device to delete."); return; }
        int id   = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String n = tableModel.getValueAt(row, 1).toString();
        int opt  = JOptionPane.showConfirmDialog(this,
            "Delete device '" + n + "' (ID: " + id + ")?\nAll energy records will also be removed.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            if (service.deleteDevice(id)) { refresh(); showSuccess("Device deleted."); }
            else JOptionPane.showMessageDialog(this, "Delete failed.");
        }
    }

    // ==================== REFRESH ====================

    public void refresh() {
        tableModel.setRowCount(0);
        List<String[]> devices = service.getAllDevices();
        countLabel.setText(devices.size() + " device" + (devices.size() != 1 ? "s" : ""));
        for (String[] d : devices) {
            tableModel.addRow(new Object[]{
                safe(d,0), safe(d,1), safe(d,2), safe(d,3),
                safe(d,4) + " W", safe(d,5),
                "1".equals(safe(d,6)) ? "Active" : "Inactive"
            });
        }
    }

    // ==================== UI HELPERS ====================

    private JDialog createDialog(String title) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.getContentPane().setBackground(UITheme.BG_SECONDARY);
        d.setSize(480, 460);
        d.setLocationRelativeTo(this);
        d.setResizable(false);
        return d;
    }

    private void showDialog(JDialog dialog, JPanel form, JButton actionBtn) {
        JPanel cancelWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        cancelWrapper.setOpaque(false);
        JButton cancelBtn = createBtn("Cancel", UITheme.TEXT_SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        cancelWrapper.add(cancelBtn);
        cancelWrapper.add(actionBtn);

        JPanel main = new JPanel(new BorderLayout(0, 8));
        main.setBackground(UITheme.BG_SECONDARY);
        main.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        main.add(form, BorderLayout.CENTER);
        main.add(cancelWrapper, BorderLayout.SOUTH);

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }

    private JPanel buildForm(Object[][] rows) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(5, 0, 5, 8);
        for (int i = 0; i < rows.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0.3;
            JLabel lbl = new JLabel(rows[i][0].toString());
            lbl.setFont(UITheme.FONT_LABEL);
            lbl.setForeground(UITheme.TEXT_SECONDARY);
            form.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.7;
            form.add((Component) rows[i][1], gc);
        }
        return form;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField(placeholder);
        f.setFont(UITheme.FONT_BODY);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setBackground(UITheme.BG_CARD);
        f.setCaretColor(UITheme.ACCENT_CYAN);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        f.setText("");
        return f;
    }

    @SafeVarargs
    private final <T> JComboBox<T> styledCombo(T... items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(UITheme.FONT_BODY);
        box.setForeground(UITheme.TEXT_PRIMARY);
        box.setBackground(UITheme.BG_CARD);
        box.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
        return box;
    }

    private JButton createBtn(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_LABEL);
        btn.setForeground(accent);
        btn.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1, true),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private String safe(String[] arr, int idx) {
        return (arr != null && idx < arr.length && arr[idx] != null) ? arr[idx] : "";
    }

    // ==================== CUSTOM RENDERER ====================

    static class DeviceCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            setBackground(isSelected ? new Color(0, 212, 255, 40) : (row % 2 == 0 ? UITheme.BG_CARD : new Color(16, 26, 50)));
            setForeground(UITheme.TEXT_PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setFont(UITheme.FONT_BODY);

            if (col == 2 && value != null) { // Type column — colored badge
                String type = value.toString();
                setForeground(UITheme.getTypeColor(type));
                setFont(UITheme.FONT_LABEL);
            }
            if (col == 6 && value != null) { // Status
                setForeground("Active".equals(value.toString()) ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);
                setFont(UITheme.FONT_LABEL);
            }
            return this;
        }
    }
}
