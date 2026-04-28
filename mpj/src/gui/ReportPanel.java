package gui;

import services.EnergyService;
import utils.AppConstants;
import utils.EnergyCalculator;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Report panel: generate summary or alert reports, preview content, export to file.
 */
public class ReportPanel extends JPanel {

    private final EnergyService service;
    private JTextArea previewArea;
    private JLabel statusLabel;
    private JLabel statsLabel;

    public ReportPanel(EnergyService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(),   BorderLayout.CENTER);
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

        JLabel title = new JLabel("\uD83D\uDCC4  Energy Reports");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        p.add(title, BorderLayout.WEST);
        return p;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        body.add(buildSidebar(), BorderLayout.WEST);
        body.add(buildPreview(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildSidebar() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(240, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));

        // Section heading
        JLabel heading = new JLabel("Generate Report");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html><font color='#64748B'>Choose a report type below.<br>Reports are saved to /reports/</font></html>");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(24));

        // Summary Report button
        JButton summaryBtn = sideBtn("\uD83D\uDCCA  Summary Report", UITheme.ACCENT_CYAN,
            "All devices, all records, totals & CO2 estimate.");
        summaryBtn.addActionListener(e -> generateSummary());
        panel.add(summaryBtn);
        panel.add(Box.createVerticalStrut(10));

        // Alert Report button
        JButton alertBtn = sideBtn("\u26A0  Alert Report", UITheme.ACCENT_AMBER,
            "Filters only high-consumption sessions.");
        alertBtn.addActionListener(e -> generateAlerts());
        panel.add(alertBtn);
        panel.add(Box.createVerticalStrut(10));

        // Open folder button
        JButton folderBtn = sideBtn("\uD83D\uDCC1  Open Reports Folder", UITheme.TEXT_SECONDARY,
            "Opens the /reports/ directory in Explorer.");
        folderBtn.addActionListener(e -> openReportsFolder());
        panel.add(folderBtn);
        panel.add(Box.createVerticalGlue());

        // Stats
        statsLabel = new JLabel("<html><font color='#64748B'>Loading stats...</font></html>");
        statsLabel.setFont(UITheme.FONT_SMALL);
        statsLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(statsLabel);

        return panel;
    }

    private JPanel buildPreview() {
        JPanel panel = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.paintCard(g2, 0, 0, getWidth(), getHeight(), UITheme.BG_CARD, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Header row
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel previewHeading = new JLabel("  Report Preview");
        previewHeading.setFont(UITheme.FONT_HEADING);
        previewHeading.setForeground(UITheme.TEXT_PRIMARY);

        statusLabel = new JLabel("  Click a report type to generate.");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);

        headerRow.add(previewHeading, BorderLayout.WEST);
        headerRow.add(statusLabel, BorderLayout.EAST);

        // Text area
        previewArea = new JTextArea("  Click 'Summary Report' or 'Alert Report' to generate and preview a report here.\n\n" +
                                    "  Reports are automatically saved to the /reports/ folder.");
        previewArea.setFont(UITheme.FONT_MONO);
        previewArea.setForeground(UITheme.TEXT_PRIMARY);
        previewArea.setBackground(new Color(5, 10, 22));
        previewArea.setCaretColor(UITheme.ACCENT_CYAN);
        previewArea.setEditable(false);
        previewArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        previewArea.setLineWrap(false);

        JScrollPane sp = new JScrollPane(previewArea);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
        sp.getViewport().setBackground(new Color(5, 10, 22));

        panel.add(headerRow, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ==================== ACTIONS ====================

    private void generateSummary() {
        statusLabel.setText("  Generating...");
        statusLabel.setForeground(UITheme.ACCENT_CYAN);
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override protected String doInBackground() { return service.generateSummaryReport(); }
            @Override protected void done() {
                try {
                    String content = get();
                    previewArea.setText(content);
                    previewArea.setCaretPosition(0);
                    statusLabel.setText("  Summary report saved to /reports/");
                    statusLabel.setForeground(UITheme.ACCENT_GREEN);
                } catch (Exception e) {
                    statusLabel.setText("  Error: " + e.getMessage());
                    statusLabel.setForeground(UITheme.ACCENT_RED);
                }
            }
        };
        worker.execute();
    }

    private void generateAlerts() {
        statusLabel.setText("  Generating...");
        statusLabel.setForeground(UITheme.ACCENT_CYAN);
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override protected String doInBackground() { return service.generateAlertReport(); }
            @Override protected void done() {
                try {
                    String content = get();
                    previewArea.setText(content);
                    previewArea.setCaretPosition(0);
                    statusLabel.setText("  Alert report saved to /reports/");
                    statusLabel.setForeground(UITheme.ACCENT_AMBER);
                } catch (Exception e) {
                    statusLabel.setText("  Error: " + e.getMessage());
                    statusLabel.setForeground(UITheme.ACCENT_RED);
                }
            }
        };
        worker.execute();
    }

    private void openReportsFolder() {
        try {
            File dir = new File(AppConstants.REPORTS_DIR);
            if (!dir.exists()) dir.mkdirs();
            Desktop.getDesktop().open(dir);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cannot open folder: " + e.getMessage());
        }
    }

    public void refresh() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            int deviceCount; double totalKWh;
            @Override protected Void doInBackground() {
                deviceCount = service.getTotalDeviceCount();
                totalKWh    = service.getTotalEnergyAllTime();
                return null;
            }
            @Override protected void done() {
                statsLabel.setText("<html><font color='#64748B'>Devices: <b><font color='#00D4FF'>" +
                    deviceCount + "</font></b><br>Total Energy: <b><font color='#10B981'>" +
                    String.format("%.2f kWh", totalKWh) + "</font></b><br>Est. Cost: <b><font color='#8B5CF6'>" +
                    EnergyCalculator.formatCost(EnergyCalculator.calculateCost(totalKWh)) + "</font></b></font></html>");
            }
        };
        worker.execute();
    }

    // ==================== HELPERS ====================

    private JButton sideBtn(String text, Color accent, String tooltip) {
        JButton btn = new JButton("<html>" + text + "</html>") {
            boolean hovered = false;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e){ hovered=true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setFont(UITheme.FONT_LABEL);
                g2.setColor(accent);
                g2.drawString(text.replace("<html>","").replace("</html>",""), 12, getHeight()/2 + 5);
                g2.dispose();
            }
        };
        btn.setToolTipText(tooltip);
        btn.setPreferredSize(new Dimension(210, 44));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
