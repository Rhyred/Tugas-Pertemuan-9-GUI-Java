package com.robi.app;

import javax.swing.*;
import java.awt.*;

public class MainApp {
    public static void main(String[] args) {
        // Run inside Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Apply customized UIManager styling for dark mode consistency
            try {
                setDarkThemeUI();
            } catch (Exception e) {
                // Fallback silently to default look
            }

            JFrame frame = new JFrame("Robi Rizki Permana NRP 152024141");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 680);
            frame.setMinimumSize(new Dimension(850, 600));
            frame.setLocationRelativeTo(null); // Center on screen

            // Create Tabbed Pane
            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(Theme.FONT_HEADER);
            tabbedPane.setBackground(Theme.BG_PANEL);
            tabbedPane.setForeground(Theme.TEXT_MUTED);

            // Add Calculator Tab
            tabbedPane.addTab("Kalkulator", new CalculatorPanel());

            // About me 
            tabbedPane.addTab("Profil Saya", new AboutPanel());
            
            // Add Database CRUD Tab
            tabbedPane.addTab("Database Postgres (CRUD)", new CrudPanel());

            frame.add(tabbedPane);
            frame.setVisible(true);
        });
    }

    private static void setDarkThemeUI() {
        // Panel styling
        UIManager.put("Panel.background", Theme.BG_DARK);
        UIManager.put("Panel.foreground", Theme.TEXT_PRIMARY);

        // TabbedPane styling
        UIManager.put("TabbedPane.background", Theme.BG_PANEL);
        UIManager.put("TabbedPane.foreground", Theme.TEXT_MUTED);
        UIManager.put("TabbedPane.selected", Theme.BG_DARK);
        UIManager.put("TabbedPane.selectedForeground", Theme.ACCENT);
        UIManager.put("TabbedPane.borderHighlightColor", Theme.BG_CARD);
        UIManager.put("TabbedPane.darkShadow", Theme.BG_DARK);
        UIManager.put("TabbedPane.light", Theme.BG_CARD);
        UIManager.put("TabbedPane.shadow", Theme.BG_CARD);
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0)); // Remove default dotted border
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(10, 10, 10, 10));

        // Dialog Popups/OptionPane styling
        UIManager.put("OptionPane.background", Theme.BG_DARK);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", Theme.FONT_BODY);
        UIManager.put("Button.background", Theme.BG_CARD);
        UIManager.put("Button.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("Button.font", Theme.FONT_HEADER);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
    }
}
