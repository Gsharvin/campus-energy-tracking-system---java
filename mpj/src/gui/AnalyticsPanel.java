package gui;

import services.EnergyService;
import utils.AppConstants;
import utils.EnergyCalculator;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Analytics panel: top consumers chart, type breakdown, consumption level chart, trend line.
 */
public class AnalyticsPanel extends JPanel {

    private final EnergyService service;
    private TopConsumersChart  topChart;
    private TypeBreakdownChart typeChart;
    private TrendLineChart     trendChart;
    private JPanel alertsPanel;

    public AnalyticsPanel(EnergyService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(2, 2, 16, 16));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        topChart   = new TopConsumersChart(service);
        typeChart  = new TypeBreakdownChart(service);
        trendChart = new TrendLineChart(service);
        alertsPanel= buildAlertsPanel();

        body.add(topChart);
        body.add(typeChart);
        body.add(trendChart);
        body.add(alertsPanel);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_SECONDARY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.BORDER_SUBTLE);
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 64));
        p.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel title = new JLabel("\uD83D\uDCCA  Energy Analytics");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JButton refreshBtn = createBtn("Refresh", UITheme.ACCENT_CYAN);
        refreshBtn.addActionListener(e -> refresh());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        right.setOpaque(false);
        right.add(refreshBtn);

        p.add(title, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildAlertsPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);
                g2.dispose();
            }
        };
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel heading = new JLabel("\u26A0  High Consumption Alerts");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.ACCENT_AMBER);

        outer.add(heading, BorderLayout.NORTH);
        return outer;
    }

    public void refresh() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() { return null; }
            @Override protected void done() {
                topChart.refresh();
                typeChart.refresh();
                trendChart.refresh();
                refreshAlerts();
            }
        };
        worker.execute();
    }

    private void refreshAlerts() {
        // Remove old alert rows
        Component[] comps = alertsPanel.getComponents();
        for (Component c : comps) if (!(c instanceof JLabel)) alertsPanel.remove(c);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        List<String[]> records = service.getAllRecords();
        int count = 0;
        for (String[] r : records) {
            double kwh = 0;
            try { kwh = Double.parseDouble(r[5]); } catch (Exception ignored) {}
            if (kwh >= AppConstants.HIGH_THRESHOLD_KWH) {
                count++;
                String level = EnergyCalculator.getLevel(kwh);
                JPanel row = buildAlertRow(safe(r, 2), safe(r, 3), kwh, level);
                listPanel.add(row);
                listPanel.add(Box.createVerticalStrut(4));
                if (count >= 8) break;
            }
        }
        if (count == 0) {
            JLabel ok = new JLabel("  \u2705  No high-consumption alerts found!");
            ok.setFont(UITheme.FONT_BODY);
            ok.setForeground(UITheme.ACCENT_GREEN);
            listPanel.add(ok);
        }

        JScrollPane sp = new JScrollPane(listPanel);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        alertsPanel.add(sp, BorderLayout.CENTER);
        alertsPanel.revalidate();
        alertsPanel.repaint();
    }

    private JPanel buildAlertRow(String name, String type, double kwh, String level) {
        JPanel row = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = UITheme.getLevelColor(level);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(c);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel nameL  = new JLabel(name + " [" + type + "]");
        nameL.setFont(UITheme.FONT_LABEL);
        nameL.setForeground(UITheme.TEXT_PRIMARY);

        JLabel kwhL   = new JLabel(String.format("%.2f kWh", kwh));
        kwhL.setFont(UITheme.FONT_BODY);
        kwhL.setForeground(UITheme.getLevelColor(level));

        JLabel levelL = new JLabel(level);
        levelL.setFont(UITheme.FONT_SMALL);
        levelL.setForeground(UITheme.getLevelColor(level));
        levelL.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.getLevelColor(level), 1),
            BorderFactory.createEmptyBorder(1, 6, 1, 6)));

        row.add(nameL, BorderLayout.WEST);
        row.add(kwhL, BorderLayout.CENTER);
        row.add(levelL, BorderLayout.EAST);
        return row;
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

    private String safe(String[] arr, int idx) {
        return (arr != null && idx < arr.length && arr[idx] != null) ? arr[idx] : "";
    }
}

// ==================== TOP CONSUMERS CHART ====================

