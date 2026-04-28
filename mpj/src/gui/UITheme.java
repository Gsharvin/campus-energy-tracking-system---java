package gui;

import java.awt.*;

/**
 * Centralized UI design system: colors, fonts, gradients, and helper rendering methods.
 */
public class UITheme {

    // ==================== COLOR PALETTE ====================
    public static final Color BG_PRIMARY   = new Color(8,  12, 22);    // #080C16
    public static final Color BG_SECONDARY = new Color(13, 19, 35);    // #0D1323
    public static final Color BG_CARD      = new Color(18, 28, 52);    // #121C34
    public static final Color BG_CARD_HOVER= new Color(24, 36, 66);    // #182442
    public static final Color SIDEBAR_BG   = new Color(10, 15, 28);    // #0A0F1C

    public static final Color ACCENT_CYAN   = new Color(0,   212, 255); // #00D4FF
    public static final Color ACCENT_GREEN  = new Color(16,  185, 129); // #10B981
    public static final Color ACCENT_PURPLE = new Color(139, 92,  246); // #8B5CF6
    public static final Color ACCENT_AMBER  = new Color(245, 158, 11);  // #F59E0B
    public static final Color ACCENT_RED    = new Color(239, 68,  68);  // #EF4444
    public static final Color ACCENT_BLUE   = new Color(59,  130, 246); // #3B82F6

    public static final Color TEXT_PRIMARY   = new Color(226, 232, 240); // #E2E8F0
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // #64748B
    public static final Color TEXT_MUTED     = new Color(51,  65,  85 ); // #334155

    public static final Color BORDER_SUBTLE  = new Color(30, 41, 59);   // #1E293B
    public static final Color BORDER_ACCENT  = new Color(0, 212, 255, 60);

    // Device type colors
    public static final Color COLOR_ELECTRICAL = ACCENT_CYAN;
    public static final Color COLOR_HVAC       = ACCENT_PURPLE;
    public static final Color COLOR_LIGHTING   = ACCENT_AMBER;

    // ==================== FONTS ====================
    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD,  22);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD,  15);
    public static final Font FONT_LABEL   = new Font("SansSerif", Font.BOLD,  12);
    public static final Font FONT_BODY    = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_LARGE   = new Font("SansSerif", Font.BOLD,  32);
    public static final Font FONT_XLARGE  = new Font("SansSerif", Font.BOLD,  42);
    public static final Font FONT_MONO    = new Font("Monospaced", Font.PLAIN, 11);

    // ==================== HELPERS ====================

    /** Paint a vertical gradient background on a graphics context. */
    public static void paintGradientBG(Graphics2D g2, int w, int h) {
        GradientPaint gp = new GradientPaint(0, 0, BG_PRIMARY, w, h, BG_SECONDARY);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);
    }

    /** Paint a rounded card with subtle border. */
    public static void paintCard(Graphics2D g2, int x, int y, int w, int h, Color fill, int arc) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(x, y, w, h, arc, arc);
        g2.setColor(BORDER_SUBTLE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, arc, arc);
    }

    /** Paint a glowing accent line at top of a card. */
    public static void paintCardAccent(Graphics2D g2, int x, int y, int w, Color accentColor) {
        GradientPaint gp = new GradientPaint(x, y, accentColor, x + w, y, accentColor.darker());
        g2.setPaint(gp);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(x + 12, y + 1, x + w - 12, y + 1);
    }

    /** Get device type color. */
    public static Color getTypeColor(String type) {
        if (type == null) return TEXT_SECONDARY;
        switch (type.toUpperCase()) {
            case "ELECTRICAL": return COLOR_ELECTRICAL;
            case "HVAC":       return COLOR_HVAC;
            case "LIGHTING":   return COLOR_LIGHTING;
            default:           return TEXT_SECONDARY;
        }
    }

    /** Get consumption level color. */
    public static Color getLevelColor(String level) {
        if (level == null) return ACCENT_GREEN;
        switch (level.toUpperCase()) {
            case "CRITICAL": return ACCENT_RED;
            case "HIGH":     return ACCENT_AMBER;
            case "MODERATE": return ACCENT_BLUE;
            default:         return ACCENT_GREEN;
        }
    }

    private UITheme() {}
}
