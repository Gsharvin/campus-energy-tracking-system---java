package gui;

import services.EnergyService;
import utils.AppConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Primary application window. Features a custom dark sidebar navigation,
 * a gradient header bar with a live clock, and a CardLayout content area.
 */
public class MainFrame extends JFrame {

    private final EnergyService service;

    // Navigation items
    private static final String[] NAV_LABELS = {"Dashboard", "Devices", "Analytics", "Reports"};
    private static final String[] NAV_ICONS  = {"\u26A1", "\uD83D\uDD0C", "\uD83D\uDCCA", "\uD83D\uDCC4"};
    private static final String[] PANEL_KEYS = {"DASHBOARD", "DEVICES", "ANALYTICS", "REPORTS"};

    private JPanel contentArea;
    private CardLayout cardLayout;
    private JButton[] navButtons;
    private JLabel clockLabel;
    private JLabel dbStatusLabel;

    private DashboardPanel dashboardPanel;
    private DevicePanel    devicePanel;
    private AnalyticsPanel analyticsPanel;
    private ReportPanel    reportPanel;

    private int selectedNav = 0;

    public MainFrame(EnergyService service) {
        this.service = service;
        setTitle(AppConstants.APP_NAME + " v" + AppConstants.VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_PRIMARY);

        initComponents();
        startClock();

        setVisible(true);
        showPanel(0);
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    // ==================== SIDEBAR ====================

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dark sidebar gradient
                GradientPaint gp = new GradientPaint(0, 0, UITheme.SIDEBAR_BG, 0, getHeight(),
                                                     new Color(5, 8, 18));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right border
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setOpaque(false);

        // Logo area
        JPanel logoPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Glowing circle icon
                int cx = 30, cy = getHeight()/2;
                g2.setColor(new Color(0, 212, 255, 40));
                g2.fillOval(cx-18, cy-18, 36, 36);
                g2.setColor(UITheme.ACCENT_CYAN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(cx-14, cy-14, 28, 28);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.setColor(UITheme.ACCENT_CYAN);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("\u26A1", cx - fm.stringWidth("\u26A1")/2, cy + fm.getAscent()/2 - 1);
                // App name
                g2.setFont(UITheme.FONT_HEADING);
                g2.setColor(UITheme.TEXT_PRIMARY);
                g2.drawString("CEIS", 55, cy - 5);
                g2.setFont(UITheme.FONT_SMALL);
                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.drawString("Smart Energy", 55, cy + 10);
            }
        };
        logoPanel.setPreferredSize(new Dimension(210, 75));
        logoPanel.setOpaque(false);