class TopConsumersChart extends JPanel {
    private final EnergyService service;
    private List<String[]> data = new ArrayList<>();

    TopConsumersChart(EnergyService service) {
        this.service = service;
        setOpaque(false);
    }

    public void refresh() { data = service.getTopConsumers(5); repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);

        g2.setFont(UITheme.FONT_HEADING);
        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString("Top 5 Energy Consumers", 16, 32);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY); g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No data", 20, getHeight()/2); g2.dispose(); return;
        }

        double maxVal = 0;
        for (String[] r : data) try { double v = Double.parseDouble(r[2]); if (v > maxVal) maxVal = v; } catch (Exception ignored) {}
        if (maxVal == 0) maxVal = 1;

        Color[] colors = {UITheme.ACCENT_CYAN, UITheme.ACCENT_GREEN, UITheme.ACCENT_PURPLE, UITheme.ACCENT_AMBER, UITheme.ACCENT_BLUE};
        int startY = 52; int rowH = (getHeight() - 60) / Math.min(data.size(), 5);
        int barMaxW = getWidth() - 180;

        for (int i = 0; i < Math.min(data.size(), 5); i++) {
            double val = 0;
            try { val = Double.parseDouble(data.get(i)[2]); } catch (Exception ignored) {}
            int barW = (int)(val / maxVal * barMaxW);
            int y    = startY + i * rowH;
            Color c  = colors[i % colors.length];

            // Name
            g2.setFont(UITheme.FONT_SMALL); g2.setColor(UITheme.TEXT_SECONDARY);
            String name = data.get(i)[0];
            if (name != null && name.length() > 16) name = name.substring(0, 16) + "..";
            g2.drawString((i+1) + ". " + name, 12, y + 14);

            // Bar
            GradientPaint gp = new GradientPaint(120, y, c, 120 + barMaxW, y,
                                                 new Color(c.getRed(), c.getGreen(), c.getBlue(), 50));
            g2.setPaint(gp);
            g2.fillRoundRect(120, y + 4, barW, rowH - 14, 4, 4);

            // Value
            g2.setColor(c); g2.setFont(UITheme.FONT_SMALL);
            g2.drawString(String.format("%.2f kWh", val), 120 + barW + 6, y + 14);
        }
        g2.dispose();
    }
}

// ==================== TYPE BREAKDOWN CHART (DONUT) ====================

class TypeBreakdownChart extends JPanel {
    private final EnergyService service;
    private List<String[]> data = new ArrayList<>();

    TypeBreakdownChart(EnergyService service) {
        this.service = service;
        setOpaque(false);
    }

    public void refresh() { data = service.getConsumptionByType(); repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);

        g2.setFont(UITheme.FONT_HEADING); g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString("Consumption by Device Type", 16, 32);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY); g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No data", 20, getHeight()/2); g2.dispose(); return;
        }

        double total = 0;
        for (String[] r : data) try { total += Double.parseDouble(r[1]); } catch (Exception ignored) {}
        if (total == 0) total = 1;

        // Draw donut
        int cx = getWidth()/2 - 30, cy = getHeight()/2 + 14, r = Math.min(cx, cy) - 30;
        int startAngle = 0;
        Color[] colors = {UITheme.ACCENT_CYAN, UITheme.ACCENT_PURPLE, UITheme.ACCENT_AMBER};

        for (int i = 0; i < data.size(); i++) {
            double val = 0;
            try { val = Double.parseDouble(data.get(i)[1]); } catch (Exception ignored) {}
            int arc = (int)(val / total * 360);
            Color c = colors[i % colors.length];
            g2.setColor(c);
            g2.fillArc(cx - r, cy - r, 2*r, 2*r, startAngle, arc);
            startAngle += arc;
        }
        // Donut hole
        g2.setColor(UITheme.BG_CARD);
        int hole = (int)(r * 0.55);
        g2.fillOval(cx - hole, cy - hole, 2*hole, 2*hole);
        // Center text
        g2.setFont(UITheme.FONT_LABEL); g2.setColor(UITheme.TEXT_SECONDARY);
        String totalStr = String.format("%.1f", total);
        FontMetrics fm = g2.getFontMetrics(); g2.drawString(totalStr + " kWh", cx - fm.stringWidth(totalStr + " kWh")/2, cy + 5);

        // Legend
        int lx = getWidth() - 130, ly = cy - r/2;
        g2.setFont(UITheme.FONT_SMALL);
        for (int i = 0; i < data.size(); i++) {
            Color c = colors[i % colors.length];
            g2.setColor(c); g2.fillRoundRect(lx, ly + i*22, 10, 10, 3, 3);
            g2.setColor(UITheme.TEXT_SECONDARY);
            double pct = 0;
            try { pct = Double.parseDouble(data.get(i)[1]) / total * 100; } catch (Exception ignored) {}
            g2.drawString(data.get(i)[0] + " " + String.format("%.0f%%", pct), lx + 14, ly + i*22 + 10);
        }
        g2.dispose();
    }
}

