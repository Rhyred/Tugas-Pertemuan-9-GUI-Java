package com.robi.app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Theme {
    
    public static final Color BG_DARK = new Color(30, 30, 46);         // Main background
    public static final Color BG_PANEL = new Color(36, 39, 58);        // Panels
    public static final Color BG_CARD = new Color(49, 50, 68);         // Inner containers / Card background
    public static final Color ACCENT = new Color(137, 180, 250);       // Soft Blue
    public static final Color TEXT_PRIMARY = new Color(205, 214, 244);   // Foreground text
    public static final Color TEXT_MUTED = new Color(166, 173, 200);     // Dimmer text
    public static final Color DANGER = new Color(243, 139, 168);       // Soft Red (for Delete/Clear/Errors)
    public static final Color SUCCESS = new Color(166, 227, 161);      // Soft Green (for Success/Connect)
    public static final Color WARNING = new Color(249, 226, 175);      // Soft Yellow
    public static final Color OPERATOR = new Color(180, 190, 254);     // Soft Purple/Lavender for calc ops
    public static final Color INPUT_BG = new Color(24, 24, 37);         // Text input background

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_DIGITAL = new Font("Consolas", Font.BOLD, 32);
    public static final Font FONT_CALC_BTN = new Font("Segoe UI", Font.BOLD, 16);

    public static void styleTextField(JTextField textField) {
        textField.setBackground(INPUT_BG);
        textField.setForeground(TEXT_PRIMARY);
        textField.setCaretColor(ACCENT);
        textField.setFont(FONT_BODY);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_CARD, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    public static void stylePasswordField(JPasswordField passwordField) {
        passwordField.setBackground(INPUT_BG);
        passwordField.setForeground(TEXT_PRIMARY);
        passwordField.setCaretColor(ACCENT);
        passwordField.setFont(FONT_BODY);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BG_CARD, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    public static void styleLabel(JLabel label, Color fg, Font font) {
        label.setForeground(fg);
        label.setFont(font);
    }

    public static class RoundedButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final int cornerRadius;

        public RoundedButton(String text, Color bg, Color fg) {
            this(text, bg, fg, 10);
        }

        public RoundedButton(String text, Color bg, Color fg, int radius) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = mix(bg, Color.WHITE, 0.15f);
            this.cornerRadius = radius;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setForeground(fg);
            setBackground(bg);
            setFont(FONT_CALC_BTN);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverBg);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalBg);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw background
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            
            // Draw label
            super.paintComponent(g2);
            g2.dispose();
        }

        private static Color mix(Color c1, Color c2, float ratio) {
            int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
            int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
            int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
            return new Color(r, g, b);
        }
    }
}
