package main;

import gui.MainFrame;
import services.EnergyService;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 * Sets up Look & Feel, initialises the service layer, seeds demo data, and launches the GUI.
 */
public class Main {

    public static void main(String[] args) {
        // Apply Nimbus L&F (closest modern look, customised further via UIManager)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fall back to system L&F
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        // Override Nimbus defaults to match our dark theme
        UIManager.put("control",             new Color(13, 19, 35));
        UIManager.put("info",                new Color(13, 19, 35));
        UIManager.put("nimbusBase",          new Color(8,  12, 22));
        UIManager.put("nimbusBlueGrey",      new Color(18, 28, 52));
        UIManager.put("nimbusLightBackground", new Color(13, 19, 35));
        UIManager.put("text",                new Color(226, 232, 240));
        UIManager.put("nimbusSelectionBackground", new Color(0, 212, 255, 60));
        UIManager.put("nimbusFocus",         new Color(0, 212, 255));
        UIManager.put("nimbusDisabledText",  new Color(100, 116, 139));
        UIManager.put("ToolTip.background",  new Color(18, 28, 52));
        UIManager.put("ToolTip.foreground",  new Color(226, 232, 240));
        UIManager.put("OptionPane.background", new Color(13, 19, 35));
        UIManager.put("Panel.background",    new Color(13, 19, 35));

        System.out.println("=================================================");
        System.out.println("  Campus Energy Intelligence System v1.0.0");
        System.out.println("  Java Mini Project | Sustainability Domain");
        System.out.println("=================================================");

        SwingUtilities.invokeLater(() -> {
            // Splash screen
            JWindow splash = showSplash();

            // Initialise service in background
            SwingWorker<EnergyService, Void> worker = new SwingWorker<EnergyService, Void>() {
                @Override
                protected EnergyService doInBackground() {
                    EnergyService svc = new EnergyService();
                    svc.seedDemoDataIfEmpty();
                    return svc;
                }

                @Override
                protected void done() {
                    try {
                        EnergyService svc = get();
                        splash.dispose();
                        new MainFrame(svc);
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(null,
                            "Failed to initialise: " + e.getMessage(),
                            "Startup Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        });
    }

    // ==================== SPLASH ====================

    private static JWindow showSplash() {
        JWindow splash = new JWindow();
        splash.setSize(520, 280);
        splash.setLocationRelativeTo(null);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(8, 12, 22),
                                                     getWidth(), getHeight(), new Color(13, 19, 35));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Glowing circle
                g2.setColor(new Color(0, 212, 255, 30));
                g2.fillOval(getWidth()/2 - 50, 28, 100, 100);
                g2.setColor(new Color(0, 212, 255, 80));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(getWidth()/2 - 40, 38, 80, 80);

                // Lightning bolt icon
                g2.setFont(new Font("SansSerif", Font.BOLD, 38));
                g2.setColor(new Color(0, 212, 255));
                FontMetrics fm = g2.getFontMetrics();
                String bolt = "\u26A1";
                g2.drawString(bolt, getWidth()/2 - fm.stringWidth(bolt)/2, 100);

                // Title
                g2.setFont(new Font("SansSerif", Font.BOLD, 20));
                g2.setColor(new Color(226, 232, 240));
                String title = "Campus Energy Intelligence System";
                fm = g2.getFontMetrics();
                g2.drawString(title, getWidth()/2 - fm.stringWidth(title)/2, 146);

                // Subtitle
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g2.setColor(new Color(100, 116, 139));
                String sub = "Smart Sustainability \u2022 Java Mini Project \u2022 v1.0.0";
                fm = g2.getFontMetrics();
                g2.drawString(sub, getWidth()/2 - fm.stringWidth(sub)/2, 168);

                // Loading bar background
                g2.setColor(new Color(30, 41, 59));
                g2.fillRoundRect(60, 200, 400, 6, 3, 3);
                // Loading bar fill (animated look via gradient)
                GradientPaint barGP = new GradientPaint(60, 200, new Color(0, 212, 255),
                                                        460, 200, new Color(139, 92, 246));
                g2.setPaint(barGP);
                g2.fillRoundRect(60, 200, 400, 6, 3, 3);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2.setColor(new Color(100, 116, 139));
                String loading = "Initialising system...";
                fm = g2.getFontMetrics();
                g2.drawString(loading, getWidth()/2 - fm.stringWidth(loading)/2, 228);

                // Border
                g2.setColor(new Color(30, 41, 59));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(0, 0, getWidth()-1, getHeight()-1);

                g2.dispose();
            }
        };

        splash.setContentPane(panel);
        splash.setVisible(true);
        return splash;
    }
}
