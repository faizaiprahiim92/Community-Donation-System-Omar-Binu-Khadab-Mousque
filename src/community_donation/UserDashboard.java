package community_donation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.Timer;

/**
 *
 * @author HP
 */
public class UserDashboard extends javax.swing.JFrame {
    private int userId;
    private Timer clockTimer;
    private Timer refreshTimer;
    private JPanel welcomeSection;
    private JPanel statCard4;
    private JPanel aboutSection;
    private JPanel activitiesSection;
    private JPanel announcementsSection;
    private JPanel actList;
    private JLabel cardValue4;
    private JLabel lblMosqueSubtitle;
    private JLabel lblSystemStatus;
    private JLabel lblRegisteredMembers;
    private JLabel lblLastUpdated;
    private JPanel avatarContainer;
    private javax.swing.JScrollPane scrollPane;

    private static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 2 + 1, radius / 2 + 1, radius / 2 + 1, radius / 2 + 1);
        }
    }

    public UserDashboard(int userId, String fullName) {

        initComponents();

        this.userId = userId;

        setTitle("Community Donation System - User Dashboard");
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        // =============================================
        // HEADER - Built programmatically to override .form layout
        // =============================================
        initializeCustomHeader(fullName);

        // =============================================
        // SIDEBAR STYLING (with rounded buttons + icons)
        // =============================================
        jPanel1.setBackground(new Color(15, 23, 42));

        String[][] buttonConfig = {
            {"  Dashboard", "DashboardBTN"},
            {"  Donate", "DonateBtn"},
            {"  View Items", "temsBtn"},
            {"  My Donations", "MyDonationsBtn"},
            {"  Change Password", "btnChangePass"},
            {"  Logout", "LogoutBtn"}
        };
        String[] iconFiles = {
            "Images/dashboard.png",
            "Images/donate.png",
            "Images/view_items.png",
            "Images/My Donations.png",
            "Images/Change Password.png",
            "Images/Logout.png"
        };
        JButton[] sideButtons = {DashboardBTN, DonateBtn, temsBtn, MyDonationsBtn, btnChangePass, LogoutBtn};

        Color btnNormal = new Color(30, 41, 59);
        Color btnHover = new Color(51, 65, 85);
        Color btnActive = new Color(59, 130, 246);

        for (int i = 0; i < sideButtons.length; i++) {
            JButton btn = sideButtons[i];
            btn.setText(buttonConfig[i][0]);
            btn.setBackground(btnNormal);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setVerticalTextPosition(SwingConstants.CENTER);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 15));
            try {
                ImageIcon menuIcon = new ImageIcon(getClass().getResource(iconFiles[i]));
                Image scaledMenuIcon = menuIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(scaledMenuIcon));
                btn.setIconTextGap(12);
            } catch (Exception e) {
                System.out.println("Menu icon not found: " + iconFiles[i]);
            }
            final Color hov = btnHover;
            final Color norm = btnNormal;
            final Color act = btnActive;
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!btn.getBackground().equals(act)) {
                        btn.setBackground(hov);
                    }
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!btn.getBackground().equals(act)) {
                        btn.setBackground(norm);
                    }
                }
            });
        }

        resetButtons();
        DashboardBTN.setBackground(btnActive);

        // =============================================
        // MAIN CONTENT PANEL
        // =============================================
        pnlMain.setLayout(null);
        pnlMain.setBackground(new Color(245, 247, 251));

        // Wrap pnlMain in a JScrollPane for small screens
        scrollPane = new javax.swing.JScrollPane(pnlMain);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(245, 247, 251));
        getContentPane().remove(pnlMain);
        getContentPane().add(scrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 65, 1136, 703));

        lblWelcome3.setVisible(false);
        lblWelcome5.setVisible(false);
        jPanel8.setVisible(false);

        // =============================================
        // WELCOME SECTION (Two-Column Layout)
        // =============================================
        welcomeSection = new JPanel(null);
        welcomeSection.setOpaque(false);

        JPanel welcomeCard = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        welcomeCard.setBackground(Color.WHITE);
        welcomeCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(10, 22, 10, 22)
        ));

        JLabel wTitle = new JLabel("Welcome, " + fullName);
        wTitle.setBounds(22, 10, 500, 30);
        wTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        wTitle.setForeground(new Color(30, 58, 138));

        JLabel wSubtitle = new JLabel("Thank you for being part of our community.");
        wSubtitle.setBounds(22, 42, 480, 18);
        wSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        wSubtitle.setForeground(new Color(100, 116, 139));

        JLabel wDesc = new JLabel("<html>We appreciate your generous contributions.<br>Your donations help families in need.</html>");
        wDesc.setBounds(22, 62, 440, 36);
        wDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        wDesc.setForeground(new Color(148, 163, 184));
        wDesc.setVerticalAlignment(SwingConstants.TOP);

        welcomeCard.add(wTitle);
        welcomeCard.add(wSubtitle);
        welcomeCard.add(wDesc);

        JPanel bannerImagePanel = new JPanel() {
            private Image bannerImg;
            {
                try {
                    bannerImg = new ImageIcon(getClass().getResource("Images/Welcome Banner Illustration.png")).getImage();
                } catch (Exception e) {
                    System.out.println("Banner image not found: " + e.getMessage());
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                RoundRectangle2D.Float roundedRect = new RoundRectangle2D.Float(0, 0, w, h, 16, 16);

                g2.setColor(new Color(0, 0, 0, 20));
                g2.fill(new RoundRectangle2D.Float(2, 3, w - 2, h - 2, 16, 16));

                g2.setClip(roundedRect);
                g2.setColor(new Color(240, 245, 255));
                g2.fill(roundedRect);

                if (bannerImg != null) {
                    int imgW = bannerImg.getWidth(null);
                    int imgH = bannerImg.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        double scaleX = (double) w / imgW;
                        double scaleY = (double) h / imgH;
                        double scale = Math.max(scaleX, scaleY);
                        int scaledW = (int) (imgW * scale);
                        int scaledH = (int) (imgH * scale);
                        int offsetX = (w - scaledW) / 2;
                        int offsetY = (h - scaledH) / 2;
                        g2.drawImage(bannerImg, offsetX, offsetY, scaledW, scaledH, this);
                    }
                }
                g2.dispose();
            }
        };
        bannerImagePanel.setOpaque(false);

        welcomeSection.add(welcomeCard);
        welcomeSection.add(bannerImagePanel);
        pnlMain.add(welcomeSection);

        // =============================================
        // STAT CARDS (4 cards in one row with colored icons)
        // =============================================
        java.util.List<JPanel> statCards = new java.util.ArrayList<>();

        JPanel card1 = createStatCard(new Color(59, 130, 246), "Total Donations", lblWelcome6, "Items Donated", "Images/donate.png");
        jPanel4 = card1;
        statCards.add(card1);
        pnlMain.add(card1);

        JPanel card2 = createStatCard(new Color(34, 197, 94), "My Donations", lblWelcome9, "Items Donated", "Images/My Donations.png");
        jPanel5 = card2;
        statCards.add(card2);
        pnlMain.add(card2);

        JPanel card3 = createStatCard(new Color(139, 92, 246), "Available Items", lblWelcome12, "Items Available", "Images/view_items.png");
        jPanel6 = card3;
        statCards.add(card3);
        pnlMain.add(card3);

        cardValue4 = new JLabel("0");
        JPanel card4 = createStatCard(new Color(249, 115, 22), "Total Users", cardValue4, "Registered", "Images/User Avatar.png");
        statCard4 = card4;
        statCards.add(card4);
        pnlMain.add(card4);

        for (JPanel card : statCards) {
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(180, 190, 210), 14),
                        BorderFactory.createEmptyBorder(7, 14, 7, 14)
                    ));
                    card.setLocation(card.getX(), card.getY() - 3);
                    card.repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(226, 232, 240), 14),
                        BorderFactory.createEmptyBorder(7, 14, 7, 14)
                    ));
                    card.setLocation(card.getX(), card.getY() + 3);
                    card.repaint();
                }
            });
        }

        // =============================================
        // LATEST ACTIVITIES PANEL
        // =============================================
        activitiesSection = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        activitiesSection.setBackground(Color.WHITE);
        activitiesSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JPanel actHeader = new JPanel(new BorderLayout());
        actHeader.setOpaque(false);
        actHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 4, 20));
        JLabel actTitle = new JLabel("Latest Activities");
        actTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        actTitle.setForeground(new Color(30, 41, 59));
        try {
            ImageIcon actTitleIcon = new ImageIcon(getClass().getResource("Images/Latest Activities.png"));
            Image scaledActTitleIcon = actTitleIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            actTitle.setIcon(new ImageIcon(scaledActTitleIcon));
            actTitle.setIconTextGap(8);
        } catch (Exception e) {
            System.out.println("Latest Activities icon not found");
        }
        actHeader.add(actTitle, BorderLayout.WEST);
        activitiesSection.add(actHeader, BorderLayout.NORTH);

        actList = new JPanel();
        actList.setLayout(new javax.swing.BoxLayout(actList, javax.swing.BoxLayout.Y_AXIS));
        actList.setOpaque(false);
        actList.setBorder(BorderFactory.createEmptyBorder(2, 20, 8, 20));

        loadActivities(actList);
        activitiesSection.add(actList, BorderLayout.CENTER);
        pnlMain.add(activitiesSection);

        // =============================================
        // ANNOUNCEMENTS PANEL
        // =============================================
        announcementsSection = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        announcementsSection.setBackground(Color.WHITE);
        announcementsSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel annImageLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(240, 245, 255));
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (getIcon() != null) {
                    int iw = ((ImageIcon) getIcon()).getIconWidth();
                    int ih = ((ImageIcon) getIcon()).getIconHeight();
                    if (iw > 0 && ih > 0) {
                        double sx = (double) getWidth() / iw;
                        double sy = (double) getHeight() / ih;
                        double sc = Math.max(sx, sy);
                        int sw = (int)(iw * sc);
                        int sh = (int)(ih * sc);
                        g2.drawImage(((ImageIcon) getIcon()).getImage(),
                            (getWidth() - sw) / 2, (getHeight() - sh) / 2, sw, sh, this);
                    }
                }
                g2.dispose();
            }
        };
        annImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        annImageLabel.setVerticalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon annIcon = new ImageIcon(getClass().getResource("Images/Announcements Illustration.png"));
            annImageLabel.setIcon(annIcon);
        } catch (Exception e) {
            System.out.println("Announcements image not found: " + e.getMessage());
        }

        JPanel annTextPanel = new JPanel();
        annTextPanel.setLayout(new javax.swing.BoxLayout(annTextPanel, javax.swing.BoxLayout.Y_AXIS));
        annTextPanel.setBackground(Color.WHITE);
        annTextPanel.setBorder(BorderFactory.createEmptyBorder(38, 4, 10, 4));

        JLabel annHeader = new JLabel("Announcements");
        annHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        annHeader.setForeground(new Color(30, 58, 138));
        annHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        try {
            ImageIcon annTitleIcon = new ImageIcon(getClass().getResource("Images/Announcements.png"));
            Image scaledAnnTitleIcon = annTitleIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            annHeader.setIcon(new ImageIcon(scaledAnnTitleIcon));
            annHeader.setIconTextGap(8);
        } catch (Exception e) {
            System.out.println("Announcements icon not found");
        }

        JLabel annSpacer = new JLabel(" ");
        annSpacer.setFont(new Font("Segoe UI", Font.PLAIN, 4));

        JLabel annDesc = new JLabel("<html><div style='line-height: 1.4'>Stay updated with the latest announcements from Omar Bin Al-Khattab Mosque.</div></html>");
        annDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        annDesc.setForeground(new Color(71, 85, 105));
        annDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        annTextPanel.add(annHeader);
        annTextPanel.add(annSpacer);
        annTextPanel.add(annDesc);

        lblSystemStatus = new JLabel("System Status: Active");
        lblSystemStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSystemStatus.setForeground(new Color(30, 58, 138));
        lblSystemStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblRegisteredMembers = new JLabel("Registered Members: 0");
        lblRegisteredMembers.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRegisteredMembers.setForeground(new Color(71, 85, 105));
        lblRegisteredMembers.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLastUpdated = new JLabel("Last Updated: --");
        lblLastUpdated.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLastUpdated.setForeground(new Color(71, 85, 105));
        lblLastUpdated.setAlignmentX(Component.LEFT_ALIGNMENT);

        annTextPanel.add(lblSystemStatus);
        annTextPanel.add(Box.createVerticalStrut(4));
        annTextPanel.add(lblRegisteredMembers);
        annTextPanel.add(Box.createVerticalStrut(4));
        annTextPanel.add(lblLastUpdated);

        announcementsSection.add(annImageLabel);
        announcementsSection.add(annTextPanel);
        pnlMain.add(announcementsSection);

        // =============================================
        // ABOUT MOSQUE (Two-Column: Image + Text)
        // =============================================
        aboutSection = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        aboutSection.setBackground(Color.WHITE);
        aboutSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel mosqueImgLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(240, 245, 255));
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (getIcon() != null) {
                    int imgW = ((ImageIcon) getIcon()).getIconWidth();
                    int imgH = ((ImageIcon) getIcon()).getIconHeight();
                    if (imgW > 0 && imgH > 0) {
                        double scaleX = (double) getWidth() / imgW;
                        double scaleY = (double) getHeight() / imgH;
                        double scale = Math.max(scaleX, scaleY);
                        int sw = (int)(imgW * scale);
                        int sh = (int)(imgH * scale);
                        g2.drawImage(((ImageIcon) getIcon()).getImage(),
                            (getWidth() - sw) / 2, (getHeight() - sh) / 2, sw, sh, this);
                    }
                }
                g2.dispose();
            }
        };
        mosqueImgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mosqueImgLabel.setVerticalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon mosqueIcon = new ImageIcon(getClass().getResource("Images/sawirka1.png"));
            mosqueImgLabel.setIcon(mosqueIcon);
        } catch (Exception e) {
            System.out.println("Mosque image not found: " + e.getMessage());
        }

        JPanel mosqueTextPanel = new JPanel();
        mosqueTextPanel.setLayout(new javax.swing.BoxLayout(mosqueTextPanel, javax.swing.BoxLayout.Y_AXIS));
        mosqueTextPanel.setBackground(Color.WHITE);
        mosqueTextPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel mTitle = new JLabel("About Omar Bin Al-Khattab Mosque");
        mTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mTitle.setForeground(new Color(30, 58, 138));
        mTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel mSpacer = new JLabel(" ");
        mSpacer.setFont(new Font("Segoe UI", Font.PLAIN, 4));

        JLabel mDesc = new JLabel("<html><div style='line-height: 1.4'>Omar Bin Al-Khattab Mosque is located in Dharkenley District, Hoosh area, Mogadishu, Somalia.<br><br>The mosque provides daily prayers, Quran education and charity programs, food distribution and community support services.<br><br>Our Community Donation System helps donors contribute food, clothes, books and essential items to families in need.</div></html>");
        mDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        mDesc.setForeground(new Color(71, 85, 105));
        mDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        mosqueTextPanel.add(mTitle);
        mosqueTextPanel.add(mSpacer);
        mosqueTextPanel.add(mDesc);

        aboutSection.add(mosqueImgLabel);
        aboutSection.add(mosqueTextPanel);
        pnlMain.add(aboutSection);

        // =============================================
        // FOOTER
        // =============================================
        JPanel footerPanel = new JPanel(new java.awt.BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));

        javax.swing.JSeparator footerSep = new javax.swing.JSeparator();
        footerSep.setForeground(new Color(226, 232, 240));
        footerPanel.add(footerSep, BorderLayout.NORTH);

        JLabel footerText = new JLabel("\u00A9 2026 Community Donation System  \u2502  Omar Bin Al-Khattab Mosque  \u2502  All Rights Reserved", SwingConstants.CENTER);
        footerText.setForeground(new Color(148, 163, 184));
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerText.setAlignmentX(Component.CENTER_ALIGNMENT);
        footerText.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        footerPanel.add(footerText, BorderLayout.CENTER);

        pnlMain.add(footerPanel);

        // =============================================
        // LAYOUT ALL COMPONENTS
        // =============================================
        layoutFrame();

        getContentPane().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutFrame();
            }
        });

        loadCurrentDateTime();
        loadDashboardStatistics();
        loadSystemInfo();
        refreshDashboard();
    }

    private void initializeCustomHeader(String fullName) {
        jPanel3.removeAll();
        jPanel3.setLayout(null);
        jPanel3.setBackground(new Color(30, 58, 138));

        // ---- LOGO ----
        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(15, 12, 40, 40);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) {
            logoLabel.setIcon(null);
        }
        jPanel3.add(logoLabel);

        // ---- TITLE + SUBTITLE (next to logo) ----
        lblWelcome1.setText("Community Donation System");
        lblWelcome1.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblWelcome1.setForeground(Color.WHITE);
        lblWelcome1.setBounds(62, 10, 400, 28);

        lblMosqueSubtitle = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosqueSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMosqueSubtitle.setForeground(new Color(147, 197, 253));
        lblMosqueSubtitle.setBounds(62, 38, 400, 20);

        jPanel3.add(lblWelcome1);
        jPanel3.add(lblMosqueSubtitle);

        // ---- CIRCULAR AVATAR + USERNAME + ROLE ----
        avatarContainer = new JPanel(new BorderLayout(10, 0));
        avatarContainer.setOpaque(false);

        JLabel avatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setClip(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.setColor(new Color(59, 130, 246));
                g2.fillOval(0, 0, getWidth(), getHeight());
                if (getIcon() != null) {
                    g2.drawImage(((ImageIcon) getIcon()).getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                g2.setColor(new Color(255, 255, 255, 80));
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                g2.dispose();
            }
        };
        avatarLabel.setPreferredSize(new Dimension(50, 50));
        try {
            ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/Default User Avatar..png"));
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } catch (Exception e) {
            try {
                ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/Default User Avatar.png"));
                Image scaledAvatar = avatarIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledAvatar));
            } catch (Exception e2) {
                System.out.println("Avatar not found: " + e2.getMessage());
            }
        }

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new javax.swing.BoxLayout(userInfoPanel, javax.swing.BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel(fullName);
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel lblRole = new JLabel("Community Member");
        lblRole.setForeground(new Color(147, 197, 253));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userInfoPanel.add(lblUsername);
        userInfoPanel.add(lblRole);

        avatarContainer.add(avatarLabel, BorderLayout.WEST);
        avatarContainer.add(userInfoPanel, BorderLayout.CENTER);
        jPanel3.add(avatarContainer);

        // ---- DATE / TIME CARD ----
        jPanel7.removeAll();
        jPanel7.setBackground(Color.WHITE);
        jPanel7.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(229, 231, 235), 12),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        jPanel7.setOpaque(true);

        java.awt.GridBagLayout gbl = new java.awt.GridBagLayout();
        jPanel7.setLayout(gbl);
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.anchor = java.awt.GridBagConstraints.WEST;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;

        try {
            ImageIcon calIcon = new ImageIcon(getClass().getResource("Images/Calendar.png"));
            Image scaledCal = calIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
            lblWelcome16.setIcon(new ImageIcon(scaledCal));
        } catch (Exception e) {
            System.out.println("Calendar icon not found");
        }
        lblWelcome16.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome16.setForeground(new Color(30, 58, 138));
        lblWelcome16.setIconTextGap(8);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.insets = new java.awt.Insets(0, 0, 6, 0);
        jPanel7.add(lblWelcome16, gbc);

        try {
            ImageIcon clockIcon = new ImageIcon(getClass().getResource("Images/Clock.png"));
            Image scaledClock = clockIcon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
            lblWelcome17.setIcon(new ImageIcon(scaledClock));
        } catch (Exception e) {
            System.out.println("Clock icon not found");
        }
        lblWelcome17.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblWelcome17.setForeground(new Color(71, 85, 105));
        lblWelcome17.setIconTextGap(8);
        gbc.gridy = 1;
        gbc.insets = new java.awt.Insets(0, 0, 0, 0);
        jPanel7.add(lblWelcome17, gbc);

        jPanel3.add(jPanel7);

        // Hide the old .form labels
        lblWelcome2.setVisible(false);
        lblWelcome.setVisible(false);
    }

    private void layoutFrame() {
        int fw = getContentPane().getWidth();
        int fh = getContentPane().getHeight();
        if (fw <= 0 || fh <= 0) return;

        int headerH = 65;
        int sidebarW = 230;

        // ---- HEADER ----
        jPanel3.setBounds(0, 0, fw, headerH);

        // ---- SIDEBAR ----
        jPanel1.setBounds(0, headerH, sidebarW, fh - headerH);

        // ---- MAIN CONTENT (scroll pane or pnlMain) ----
        int mainW = fw - sidebarW;
        int mainH = fh - headerH;
        if (scrollPane != null) {
            scrollPane.setBounds(sidebarW, headerH, mainW, mainH);
        } else {
            pnlMain.setBounds(sidebarW, headerH, mainW, mainH);
        }

        // ---- HEADER OVERLAYS (position inside jPanel3) ----
        lblMosqueSubtitle.setBounds(70, 44, 400, 20);

        int dateCardW = 230;
        int dateCardH = 56;
        int rightPad = 20;
        jPanel7.setBounds(fw - dateCardW - rightPad, 8, dateCardW, dateCardH);

        int avatarW = 280;
        avatarContainer.setBounds(fw - dateCardW - rightPad - 10 - avatarW, 8, avatarW, 50);

        // ---- INTERNALS OF pnlMain ----
        layoutMainContent();
    }

    private void layoutMainContent() {
        int pw = pnlMain.getWidth();
        int ph = scrollPane != null ? scrollPane.getViewport().getHeight() : pnlMain.getHeight();
        if (pw <= 0 || ph <= 0) return;

        int pad = 18;
        int headerGap = 20;
        int welcomeH = 115;
        int statCardH = 72;
        int gap = 8;
        int totalCardW = pw - pad * 2;

        // ---- WELCOME SECTION (20px below header, two-column: 35% / 65%) ----
        int welcomeY = pad + headerGap;
        welcomeSection.setBounds(pad, welcomeY, totalCardW, welcomeH);

        int leftW = (int)(totalCardW * 0.35);
        int rightW = totalCardW - leftW - 8;
        welcomeSection.getComponent(0).setBounds(0, 0, leftW, welcomeH);
        welcomeSection.getComponent(1).setBounds(leftW + 8, 0, rightW, welcomeH);

        // ---- STAT CARDS ROW (4 equal cards) ----
        int cardY = welcomeY + welcomeH + gap;
        int cardGap = 8;
        int cardW = (totalCardW - cardGap * 3) / 4;
        jPanel4.setBounds(pad, cardY, cardW, statCardH);
        jPanel5.setBounds(pad + (cardW + cardGap), cardY, cardW, statCardH);
        jPanel6.setBounds(pad + (cardW + cardGap) * 2, cardY, cardW, statCardH);
        statCard4.setBounds(pad + (cardW + cardGap) * 3, cardY, cardW, statCardH);

        // ---- ACTIVITIES + ANNOUNCEMENTS (58% / 42%, same height) ----
        int row2Y = cardY + statCardH + gap;
        int row2H = 182;
        int actW = (int)(totalCardW * 0.58);
        int annW = totalCardW - actW - gap;
        activitiesSection.setBounds(pad, row2Y, actW, row2H);
        announcementsSection.setBounds(pad + actW + gap, row2Y, annW, row2H);

        // Announcements internal: image left, text right (mirrors About section)
        if (announcementsSection.getComponentCount() > 0) {
            int annPad = 15;
            int annImgSize = 120;
            int annGap = 10;
            int annInnerH = row2H - annPad * 2;
            int annImgY = annPad + (annInnerH - annImgSize) / 2;
            announcementsSection.getComponent(0).setBounds(annPad, annImgY, annImgSize, annImgSize);
            int annTxtX = annPad + annImgSize + annGap;
            int annTxtW = annW - annTxtX - annPad;
            announcementsSection.getComponent(1).setBounds(annTxtX, 0, annTxtW, row2H);
        }

        // ---- ABOUT MOSQUE (image 100x100, vertically centered) ----
        int aboutY = row2Y + row2H + gap;
        int aboutH = 125;
        aboutSection.setBounds(pad, aboutY, totalCardW, aboutH);

        int imgW = 100;
        int imgY = (aboutH - imgW) / 2;
        int txtY = (aboutH - 100) / 2;
        aboutSection.getComponent(0).setBounds(0, imgY, imgW, imgW);
        aboutSection.getComponent(1).setBounds(imgW, 0, totalCardW - imgW, aboutH);

        // ---- FOOTER (20px below About, always visible, never overlapping) ----
        int footerH = 30;
        int footerY = aboutY + aboutH + 35;
        int maxFooterBottom = footerY + footerH;
        if (maxFooterBottom > ph - pad) {
            footerY = ph - pad - footerH;
        }

        pnlMain.getComponent(pnlMain.getComponentCount() - 1).setBounds(pad, footerY, totalCardW, footerH);

        // ---- SET pnlMain preferred height for scroll ----
        int totalH = footerY + footerH + pad;
        pnlMain.setPreferredSize(new Dimension(pw, totalH));
    }

    private JPanel createStatCard(Color iconColor, String title, JLabel valueLabel, String subtitle, String iconFile) {
        JPanel card = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel();
        iconLabel.setPreferredSize(new Dimension(48, 48));
        iconLabel.setMinimumSize(new Dimension(48, 48));
        iconLabel.setMaximumSize(new Dimension(48, 48));
        iconLabel.setOpaque(false);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon rawIcon = new ImageIcon(getClass().getResource(iconFile));
            Image scaledIcon = rawIcon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(scaledIcon));
        } catch (Exception e) {
            System.out.println("Stat card icon not found: " + iconFile);
            final Color ic = iconColor;
            iconLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 25));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.setColor(ic);
                    g2.fillOval(4, 4, getWidth() - 8, getHeight() - 8);
                    g2.dispose();
                }
            };
            iconLabel.setPreferredSize(new Dimension(48, 48));
            iconLabel.setOpaque(false);
        }

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(30, 58, 138));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subLabel.setForeground(new Color(148, 163, 184));

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        textPanel.add(subLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        lblWelcome1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        DashboardBTN = new javax.swing.JButton();
        DonateBtn = new javax.swing.JButton();
        temsBtn = new javax.swing.JButton();
        MyDonationsBtn = new javax.swing.JButton();
        LogoutBtn = new javax.swing.JButton();
        btnChangePass = new javax.swing.JButton();
        lblWelcome2 = new javax.swing.JLabel();
        pnlMain = new javax.swing.JPanel();
        lblWelcome3 = new javax.swing.JLabel();
        lblWelcome5 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lblWelcome4 = new javax.swing.JLabel();
        lblWelcome6 = new javax.swing.JLabel();
        lblWelcome7 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        lblWelcome8 = new javax.swing.JLabel();
        lblWelcome9 = new javax.swing.JLabel();
        lblWelcome10 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblWelcome11 = new javax.swing.JLabel();
        lblWelcome12 = new javax.swing.JLabel();
        lblWelcome13 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        lblWelcome14 = new javax.swing.JLabel();
        lblWelcome15 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        lblWelcome16 = new javax.swing.JLabel();
        lblWelcome17 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Community Donation System - User Dashboard");
        setBackground(new java.awt.Color(245, 247, 251));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        // ====================== HEADER (80px) ======================
        jPanel3.setBackground(new java.awt.Color(30, 58, 138));
        jPanel3.setPreferredSize(new java.awt.Dimension(0, 80));

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblWelcome.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome.setText("");

        lblWelcome1.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblWelcome1.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome1.setText("Community Donation System");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome1)
                .addContainerGap(820, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblWelcome1))
                .addGap(18, 18, 18))
        );

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 2000, 80));

        // ====================== SIDEBAR ======================
        jPanel1.setBackground(new java.awt.Color(15, 23, 42));

        DashboardBTN.setBackground(new java.awt.Color(30, 41, 59));
        DashboardBTN.setFont(new java.awt.Font("Segoe UI", 0, 15));
        DashboardBTN.setForeground(new java.awt.Color(255, 255, 255));
        DashboardBTN.setText("  Dashboard");
        DashboardBTN.setBorderPainted(false);
        DashboardBTN.setFocusPainted(false);
        DashboardBTN.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        DashboardBTN.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DashboardBTNActionPerformed(evt);
            }
        });

        DonateBtn.setBackground(new java.awt.Color(30, 41, 59));
        DonateBtn.setFont(new java.awt.Font("Segoe UI", 0, 15));
        DonateBtn.setForeground(new java.awt.Color(255, 255, 255));
        DonateBtn.setText("  Donate");
        DonateBtn.setBorderPainted(false);
        DonateBtn.setFocusPainted(false);
        DonateBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        DonateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DonateBtnActionPerformed(evt);
            }
        });

        temsBtn.setBackground(new java.awt.Color(30, 41, 59));
        temsBtn.setFont(new java.awt.Font("Segoe UI", 0, 15));
        temsBtn.setForeground(new java.awt.Color(255, 255, 255));
        temsBtn.setText("  View Items");
        temsBtn.setBorderPainted(false);
        temsBtn.setFocusPainted(false);
        temsBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        temsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                temsBtnActionPerformed(evt);
            }
        });

        MyDonationsBtn.setBackground(new java.awt.Color(30, 41, 59));
        MyDonationsBtn.setFont(new java.awt.Font("Segoe UI", 0, 15));
        MyDonationsBtn.setForeground(new java.awt.Color(255, 255, 255));
        MyDonationsBtn.setText("  My Donations");
        MyDonationsBtn.setBorderPainted(false);
        MyDonationsBtn.setFocusPainted(false);
        MyDonationsBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MyDonationsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MyDonationsBtnActionPerformed(evt);
            }
        });

        LogoutBtn.setBackground(new java.awt.Color(30, 41, 59));
        LogoutBtn.setFont(new java.awt.Font("Segoe UI", 0, 15));
        LogoutBtn.setForeground(new java.awt.Color(255, 255, 255));
        LogoutBtn.setText("  Logout");
        LogoutBtn.setBorderPainted(false);
        LogoutBtn.setFocusPainted(false);
        LogoutBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LogoutBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LogoutBtnActionPerformed(evt);
            }
        });

        btnChangePass.setBackground(new java.awt.Color(30, 41, 59));
        btnChangePass.setFont(new java.awt.Font("Segoe UI", 0, 15));
        btnChangePass.setForeground(new java.awt.Color(255, 255, 255));
        btnChangePass.setText("  Change Password");
        btnChangePass.setBorderPainted(false);
        btnChangePass.setFocusPainted(false);
        btnChangePass.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnChangePass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChangePassActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(DashboardBTN, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(DonateBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(temsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(MyDonationsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(LogoutBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnChangePass, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(DashboardBTN, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(DonateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(temsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(MyDonationsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnChangePass, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(LogoutBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(299, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 230, 1000));

        // ====================== USER INFO (hidden, replaced by avatar) ======================
        lblWelcome2.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWelcome2.setForeground(new java.awt.Color(255, 255, 255));
        lblWelcome2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        getContentPane().add(lblWelcome2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1500, 10, 450, 55));

        // ====================== MAIN CONTENT ======================
        pnlMain.setBackground(new java.awt.Color(245, 247, 251));

        lblWelcome3.setFont(new java.awt.Font("Segoe UI", 1, 24));
        lblWelcome3.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome3.setText("Welcome");

        lblWelcome5.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWelcome5.setForeground(new java.awt.Color(100, 116, 139));
        lblWelcome5.setText("Thank you for being part of our community");

        // ---------- STAT CARD 1 ----------
        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome4.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblWelcome4.setForeground(new java.awt.Color(100, 116, 139));
        lblWelcome4.setText("Total Donations");

        lblWelcome6.setFont(new java.awt.Font("Segoe UI", 1, 32));
        lblWelcome6.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome6.setText("0");

        lblWelcome7.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblWelcome7.setForeground(new java.awt.Color(148, 163, 184));
        lblWelcome7.setText("Items Donated");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWelcome4)
                    .addComponent(lblWelcome6)
                    .addComponent(lblWelcome7))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(lblWelcome4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblWelcome6, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ---------- STAT CARD 2 ----------
        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome8.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblWelcome8.setForeground(new java.awt.Color(100, 116, 139));
        lblWelcome8.setText("My Donations");

        lblWelcome9.setFont(new java.awt.Font("Segoe UI", 1, 32));
        lblWelcome9.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome9.setText("0");

        lblWelcome10.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblWelcome10.setForeground(new java.awt.Color(148, 163, 184));
        lblWelcome10.setText("Items Donated");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWelcome8)
                    .addComponent(lblWelcome9)
                    .addComponent(lblWelcome10))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(lblWelcome8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblWelcome9, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome10)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ---------- STAT CARD 3 ----------
        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome11.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblWelcome11.setForeground(new java.awt.Color(100, 116, 139));
        lblWelcome11.setText("Available Items");

        lblWelcome12.setFont(new java.awt.Font("Segoe UI", 1, 32));
        lblWelcome12.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome12.setText("0");

        lblWelcome13.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblWelcome13.setForeground(new java.awt.Color(148, 163, 184));
        lblWelcome13.setText("Items Available");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWelcome11)
                    .addComponent(lblWelcome12)
                    .addComponent(lblWelcome13))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(lblWelcome11, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblWelcome12, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome13)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ---------- ABOUT MOSQUE ----------
        jPanel8.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome14.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblWelcome14.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome14.setText("About Omar Bin Al-Khattab Mosque");

        lblWelcome15.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWelcome15.setForeground(new java.awt.Color(71, 85, 105));
        lblWelcome15.setText("<html>Omar Bin Al-Khattab Mosque is located in Dharkenley District, Hoosh area, Mogadishu, Somalia.<br>The mosque provides daily prayers, Quran education and community services.</html>");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWelcome14)
                    .addComponent(lblWelcome15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome14, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome15, javax.swing.GroupLayout.DEFAULT_SIZE, 60, Short.MAX_VALUE)
                .addContainerGap())
        );

        // ---------- DATE / TIME ----------
        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome16.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblWelcome16.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome16.setText("Date: 00/00/2026");

        lblWelcome17.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblWelcome17.setForeground(new java.awt.Color(71, 85, 105));
        lblWelcome17.setText("Time: 00:00");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWelcome16)
                    .addComponent(lblWelcome17))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblWelcome17)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(pnlMain, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 80, 1770, 1000));
        pnlMain.getAccessibleContext().setAccessibleDescription("");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void DashboardBTNActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DashboardBTNActionPerformed
        resetButtons();
        DashboardBTN.setBackground(new Color(52, 152, 219));
    }//GEN-LAST:event_DashboardBTNActionPerformed

    private void DonateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DonateBtnActionPerformed
        resetButtons();
        DonateBtn.setBackground(new Color(52, 152, 219));
        DonateForm v = new DonateForm(userId);
        v.setVisible(true);
    }//GEN-LAST:event_DonateBtnActionPerformed

    private void temsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_temsBtnActionPerformed
        resetButtons();
        ViewItemsForm v = new ViewItemsForm();
        v.setVisible(true);
        temsBtn.setBackground(new Color(52, 152, 219));
    }//GEN-LAST:event_temsBtnActionPerformed

    private void MyDonationsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MyDonationsBtnActionPerformed
        resetButtons();
        MyDonationsBtn.setBackground(new Color(52, 152, 219));
        new userDonationsFrom(userId).setVisible(true);
    }//GEN-LAST:event_MyDonationsBtnActionPerformed

    private void LogoutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutBtnActionPerformed
        resetButtons();
        new LOGINFORM().setVisible(true);
        dispose();
    }//GEN-LAST:event_LogoutBtnActionPerformed

    private void btnChangePassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePassActionPerformed
        resetButtons();
        btnChangePass.setBackground(new Color(52, 152, 219));
        new ChangePasswordForm().setVisible(true);
    }//GEN-LAST:event_btnChangePassActionPerformed

    private void loadDashboardStatistics() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    lblWelcome6.setText(String.valueOf(rs.getInt(1)));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM donations WHERE user_id=?")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        lblWelcome9.setText(String.valueOf(rs.getInt(1)));
                    }
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items WHERE status='Open'");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    lblWelcome12.setText(String.valueOf(rs.getInt(1)));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    cardValue4.setText(String.valueOf(rs.getInt(1)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading dashboard: " + e.getMessage());
        }
    }

    private void loadActivities(JPanel container) {
        container.removeAll();
        String[][] activities = null;
        int count = 0;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(
                 "SELECT d.message, i.item_name, d.date, u.full_name " +
                 "FROM donations d " +
                 "INNER JOIN items i ON d.item_id = i.item_id " +
                 "INNER JOIN users u ON d.user_id = u.user_id " +
                  "ORDER BY d.date DESC LIMIT 2");
             ResultSet rs = pst.executeQuery()) {
            String[][] tmp = new String[2][4];
            while (rs.next() && count < 2) {
                tmp[count][0] = rs.getString("item_name");
                tmp[count][1] = rs.getString("full_name") + " donated to " + rs.getString("item_name");
                java.sql.Timestamp ts = rs.getTimestamp("date");
                if (ts != null) {
                    long diff = System.currentTimeMillis() - ts.getTime();
                    long mins = diff / 60000;
                    long hrs = mins / 60;
                    long days = hrs / 24;
                    if (days > 0) tmp[count][2] = days + "d ago";
                    else if (hrs > 0) tmp[count][2] = hrs + "h ago";
                    else if (mins > 0) tmp[count][2] = mins + "m ago";
                    else tmp[count][2] = "Just now";
                } else {
                    tmp[count][2] = "";
                }
                count++;
            }
            if (count > 0) {
                activities = new String[count][];
                for (int i = 0; i < count; i++) {
                    activities[i] = new String[]{tmp[i][0], tmp[i][1], tmp[i][2]};
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (activities == null || activities.length == 0) {
            activities = new String[][]{
                {"No Activity", "No recent donations found", "—"},
                {"", "Start donating to see activity here", ""}
            };
        }

        final String[][] data = activities;
        final String[][] colors = {
            {"34, 197, 94"}, {"59, 130, 246"}
        };
        final String[] icons = {"\uD83C\uDF5D", "\uD83D\uDC55"};

        for (int idx = 0; idx < data.length; idx++) {
            final int i = idx;
            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

            final String[] rgb = colors[i % colors.length][0].split(",");
            final int cr = Integer.parseInt(rgb[0].trim());
            final int cg = Integer.parseInt(rgb[1].trim());
            final int cb = Integer.parseInt(rgb[2].trim());
            JLabel actIcon = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int size = Math.min(getWidth(), getHeight());
                    g2.setColor(new Color(cr, cg, cb, 25));
                    g2.fillOval(0, 0, size, size);
                    g2.setColor(new Color(cr, cg, cb));
                    g2.fillOval(3, 3, size - 6, size - 6);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            actIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            actIcon.setPreferredSize(new Dimension(28, 28));
            actIcon.setHorizontalAlignment(SwingConstants.CENTER);
            actIcon.setText(icons[i % icons.length]);
            actIcon.setOpaque(false);

            JPanel textCol = new JPanel();
            textCol.setLayout(new javax.swing.BoxLayout(textCol, javax.swing.BoxLayout.Y_AXIS));
            textCol.setOpaque(false);

            JLabel actTitle2 = new JLabel(data[i][0]);
            actTitle2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            actTitle2.setForeground(new Color(30, 41, 59));

            JLabel actDesc2 = new JLabel(data[i][1]);
            actDesc2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            actDesc2.setForeground(new Color(148, 163, 184));

            textCol.add(actTitle2);
            textCol.add(actDesc2);

            JLabel actTime = new JLabel(data[i][2]);
            actTime.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            actTime.setForeground(new Color(148, 163, 184));
            actTime.setHorizontalAlignment(SwingConstants.RIGHT);
            actTime.setPreferredSize(new Dimension(80, 20));

            row.add(actIcon, BorderLayout.WEST);
            row.add(textCol, BorderLayout.CENTER);
            row.add(actTime, BorderLayout.EAST);
            container.add(row);

            JSeparator sep = new JSeparator();
            sep.setForeground(new Color(241, 245, 249));
            container.add(sep);
        }
        container.revalidate();
        container.repaint();
    }

    private void loadSystemInfo() {
        try (Connection con = DBConnection.getConnection()) {
            int totalMembers = 0;
            String lastUpdated = "--";
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) totalMembers = rs.getInt(1);
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT MAX(created_at) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp(1);
                    if (ts != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
                        lastUpdated = sdf.format(ts);
                    }
                }
            }
            int openItems = 0;
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items WHERE status='Open'");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) openItems = rs.getInt(1);
            }

            String status = (openItems > 0) ? "Active" : "No Open Items";
            lblSystemStatus.setText("System Status: " + status);
            lblRegisteredMembers.setText("Registered Members: " + totalMembers);
            lblLastUpdated.setText("Last Updated: " + lastUpdated);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCurrentDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        lblWelcome16.setText("<html><b>Date:</b> " + dateFormat.format(new Date()) + "</html>");
        clockTimer = new Timer(1000, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm:ss a");
                lblWelcome17.setText("<html><b>Time:</b> " + timeFormat.format(new Date()) + "</html>");
            }
        });
        clockTimer.start();
    }

    private void refreshDashboard() {
        refreshTimer = new Timer(10000, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadDashboardStatistics();
                loadSystemInfo();
                loadActivities(actList);
            }
        });
        refreshTimer.start();
    }

    private void resetButtons() {
        Color normalBtn = new Color(30, 41, 59);
        DashboardBTN.setBackground(normalBtn);
        DonateBtn.setBackground(normalBtn);
        temsBtn.setBackground(normalBtn);
        MyDonationsBtn.setBackground(normalBtn);
        btnChangePass.setBackground(normalBtn);
        LogoutBtn.setBackground(normalBtn);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {

            public void run() {

                new DonateForm(1).setVisible(true);

            }

        });

    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton DashboardBTN;
    private javax.swing.JButton DonateBtn;
    private javax.swing.JButton LogoutBtn;
    private javax.swing.JButton MyDonationsBtn;
    private javax.swing.JButton btnChangePass;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblWelcome1;
    private javax.swing.JLabel lblWelcome10;
    private javax.swing.JLabel lblWelcome11;
    private javax.swing.JLabel lblWelcome12;
    private javax.swing.JLabel lblWelcome13;
    private javax.swing.JLabel lblWelcome14;
    private javax.swing.JLabel lblWelcome15;
    private javax.swing.JLabel lblWelcome16;
    private javax.swing.JLabel lblWelcome17;
    private javax.swing.JLabel lblWelcome2;
    private javax.swing.JLabel lblWelcome3;
    private javax.swing.JLabel lblWelcome4;
    private javax.swing.JLabel lblWelcome5;
    private javax.swing.JLabel lblWelcome6;
    private javax.swing.JLabel lblWelcome7;
    private javax.swing.JLabel lblWelcome8;
    private javax.swing.JLabel lblWelcome9;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JButton temsBtn;
    // End of variables declaration//GEN-END:variables
}
