package gui;

import services.EnergyService;
import utils.EnergyCalculator;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * Dashboard panel: stat cards, bar chart, and recent records table.
 */
public class DashboardPanel extends JPanel {

    private final EnergyService service;

    private JLabel totalDevicesVal, todayEnergyVal, todayCostVal, alertsVal;
    private BarChartPanel barChart;
    private JTable recentTable;
    private DefaultTableModel recentModel;
    private JLabel statusLabel;

    public DashboardPanel(EnergyService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // Page header
        JPanel pageHeader = buildPageHeader();
        add(pageHeader, BorderLayout.NORTH);

        // Scrollable body
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BorderLayout(0, 16));
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        body.add(buildStatCards(), BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridLayout(1, 2, 16, 0));
        middle.setOpaque(false);
        barChart = new BarChartPanel(service);
        middle.add(barChart);
        middle.add(buildRecentPanel());

        body.add(middle, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildPageHeader() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(UITheme.BG_SECONDARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 64));
        p.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel title = new JLabel("\u26A1  Dashboard Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        statusLabel = new JLabel("All systems operational");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.ACCENT_GREEN);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton refreshBtn = createActionButton("Refresh", UITheme.ACCENT_CYAN);
        refreshBtn.addActionListener(e -> refresh());
        right.add(refreshBtn);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ==================== STAT CARDS ====================

    private JPanel buildStatCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 120));

        totalDevicesVal = new JLabel("0");
        todayEnergyVal  = new JLabel("0.00");
        todayCostVal    = new JLabel("0.00");
        alertsVal       = new JLabel("0");

        cards.add(buildStatCard("\uD83D\uDD0C", "Total Devices",    totalDevicesVal, UITheme.ACCENT_CYAN,   "Registered campus devices"));
        cards.add(buildStatCard("\u26A1",        "Today's Energy",   todayEnergyVal,  UITheme.ACCENT_GREEN,  "kWh consumed today"));
        cards.add(buildStatCard("\u20B9",        "Estimated Cost",   todayCostVal,    UITheme.ACCENT_PURPLE, "INR today (@ 8.50/kWh)"));
        cards.add(buildStatCard("\u26A0",        "High Alerts",      alertsVal,       UITheme.ACCENT_RED,    "High consumption sessions"));

        return cards;
    }

    private JPanel buildStatCard(String icon, String title, JLabel valueLabel, Color accent, String subtitle) {
        JPanel card = new JPanel() {
            boolean hovered = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited(java.awt.event.MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = hovered ? UITheme.BG_CARD_HOVER : UITheme.BG_CARD;
                UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), fill, 14);
                // Glowing top accent line
                GradientPaint gp = new GradientPaint(12, 0, accent, getWidth()-12, 0,
                                                     new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(12, 1, getWidth()-12, 1);
                // Icon circle
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2.fillOval(getWidth()-52, 12, 36, 36);
                g2.setColor(accent);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(icon, getWidth()-52 + (36-fm.stringWidth(icon))/2, 12 + 24);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_LABEL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        valueLabel.setFont(UITheme.FONT_XLARGE);
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.TEXT_MUTED);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        return card;
    }

    // ==================== RECENT RECORDS TABLE ====================

    private JPanel buildRecentPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JLabel heading = new JLabel("  Recent Energy Logs");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);

        String[] cols = {"Device", "Type", "Hours", "Energy (kWh)", "Cost (INR)", "Level", "Timestamp"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        recentTable = new JTable(recentModel);
        styleTable(recentTable);

        JScrollPane scroll = new JScrollPane(recentTable);
        styleScrollPane(scroll);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scroll,  BorderLayout.CENTER);
        return panel;
    }

    // ==================== REFRESH ====================

    public void refresh() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            int devices; double energyToday, costToday; int alerts;
            List<String[]> records;

            @Override protected Void doInBackground() {
                devices     = service.getTotalDeviceCount();
                energyToday = service.getTotalEnergyToday();
                costToday   = EnergyCalculator.calculateCost(energyToday);
                alerts      = service.getHighAlertCountToday();
                records     = service.getTodayRecords();
                return null;
            }

            @Override protected void done() {
                totalDevicesVal.setText(String.valueOf(devices));
                todayEnergyVal.setText(String.format("%.2f", energyToday));
                todayCostVal.setText(String.format("%.0f", costToday));
                alertsVal.setText(String.valueOf(alerts));
                alertsVal.setForeground(alerts > 0 ? UITheme.ACCENT_RED : UITheme.ACCENT_GREEN);
                populateRecentTable(records);
                barChart.refresh();
            }
        };
        worker.execute();
    }

    private void populateRecentTable(List<String[]> records) {
        recentModel.setRowCount(0);
        for (String[] r : records) {
            double kwh = 0;
            try { kwh = Double.parseDouble(r[5]); } catch (Exception ignored) {}
            String level = EnergyCalculator.getLevel(kwh);
            recentModel.addRow(new Object[]{
                safe(r,2), safe(r,3), safe(r,4) + "h",
                String.format("%.3f", kwh),
                String.format("%.2f", EnergyCalculator.calculateCost(kwh)),
                level, safe(r,8)
            });
        }
    }

    // ==================== STYLING HELPERS ====================

    private void styleTable(JTable table) {
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(30);
        table.setGridColor(UITheme.BORDER_SUBTLE);
        table.setSelectionBackground(new Color(0, 212, 255, 40));
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);
        table.getTableHeader().setBackground(UITheme.BG_SECONDARY);
        table.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        table.getTableHeader().setFont(UITheme.FONT_LABEL);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_SUBTLE));
        table.setDefaultRenderer(Object.class, new LevelCellRenderer());
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
        sp.getViewport().setBackground(UITheme.BG_CARD);
    }

    private JButton createActionButton(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_LABEL);
        btn.setForeground(accent);
        btn.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1, true),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private String safe(String[] arr, int idx) {
        return (arr != null && idx < arr.length && arr[idx] != null) ? arr[idx] : "";
    }

    // ==================== CUSTOM CELL RENDERER ====================

    static class LevelCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            setBackground(row % 2 == 0 ? UITheme.BG_CARD : new Color(20, 30, 55));
            setForeground(UITheme.TEXT_PRIMARY);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (col == 5 && value != null) { // Level column
                setForeground(UITheme.getLevelColor(value.toString()));
                setFont(UITheme.FONT_LABEL);
            }
            return this;
        }
    }
}

