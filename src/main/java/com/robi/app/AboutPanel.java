package com.robi.app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class AboutPanel extends JPanel {
    private static final String NAME = "Robi Rizki Permana";
    private static final String NRP = "152024141";
    private static final String EMAIL = "robi.rizki@mhs.itenas.ac.id";
    private static final String GITHUB = "https://github.com/Rhyred";

    public AboutPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel heroPanel = new GradientPanel();
        heroPanel.setLayout(new BorderLayout(16, 16));
        heroPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel avatar = new JPanel(new BorderLayout());
        avatar.setPreferredSize(new java.awt.Dimension(120, 120));
        avatar.setBackground(Theme.BG_CARD);
        avatar.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.ACCENT, 2, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel avatarText = new JLabel("RRP", SwingConstants.CENTER);
        avatarText.setForeground(Theme.ACCENT);
        avatarText.setFont(new Font("Segoe UI", Font.BOLD, 32));
        avatar.add(avatarText, BorderLayout.CENTER);

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Profil Saya");
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Tugas 9 - GUI Java");
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setFont(Theme.FONT_BODY);

        JLabel description = new JLabel("Aplikasi desktop Java Swing dengan kalkulator, CRUD PostgreSQL, dan tampilan tema gelap.");
        description.setForeground(Theme.TEXT_PRIMARY);
        description.setFont(Theme.FONT_BODY);

        heroText.add(title);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(subtitle);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(description);

        JPanel heroWrap = new JPanel(new BorderLayout(16, 16));
        heroWrap.setOpaque(false);
        heroWrap.add(avatar, BorderLayout.WEST);
        heroWrap.add(heroText, BorderLayout.CENTER);

        heroPanel.add(heroWrap, BorderLayout.CENTER);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 16, 16));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createInfoCard("Identitas", new String[][]{
            {"Nama", NAME},
            {"NRP", NRP}
        }));

        cardsPanel.add(createInfoCard("Kontak", new String[][]{
            {"Email", EMAIL},
            {"GitHub", GITHUB}
        }));

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 12));
        bottomPanel.setOpaque(false);
        bottomPanel.add(createNoteCard(), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);

        JButton copyEmailButton = new Theme.RoundedButton("Copy Email", Theme.SUCCESS, Theme.BG_DARK, 8);
        copyEmailButton.addActionListener(e -> copyToClipboard(EMAIL));

        JButton openGithubButton = new Theme.RoundedButton("Open GitHub", Theme.ACCENT, Theme.BG_DARK, 8);
        openGithubButton.addActionListener(e -> openLink(GITHUB));

        actionPanel.add(copyEmailButton);
        actionPanel.add(openGithubButton);

        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        add(heroPanel, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createInfoCard(String heading, String[][] rows) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBackground(Theme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.BG_CARD, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel title = new JLabel(heading);
        title.setForeground(Theme.ACCENT);
        title.setFont(Theme.FONT_HEADER);
        card.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < rows.length; i++) {
            gbc.gridy = i;

            JLabel label = new JLabel(rows[i][0] + ":");
            label.setForeground(Theme.TEXT_MUTED);
            label.setFont(Theme.FONT_BODY);
            gbc.gridx = 0;
            gbc.weightx = 0.25;
            body.add(label, gbc);

            JLabel value = new JLabel(rows[i][1]);
            value.setForeground(Theme.TEXT_PRIMARY);
            value.setFont(Theme.FONT_BODY);
            gbc.gridx = 1;
            gbc.weightx = 0.75;
            body.add(value, gbc);
        }

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createNoteCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Theme.BG_CARD, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel heading = new JLabel("Catatan");
        heading.setForeground(Theme.ACCENT);
        heading.setFont(Theme.FONT_HEADER);

        JLabel note = new JLabel("Tab ini dibuat sebagai profil asli untuk identitas tugas, bukan meniru desain teman sekelas.");
        note.setForeground(Theme.TEXT_PRIMARY);
        note.setFont(Theme.FONT_BODY);

        card.add(heading, BorderLayout.NORTH);
        card.add(note, BorderLayout.CENTER);
        return card;
    }

    private void copyToClipboard(String value) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);
    }

    private void openLink(String url) {
        if (!Desktop.isDesktopSupported()) {
            return;
        }

        try {
            Desktop.getDesktop().browse(java.net.URI.create(url));
        } catch (java.io.IOException | SecurityException ignored) {
        }
    }

    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.GradientPaint paint = new java.awt.GradientPaint(
                0, 0, new Color(40, 43, 68),
                getWidth(), getHeight(), new Color(29, 31, 49)
            );
            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

            g2.setColor(new Color(137, 180, 250, 35));
            g2.fillOval(getWidth() - 160, -40, 180, 180);
            g2.dispose();
        }
    }
}