// ==================== TREND LINE CHART ====================

class TrendLineChart extends JPanel {
    private final EnergyService service;
    private List<String[]> data = new ArrayList<>();

    TrendLineChart(EnergyService service) {
        this.service = service;
        setOpaque(false);
    }

    public void refresh() { data = service.getLast7DaysTrend(); repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);

        g2.setFont(UITheme.FONT_HEADING); g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString("7-Day Energy Trend (kWh)", 16, 32);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY); g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("No trend data available (MySQL required)", 16, getHeight()/2);
            g2.dispose(); return;
        }

        int padL = 40, padR = 20, padT = 50, padB = 40;
        int cw = getWidth() - padL - padR, ch = getHeight() - padT - padB;

        double maxVal = 0;
        for (String[] r : data) try { double v = Double.parseDouble(r[1]); if (v > maxVal) maxVal = v; } catch (Exception ignored) {}
        if (maxVal == 0) maxVal = 1;
        maxVal *= 1.1;

        // Grid
        g2.setStroke(new BasicStroke(0.5f));
        for (int i = 0; i <= 4; i++) {
            int y = padT + ch - i * ch / 4;
            g2.setColor(UITheme.BORDER_SUBTLE);
            g2.drawLine(padL, y, padL + cw, y);
            g2.setFont(UITheme.FONT_SMALL); g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(String.format("%.1f", maxVal * i / 4), 2, y + 4);
        }

        int n = data.size();
        int[] xs = new int[n], ys = new int[n];
        for (int i = 0; i < n; i++) {
            double val = 0;
            try { val = Double.parseDouble(data.get(i)[1]); } catch (Exception ignored) {}
            xs[i] = padL + i * cw / Math.max(n - 1, 1);
            ys[i] = padT + ch - (int)(val / maxVal * ch);
        }

        // Fill area under curve
        int[] fillXs = new int[n + 2], fillYs = new int[n + 2];
        System.arraycopy(xs, 0, fillXs, 0, n);
        System.arraycopy(ys, 0, fillYs, 0, n);
        fillXs[n] = xs[n-1]; fillYs[n] = padT + ch;
        fillXs[n+1] = xs[0]; fillYs[n+1] = padT + ch;
        GradientPaint fillGP = new GradientPaint(0, padT, new Color(0, 212, 255, 60), 0, padT + ch, new Color(0, 212, 255, 5));
        g2.setPaint(fillGP);
        g2.fillPolygon(fillXs, fillYs, n + 2);

        // Line
        g2.setColor(UITheme.ACCENT_CYAN);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < n - 1; i++) g2.drawLine(xs[i], ys[i], xs[i+1], ys[i+1]);

        // Dots + labels
        for (int i = 0; i < n; i++) {
            g2.setColor(UITheme.ACCENT_CYAN);
            g2.fillOval(xs[i]-4, ys[i]-4, 8, 8);
            g2.setColor(UITheme.BG_CARD);
            g2.fillOval(xs[i]-2, ys[i]-2, 4, 4);
            g2.setFont(UITheme.FONT_SMALL); g2.setColor(UITheme.TEXT_SECONDARY);
            String date = data.get(i)[0];
            if (date != null && date.length() >= 10) date = date.substring(5); // MM-DD
            if (date == null) date = "";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(date, xs[i] - fm.stringWidth(date)/2, padT + ch + 18);
        }

        // Axes
        g2.setColor(UITheme.TEXT_MUTED); g2.setStroke(new BasicStroke(1f));
        g2.drawLine(padL, padT, padL, padT + ch);
        g2.drawLine(padL, padT + ch, padL + cw, padT + ch);

        g2.dispose();
    }
}