// ==================== BAR CHART PANEL ====================

class BarChartPanel extends JPanel {
    private final EnergyService service;
    private List<String[]> data = new java.util.ArrayList<>();

    BarChartPanel(EnergyService service) {
        this.service = service;
        setOpaque(false);
        setPreferredSize(new Dimension(0, 260));
    }

    public void refresh() {
        data = service.getConsumptionByType();
        if (data.isEmpty()) data = service.getTopConsumers(5);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Card background
        UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);

        int padL = 55, padR = 20, padT = 40, padB = 55;
        int chartW = getWidth() - padL - padR;
        int chartH = getHeight() - padT - padB;

        // Title
        g2.setFont(UITheme.FONT_HEADING);
        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString("Energy by Type / Device (kWh)", padL, padT - 12);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No data available", getWidth()/2 - 55, getHeight()/2);
            g2.dispose();
            return;
        }

        // Find max value
        double maxVal = 0;
        for (String[] row : data) {
            try { double v = Double.parseDouble(row[1]); if (v > maxVal) maxVal = v; }
            catch (Exception ignored) {}
        }
        if (maxVal == 0) maxVal = 1;

        // Grid lines
        g2.setStroke(new BasicStroke(0.5f));
        g2.setFont(UITheme.FONT_SMALL);
        int gridLines = 5;
        for (int i = 0; i <= gridLines; i++) {
            int y = padT + chartH - (i * chartH / gridLines);
            g2.setColor(UITheme.BORDER_SUBTLE);
            g2.drawLine(padL, y, padL + chartW, y);
            g2.setColor(UITheme.TEXT_SECONDARY);
            String gridLabel = String.format("%.1f", maxVal * i / gridLines);
            g2.drawString(gridLabel, 5, y + 4);
        }

        // Bars
        int n       = data.size();
        int barW    = Math.min(60, chartW / n - 16);
        int spacing = chartW / n;

        Color[] barColors = { UITheme.ACCENT_CYAN, UITheme.ACCENT_PURPLE, UITheme.ACCENT_AMBER,
                              UITheme.ACCENT_GREEN, UITheme.ACCENT_BLUE };

        for (int i = 0; i < n; i++) {
            double val = 0;
            try { val = Double.parseDouble(data.get(i)[1]); } catch (Exception ignored) {}
            String label = data.get(i)[0];
            if (label != null && label.length() > 12) label = label.substring(0, 12);

            int barH = (int) (val / maxVal * chartH);
            int x    = padL + i * spacing + (spacing - barW) / 2;
            int y    = padT + chartH - barH;

            Color barColor = barColors[i % barColors.length];

            // Bar gradient
            GradientPaint gp = new GradientPaint(x, y, barColor,
                                                 x, padT + chartH, new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 60));
            g2.setPaint(gp);
            g2.setStroke(new BasicStroke(1f));
            g2.fillRoundRect(x, y, barW, barH, 6, 6);
            g2.setColor(barColor);
            g2.drawRoundRect(x, y, barW, barH, 6, 6);

            // Value label above bar
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.setFont(UITheme.FONT_SMALL);
            String valStr = String.format("%.1f", val);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(valStr, x + (barW - fm.stringWidth(valStr))/2, y - 5);

            // X axis label
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_SMALL);
            fm = g2.getFontMetrics();
            g2.drawString(label != null ? label : "", x + (barW - fm.stringWidth(label != null ? label : ""))/2,
                          padT + chartH + 16);
        }

        // X/Y axis lines
        g2.setColor(UITheme.TEXT_MUTED);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(padL, padT, padL, padT + chartH);
        g2.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);

        g2.dispose();
    }
}