        // Separator
        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BORDER_SUBTLE);
                g.fillRect(15, 0, getWidth()-30, 1);
            }
        };
        sep.setPreferredSize(new Dimension(210, 1));
        sep.setOpaque(false);

        // Nav buttons
        JPanel navPanel = new JPanel(new GridLayout(NAV_LABELS.length, 1, 0, 4));
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        navButtons = new JButton[NAV_LABELS.length];
        for (int i = 0; i < NAV_LABELS.length; i++) {
            navButtons[i] = createNavButton(NAV_ICONS[i], NAV_LABELS[i], i);
            navPanel.add(navButtons[i]);
        }

        // Version / DB status at bottom
        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 15, 15));

        dbStatusLabel = new JLabel();
        dbStatusLabel.setFont(UITheme.FONT_SMALL);
        updateDBStatus();

        JLabel versionLabel = new JLabel("v" + AppConstants.VERSION);
        versionLabel.setFont(UITheme.FONT_SMALL);
        versionLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel copyrightLabel = new JLabel("Java Mini Project");
        copyrightLabel.setFont(UITheme.FONT_SMALL);
        copyrightLabel.setForeground(UITheme.TEXT_MUTED);

        bottomPanel.add(dbStatusLabel);
        bottomPanel.add(versionLabel);
        bottomPanel.add(copyrightLabel);

        JPanel topSections = new JPanel();
        topSections.setLayout(new BoxLayout(topSections, BoxLayout.Y_AXIS));
        topSections.setOpaque(false);
        topSections.add(logoPanel);
        topSections.add(sep);
        topSections.add(navPanel);

        sidebar.add(topSections, BorderLayout.NORTH);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String icon, String label, int index) {
        JButton btn = new JButton(icon + "  " + label) {
            boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = (selectedNav == index);
                if (selected) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(0, 212, 255, 35),
                                                         getWidth(), 0, new Color(139, 92, 246, 20));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(UITheme.ACCENT_CYAN);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                } else if (hovered) {
                    g2.setColor(new Color(30, 45, 80));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.setFont(UITheme.FONT_LABEL);
                g2.setColor(selected ? UITheme.ACCENT_CYAN : (hovered ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY));
                FontMetrics fm = g2.getFontMetrics();
                String text = icon + "  " + label;
                g2.drawString(text, 16, getHeight()/2 + fm.getAscent()/2 - 1);
            }
        };
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setPreferredSize(new Dimension(190, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showPanel(index));
        return btn;
    }

    // ==================== HEADER ====================

    private JPanel buildHeader() {
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(10, 15, 30),
                                                     getWidth(), 0, new Color(15, 22, 45));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_SUBTLE);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        header.setPreferredSize(new Dimension(0, 56));
        header.setLayout(new BorderLayout());
        header.setOpaque(false);

        // Left: App title
        JLabel titleLabel = new JLabel("  " + AppConstants.APP_NAME.toUpperCase());
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);

        // Right: Clock + status
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        rightPanel.setOpaque(false);

        clockLabel = new JLabel("--:--:--");
        clockLabel.setFont(UITheme.FONT_LABEL);
        clockLabel.setForeground(UITheme.ACCENT_CYAN);

        JLabel tagLabel = new JLabel("LIVE");
        tagLabel.setFont(UITheme.FONT_SMALL);
        tagLabel.setForeground(UITheme.ACCENT_GREEN);
        tagLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.ACCENT_GREEN, 1),
            BorderFactory.createEmptyBorder(1, 6, 1, 6)));

        rightPanel.add(tagLabel);
        rightPanel.add(clockLabel);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    // ==================== CONTENT AREA ====================

    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.paintGradientBG(g2, getWidth(), getHeight());
                g2.dispose();
            }
        };
        contentArea.setOpaque(false);

        dashboardPanel = new DashboardPanel(service);
        devicePanel    = new DevicePanel(service);
        analyticsPanel = new AnalyticsPanel(service);
        reportPanel    = new ReportPanel(service);

        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(devicePanel,    "DEVICES");
        contentArea.add(analyticsPanel, "ANALYTICS");
        contentArea.add(reportPanel,    "REPORTS");

        return contentArea;
    }

    // ==================== NAVIGATION ====================

    public void showPanel(int index) {
        selectedNav = index;
        cardLayout.show(contentArea, PANEL_KEYS[index]);
        for (JButton b : navButtons) b.repaint();
        // Refresh data on switch
        switch (index) {
            case 0: dashboardPanel.refresh(); break;
            case 1: devicePanel.refresh();    break;
            case 2: analyticsPanel.refresh(); break;
            case 3: reportPanel.refresh();    break;
        }
    }

    // ==================== CLOCK ====================

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm:ss a  EEE, dd MMM yyyy");
        Timer timer = new Timer(1000, e -> {
            clockLabel.setText(LocalDateTime.now().format(fmt));
        });
        timer.start();
    }

    private void updateDBStatus() {
        boolean connected = service.isDBConnected();
        dbStatusLabel.setText(connected ? "DB: MySQL" : "DB: File Mode");
        dbStatusLabel.setForeground(connected ? UITheme.ACCENT_GREEN : UITheme.ACCENT_AMBER);
    }
}
