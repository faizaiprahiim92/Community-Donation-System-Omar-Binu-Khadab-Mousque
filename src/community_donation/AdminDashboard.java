package community_donation;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class AdminDashboard extends javax.swing.JFrame {

    private Timer clockTimer;
    private Timer refreshTimer;
    private JPanel welcomeSection;
    private JPanel statCard4;
    private JPanel statCard5;
    private JPanel aboutSection;
    private JPanel activitiesSection;
    private JPanel announcementsSection;
    private JLabel cardValue4;
    private JLabel cardValueCollected;
    private JLabel cardValueNeeded;
    private JLabel lblMosqueSubtitle;
    private JPanel avatarContainer;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel actList;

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

    public AdminDashboard() {
        initComponents();

        setTitle("Community Donation System - Admin Dashboard");
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        initializeCustomHeader();

        jPanel1.setBackground(new Color(15, 23, 42));

        String[][] buttonConfig = {
            {"  Dashboard", "DashboardBtn"},
            {"  Manage Items", "ManageItemsBtn"},
            {"  View Donations", "ViewDonationsBtn"},
            {"  Users Report", "btnUsersReport"},
            {"  Donation Items Report", "DonationItemsReport"},
            {"  Manage Users", "ManageUsersBtn"},
            {"  Logout", "LogoutBtn"}
        };
        String[] iconFiles = {
            "Images/dashboard.png",
            "Images/Manage Donation Items..png",
            "Images/Community Donations..png",
            "Images/Donation Reports..png",
            "Images/Donation Reports..png",
            "Images/Community Users.png",
            "Images/Logout.png"
        };
        JButton[] sideButtons = {DashboardBtn, ManageItemsBtn, ViewDonationsBtn, btnUsersReport, DonationItemsReport, ManageUsersBtn, LogoutBtn};

        Color btnNormal = new Color(30, 41, 59);
        Color btnHover = new Color(51, 65, 85);
        Color btnActive = new Color(59, 130, 246);

        for (int i = 0; i < sideButtons.length; i++) {
            JButton btn = sideButtons[i];
            btn.setText(buttonConfig[i][0]);
            btn.setBackground(btnNormal);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setVerticalTextPosition(SwingConstants.CENTER);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 15));
            try {
                ImageIcon menuIcon = new ImageIcon(getClass().getResource(iconFiles[i]));
                Image scaledMenuIcon = menuIcon.getImage().getScaledInstance(26, 26, Image.SCALE_SMOOTH);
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

        // ── Rebuild sidebar: replace two report buttons with one Reports button ──
        jPanel1.setLayout(null);
        DonationItemsReport.setVisible(false);

        for (java.awt.event.ActionListener al : btnUsersReport.getActionListeners()) {
            btnUsersReport.removeActionListener(al);
        }
        btnUsersReport.setText("  Reports");
        btnUsersReport.addActionListener(e -> showReportsDialog());

        JButton[] sidebarBtns = {DashboardBtn, ManageItemsBtn, ViewDonationsBtn, btnUsersReport, ManageUsersBtn, LogoutBtn};
        for (int i = 0; i < sidebarBtns.length; i++) {
            sidebarBtns[i].setBounds(0, 15 + i * 50, 230, 42);
        }

        resetButtons();
        DashboardBtn.setBackground(btnActive);

        pnlMain.setLayout(null);
        pnlMain.setBackground(new Color(245, 247, 251));

        pnlMain.remove(jPanel4);
        pnlMain.remove(jPanel5);
        pnlMain.remove(jPanel6);

        scrollPane = new javax.swing.JScrollPane(pnlMain);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(245, 247, 251));
        getContentPane().remove(pnlMain);
        getContentPane().add(scrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 65, 1136, 703));

        // =============================================
        // WELCOME SECTION
        // =============================================
        welcomeSection = new JPanel(null);
        welcomeSection.setOpaque(false);

        JPanel welcomeCard = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        welcomeCard.setBackground(Color.WHITE);
        welcomeCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        JLabel wTitle = new JLabel("Welcome Administrator!");
        wTitle.setBounds(24, 12, 500, 28);
        wTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        wTitle.setForeground(new Color(30, 58, 138));

        JLabel wSubtitle = new JLabel("Manage donations, users, reports and system efficiently.");
        wSubtitle.setBounds(24, 40, 480, 18);
        wSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        wSubtitle.setForeground(new Color(100, 116, 139));

        JLabel wDesc = new JLabel("Monitor donations and manage the system.");
        wDesc.setBounds(24, 56, 440, 16);
        wDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        wDesc.setForeground(new Color(148, 163, 184));

        welcomeCard.add(wTitle);
        welcomeCard.add(wSubtitle);
        welcomeCard.add(wDesc);

        JPanel bannerImagePanel = new JPanel() {
            private Image bannerImg;
            {
                try {
                    bannerImg = new ImageIcon(getClass().getResource("Images/flat illustration.png")).getImage();
                } catch (Exception e) {
                    try {
                        bannerImg = new ImageIcon(getClass().getResource("Images/Welcome Banner Illustration.png")).getImage();
                    } catch (Exception e2) {
                        System.out.println("Banner image not found: " + e2.getMessage());
                    }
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

                RoundRectangle2D.Float roundedRect = new RoundRectangle2D.Float(0, 0, w, h, 18, 18);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fill(new RoundRectangle2D.Float(2, 3, w - 2, h - 2, 18, 18));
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
        // STAT CARDS (5 cards)
        // =============================================
        java.util.List<JPanel> statCards = new java.util.ArrayList<>();

        JLabel valDonationItems = new JLabel("0");
        JPanel card1 = createStatCard(new Color(139, 92, 246), "Donation Items", valDonationItems, "Items Available", "Images/donate.png");
        statCards.add(card1);
        pnlMain.add(card1);

        JLabel valTotalDonations = new JLabel("0");
        JPanel card2 = createStatCard(new Color(59, 130, 246), "Total Donations", valTotalDonations, "Donations Made", "Images/Community Donations..png");
        statCards.add(card2);
        pnlMain.add(card2);

        JLabel valAmountCollected = new JLabel("$0");
        JPanel card3 = createStatCard(new Color(34, 197, 94), "Total Amount Collected", valAmountCollected, "Sum of All Donations", "Images/Statistics.png");
        cardValueCollected = valAmountCollected;
        statCards.add(card3);
        pnlMain.add(card3);

        JLabel valTotalUsers = new JLabel("0");
        JPanel card4 = createStatCard(new Color(249, 115, 22), "Total Users", valTotalUsers, "Registered Users", "Images/Community Users.png");
        statCard4 = card4;
        cardValue4 = valTotalUsers;
        statCards.add(card4);
        pnlMain.add(card4);

        JLabel valAmountNeeded = new JLabel("$0");
        JPanel card5 = createStatCard(new Color(239, 68, 68), "Total Amount Needed", valAmountNeeded, "Remaining Target", "Images/donate.png");
        statCard5 = card5;
        cardValueNeeded = valAmountNeeded;
        statCards.add(card5);
        pnlMain.add(card5);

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

        // Store references for data loading
        jPanel5 = card2;
        jPanel4 = card1;
        jPanel6 = card3;

        // =============================================
        // ACTIVITIES PANEL
        // =============================================
        activitiesSection = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        activitiesSection.setBackground(Color.WHITE);
        activitiesSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JPanel actHeader = new JPanel(new BorderLayout());
        actHeader.setOpaque(false);
        actHeader.setBorder(BorderFactory.createEmptyBorder(16, 22, 6, 22));
        JLabel actTitle = new JLabel("Recent Activities");
        actTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        actTitle.setForeground(new Color(30, 41, 59));
        try {
            ImageIcon actTitleIcon = new ImageIcon(getClass().getResource("Images/Latest Activities.png"));
            Image scaledActTitleIcon = actTitleIcon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
            actTitle.setIcon(new ImageIcon(scaledActTitleIcon));
            actTitle.setIconTextGap(10);
        } catch (Exception e) {
            System.out.println("Latest Activities icon not found");
        }
        actHeader.add(actTitle, BorderLayout.WEST);
        activitiesSection.add(actHeader, BorderLayout.NORTH);

        actList = new JPanel();
        actList.setLayout(new javax.swing.BoxLayout(actList, javax.swing.BoxLayout.Y_AXIS));
        actList.setOpaque(false);
        actList.setBorder(BorderFactory.createEmptyBorder(4, 22, 10, 22));

        loadAdminActivities(actList);
        activitiesSection.add(actList, BorderLayout.CENTER);
        pnlMain.add(activitiesSection);

        // =============================================
        // DONATION BOX ILLUSTRATION PANEL
        // =============================================
        announcementsSection = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        announcementsSection.setBackground(Color.WHITE);
        announcementsSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel annImageLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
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
            ImageIcon annIcon = new ImageIcon(getClass().getResource("Images/Donation Box Illustration.png"));
            annImageLabel.setIcon(annIcon);
        } catch (Exception e) {
            System.out.println("Donation Box image not found: " + e.getMessage());
        }

        JPanel annTextPanel = new JPanel();
        annTextPanel.setLayout(new javax.swing.BoxLayout(annTextPanel, javax.swing.BoxLayout.Y_AXIS));
        annTextPanel.setBackground(Color.WHITE);
        annTextPanel.setBorder(BorderFactory.createEmptyBorder(32, 4, 10, 4));

        JLabel annHeader = new JLabel("Donation Statistics");
        annHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        annHeader.setForeground(new Color(30, 58, 138));
        annHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        try {
            ImageIcon annTitleIcon = new ImageIcon(getClass().getResource("Images/Statistics.png"));
            Image scaledAnnTitleIcon = annTitleIcon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
            annHeader.setIcon(new ImageIcon(scaledAnnTitleIcon));
            annHeader.setIconTextGap(10);
        } catch (Exception e) {
            System.out.println("Statistics icon not found");
        }

        JLabel annSpacer = new JLabel(" ");
        annSpacer.setFont(new Font("Segoe UI", Font.PLAIN, 4));

        JLabel annDesc = new JLabel("<html><div style='line-height: 1.5'>Track donation trends, monitor community contributions and manage distribution across all categories.</div></html>");
        annDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        annDesc.setForeground(new Color(71, 85, 105));
        annDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        annTextPanel.add(annHeader);
        annTextPanel.add(annSpacer);
        annTextPanel.add(annDesc);

        announcementsSection.add(annImageLabel);
        announcementsSection.add(annTextPanel);
        pnlMain.add(announcementsSection);

        // =============================================
        // ABOUT MOSQUE
        // =============================================
        aboutSection = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        aboutSection.setBackground(Color.WHITE);
        aboutSection.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel mosqueImgLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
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
        mosqueTextPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel mTitle = new JLabel("About Omar Bin Al-Khattab Mosque");
        mTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        mTitle.setForeground(new Color(30, 58, 138));
        mTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel mSpacer = new JLabel(" ");
        mSpacer.setFont(new Font("Segoe UI", Font.PLAIN, 4));

        JPanel locationRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        locationRow.setOpaque(false);
        locationRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel locIcon = new JLabel("\uD83D\uDCCD");
        locIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        locationRow.add(locIcon);
        JLabel locText = new JLabel("Dharkenley District, Hoosh area, Mogadishu, Somalia");
        locText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        locText.setForeground(new Color(34, 197, 94));
        locationRow.add(locText);

        JLabel mSpacer2 = new JLabel(" ");
        mSpacer2.setFont(new Font("Segoe UI", Font.PLAIN, 4));

        JLabel mDesc = new JLabel("<html><div style='line-height: 1.5'>The mosque provides daily prayers, Quran education and charity programs, food distribution and community support services.<br><br>Our Community Donation System helps donors contribute food, clothes, books and essential items to families in need.</div></html>");
        mDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        mDesc.setForeground(new Color(71, 85, 105));
        mDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        mosqueTextPanel.add(mTitle);
        mosqueTextPanel.add(mSpacer);
        mosqueTextPanel.add(locationRow);
        mosqueTextPanel.add(mSpacer2);
        mosqueTextPanel.add(mDesc);

        aboutSection.add(mosqueImgLabel);
        aboutSection.add(mosqueTextPanel);
        pnlMain.add(aboutSection);

        // =============================================
        // FOOTER
        // =============================================
        JPanel footerPanel = new JPanel(new java.awt.BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        javax.swing.JSeparator footerSep = new javax.swing.JSeparator();
        footerSep.setForeground(new Color(226, 232, 240));
        footerPanel.add(footerSep, java.awt.BorderLayout.NORTH);

        JLabel footerText = new JLabel("\u00A9 2026 Community Donation System  \u2502  Omar Bin Al-Khattab Mosque  \u2502  All Rights Reserved", SwingConstants.CENTER);
        footerText.setForeground(new Color(148, 163, 184));
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerText.setAlignmentX(Component.CENTER_ALIGNMENT);
        footerText.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        footerPanel.add(footerText, java.awt.BorderLayout.CENTER);

        pnlMain.add(footerPanel);

        layoutFrame();

        getContentPane().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutFrame();
            }
        });

        loadCurrentDateTime();
        loadDashboardStatistics();
        refreshDashboard();
    }

    private void initializeCustomHeader() {
        jPanel3.removeAll();
        jPanel3.setLayout(null);
        jPanel3.setBackground(new Color(15, 23, 42));

        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(59, 130, 246, 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setBounds(18, 12, 44, 44);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 40, 40);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) {
            logoLabel.setIcon(null);
        }
        logoPanel.add(logoLabel);
        jPanel3.add(logoPanel);

        JLabel titleLabel = new JLabel("Community Donation System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(72, 10, 400, 28);
        jPanel3.add(titleLabel);

        lblMosqueSubtitle = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosqueSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMosqueSubtitle.setForeground(new Color(147, 197, 253));
        lblMosqueSubtitle.setBounds(72, 36, 400, 20);
        jPanel3.add(lblMosqueSubtitle);

        avatarContainer = new JPanel(new java.awt.BorderLayout(12, 0));
        avatarContainer.setOpaque(false);

        JLabel avatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setColor(new Color(59, 130, 246, 40));
                g2.fillOval(-2, -2, getWidth() + 4, getHeight() + 4);
                g2.setClip(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.setColor(new Color(30, 41, 59));
                g2.fillOval(0, 0, getWidth(), getHeight());
                if (getIcon() != null) {
                    g2.drawImage(((ImageIcon) getIcon()).getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                g2.dispose();
            }
        };
        avatarLabel.setPreferredSize(new Dimension(46, 46));
        try {
            ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/User Avatar.png"));
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(46, 46, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } catch (Exception e) {
            try {
                ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/Default User Avatar..png"));
                Image scaledAvatar = avatarIcon.getImage().getScaledInstance(46, 46, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledAvatar));
            } catch (Exception e2) {
                System.out.println("Avatar not found: " + e2.getMessage());
            }
        }

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new javax.swing.BoxLayout(userInfoPanel, javax.swing.BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel("Administrator");
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblRole = new JLabel("System Manager");
        lblRole.setForeground(new Color(147, 197, 253));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        userInfoPanel.add(lblUsername);
        userInfoPanel.add(lblRole);

        avatarContainer.add(avatarLabel, java.awt.BorderLayout.WEST);
        avatarContainer.add(userInfoPanel, java.awt.BorderLayout.CENTER);
        jPanel3.add(avatarContainer);

        jPanel7.removeAll();
        jPanel7.setBackground(Color.WHITE);
        jPanel7.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 14),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        jPanel7.setOpaque(true);

        java.awt.GridBagLayout gbl = new java.awt.GridBagLayout();
        jPanel7.setLayout(gbl);
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.anchor = java.awt.GridBagConstraints.WEST;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;

        try {
            ImageIcon calIcon = new ImageIcon(getClass().getResource("Images/Calendar.png"));
            Image scaledCal = calIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            lblWelcome16.setIcon(new ImageIcon(scaledCal));
        } catch (Exception e) {
            System.out.println("Calendar icon not found");
        }
        lblWelcome16.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblWelcome16.setForeground(new Color(30, 58, 138));
        lblWelcome16.setIconTextGap(8);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.insets = new java.awt.Insets(0, 0, 5, 0);
        jPanel7.add(lblWelcome16, gbc);

        try {
            ImageIcon clockIcon = new ImageIcon(getClass().getResource("Images/Clock.png"));
            Image scaledClock = clockIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            lblWelcome17.setIcon(new ImageIcon(scaledClock));
        } catch (Exception e) {
            System.out.println("Clock icon not found");
        }
        lblWelcome17.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblWelcome17.setForeground(new Color(71, 85, 105));
        lblWelcome17.setIconTextGap(8);
        gbc.gridy = 1;
        gbc.insets = new java.awt.Insets(0, 0, 0, 0);
        jPanel7.add(lblWelcome17, gbc);

        jPanel3.add(jPanel7);

        jLabel6.setVisible(false);
    }

    private void layoutFrame() {
        int fw = getContentPane().getWidth();
        int fh = getContentPane().getHeight();
        if (fw <= 0 || fh <= 0) return;

        int headerH = 68;
        int sidebarW = 230;

        jPanel3.setBounds(0, 0, fw, headerH);
        jPanel1.setBounds(0, headerH, sidebarW, fh - headerH);

        int mainW = fw - sidebarW;
        int mainH = fh - headerH;
        if (scrollPane != null) {
            scrollPane.setBounds(sidebarW, headerH, mainW, mainH);
        } else {
            pnlMain.setBounds(sidebarW, headerH, mainW, mainH);
        }

        int dateCardW = 220;
        int dateCardH = 52;
        int rightPad = 20;
        jPanel7.setBounds(fw - dateCardW - rightPad, 10, dateCardW, dateCardH);

        int avatarW = 280;
        avatarContainer.setBounds(fw - dateCardW - rightPad - 10 - avatarW, 10, avatarW, 48);

        layoutMainContent();
    }

    private void layoutMainContent() {
        int pw = pnlMain.getWidth();
        int ph = scrollPane != null ? scrollPane.getViewport().getHeight() : pnlMain.getHeight();
        if (pw <= 0 || ph <= 0) return;

        int pad = 15;
        int headerGap = 10;
        int welcomeH = 115;
        int statCardH = 92;
        int gap = 15;
        int totalCardW = pw - pad * 2;

        int welcomeY = pad + headerGap;
        welcomeSection.setBounds(pad, welcomeY, totalCardW, welcomeH);

        int leftW = (int)(totalCardW * 0.38);
        int rightW = totalCardW - leftW - 10;
        welcomeSection.getComponent(0).setBounds(0, 0, leftW, welcomeH);
        welcomeSection.getComponent(1).setBounds(leftW + 10, 0, rightW, welcomeH);

        int cardY = welcomeY + welcomeH + gap;
        int cardGap = 6;
        int cardW = (totalCardW - cardGap * 4) / 5;
        jPanel4.setBounds(pad, cardY, cardW, statCardH);
        jPanel5.setBounds(pad + (cardW + cardGap), cardY, cardW, statCardH);
        jPanel6.setBounds(pad + (cardW + cardGap) * 2, cardY, cardW, statCardH);
        statCard4.setBounds(pad + (cardW + cardGap) * 3, cardY, cardW, statCardH);
        statCard5.setBounds(pad + (cardW + cardGap) * 4, cardY, cardW, statCardH);

        int row2Y = cardY + statCardH + 10;
        int row2H = 168;
        int actW = (int)(totalCardW * 0.58);
        int annW = totalCardW - actW - gap;
        activitiesSection.setBounds(pad, row2Y, actW, row2H);
        announcementsSection.setBounds(pad + actW + gap, row2Y, annW, row2H);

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

        int aboutY = row2Y + row2H + gap;
        int aboutH = 135;
        aboutSection.setBounds(pad, aboutY, totalCardW, aboutH);

        int imgW = 100;
        int imgY = (aboutH - imgW) / 2;
        aboutSection.getComponent(0).setBounds(0, imgY, imgW, imgW);
        aboutSection.getComponent(1).setBounds(imgW, 0, totalCardW - imgW, aboutH);

        int footerH = 30;
        int naturalFooterY = aboutY + aboutH + gap;
        int contentBottom = naturalFooterY + footerH + pad;
        int footerY = contentBottom > ph ? naturalFooterY : ph - footerH - pad;

        pnlMain.getComponent(pnlMain.getComponentCount() - 1).setBounds(pad, footerY, totalCardW, footerH);

        int totalH = Math.max(contentBottom, ph);
        pnlMain.setPreferredSize(new Dimension(pw, totalH));
    }

    private JPanel createStatCard(Color iconColor, String title, JLabel valueLabel, String subtitle, String iconFile) {
        JPanel card = new JPanel(new java.awt.BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final Color ic = iconColor;
        JLabel iconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int size = Math.min(getWidth(), getHeight());
                g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 20));
                g2.fillOval(0, 0, size, size);
                g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 35));
                g2.fillOval(2, 2, size - 4, size - 4);
                g2.dispose();
            }
        };
        iconLabel.setPreferredSize(new Dimension(40, 40));
        iconLabel.setOpaque(false);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setVerticalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon rawIcon = new ImageIcon(getClass().getResource(iconFile));
            Image scaledIcon = rawIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(scaledIcon));
        } catch (Exception e) {
            iconLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 20));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 40));
                    g2.fillOval(4, 4, getWidth() - 8, getHeight() - 8);
                    g2.setColor(ic);
                    g2.fillOval(8, 8, getWidth() - 16, getHeight() - 16);
                    g2.dispose();
                }
            };
            iconLabel.setPreferredSize(new Dimension(40, 40));
            iconLabel.setOpaque(false);
        }

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(30, 58, 138));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subLabel.setForeground(new Color(148, 163, 184));

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(1));
        textPanel.add(subLabel);

        card.add(iconLabel, java.awt.BorderLayout.WEST);
        card.add(textPanel, java.awt.BorderLayout.CENTER);

        return card;
    }

    private void loadDashboardStatistics() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    JLabel val = findValueLabel(jPanel4);
                    if (val != null) val.setText(String.valueOf(rs.getInt(1)));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    JLabel val = findValueLabel(jPanel5);
                    if (val != null) val.setText(String.valueOf(rs.getInt(1)));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COALESCE(SUM(amount), 0) AS totalAmount FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble("totalAmount");
                    if (cardValueCollected != null) {
                        cardValueCollected.setText(String.format("$%,.0f", total));
                    }
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    cardValue4.setText(String.valueOf(rs.getInt(1)));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COALESCE(SUM(remaining_amount), 0) AS totalNeeded FROM items");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble("totalNeeded");
                    if (cardValueNeeded != null) {
                        cardValueNeeded.setText(String.format("$%,.0f", total));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JLabel findValueLabel(JPanel card) {
        if (card == null) return null;
        java.awt.LayoutManager lm = card.getLayout();
        if (lm instanceof java.awt.BorderLayout) {
            Component center = ((java.awt.BorderLayout) lm).getLayoutComponent(java.awt.BorderLayout.CENTER);
            if (center instanceof JPanel) {
                for (Component c : ((JPanel) center).getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel l = (JLabel) c;
                        if (l.getFont().getSize() >= 20) return l;
                    }
                }
            }
        }
        return null;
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

    private void loadAdminActivities(JPanel container) {
        container.removeAll();
        String[][] result;
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT title, description, ts FROM ("
                + "SELECT 'User Registered' AS title, CONCAT('New user: ', full_name) AS description, created_at AS ts FROM users "
                + "UNION ALL "
                + "SELECT 'Donation Received', CONCAT('Donation for item #', item_id, ' - $', amount), created_at FROM donations "
                + "UNION ALL "
                + "SELECT 'Item Added', CONCAT('New item: ', item_name), created_at FROM items "
                + ") AS all_activities ORDER BY ts DESC LIMIT 2";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            java.util.List<String[]> list = new java.util.ArrayList<>();
            while (rs.next()) {
                String[] row = new String[3];
                row[0] = rs.getString("title");
                row[1] = rs.getString("description");
                java.sql.Timestamp timestamp = rs.getTimestamp("ts");
                row[2] = getRelativeTime(timestamp);
                list.add(row);
            }
            rs.close();
            ps.close();

            if (list.isEmpty()) {
                result = new String[][]{{"No recent activities found.", "", ""}};
            } else {
                result = list.toArray(new String[0][0]);
            }
        } catch (Exception ex) {
            result = new String[][]{{"No recent activities found.", "", ""}};
            ex.printStackTrace();
        }

        for (int idx = 0; idx < result.length; idx++) {
            String[] act = result[idx];
            String title = act[0];
            String desc = (act.length > 1) ? act[1] : "";
            String time = (act.length > 2) ? act[2] : "";

            boolean noactivity = (result.length == 1 && title.startsWith("No"));
            String emoji = noactivity ? "\u26A0\uFE0F" : title.contains("User") ? "\uD83D\uDC64" : title.contains("Donation") ? "\uD83C\uDF7D\uFE0F" : title.contains("Item") ? "\uD83D\uDECD\uFE0F" : title.contains("Report") ? "\uD83D\uDCCA" : "\u26A0\uFE0F";
            if (title.contains("Login")) emoji = "\uD83D\uDD11";
            if (title.contains("Update") || title.contains("Created") || title.contains("created")) emoji = "\u2795";
            if (title.contains("Deleted")) emoji = "\u274C";
            if (title.contains("Received") || title.contains("added")) emoji = "\uD83C\uDF7D\uFE0F";
            if (title.contains("Distributed") || title.contains("distributed")) emoji = "\u2705";
            if (title.startsWith("No")) emoji = "\u26A0\uFE0F";

            String hexColor = noactivity ? "234,179,8" : title.contains("Update") || title.contains("Deleted") || title.contains("Created") || title.contains("created") ? "234,179,8" : title.contains("User") || title.contains("Login") ? "59,130,246" : title.contains("Donation") || title.contains("added") || title.contains("Received") ? "34,197,94" : title.contains("Report") || title.contains("Item") || title.contains("Distributed") ? "139,92,246" : "234,179,8";

            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

            final String[] rgb = hexColor.split(",");
            final String emojiFinal = emoji;
            final String titleFinal = title;
            final String descFinal = desc;
            final String timeFinal = time;

            JLabel actIcon = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int size = Math.min(getWidth(), getHeight());
                    g2.setColor(new Color(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2]), 25));
                    g2.fillOval(0, 0, size, size);
                    g2.setColor(new Color(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2])));
                    g2.fillOval(3, 3, size - 6, size - 6);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            actIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            actIcon.setPreferredSize(new Dimension(32, 32));
            actIcon.setHorizontalAlignment(SwingConstants.CENTER);
            actIcon.setText(emojiFinal);
            actIcon.setOpaque(false);

            JPanel textCol = new JPanel();
            textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
            textCol.setOpaque(false);

            JLabel actTitle2 = new JLabel(titleFinal);
            actTitle2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            actTitle2.setForeground(new Color(30, 41, 59));

            JLabel actDesc2 = new JLabel(noactivity ? "" : descFinal);
            actDesc2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            actDesc2.setForeground(new Color(148, 163, 184));

            textCol.add(actTitle2);
            if (!noactivity) {
                textCol.add(Box.createVerticalStrut(2));
                textCol.add(actDesc2);
            }

            JLabel actTime = new JLabel(timeFinal);
            actTime.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            actTime.setForeground(new Color(148, 163, 184));
            actTime.setHorizontalAlignment(SwingConstants.RIGHT);
            actTime.setPreferredSize(new Dimension(80, 20));

            row.add(actIcon, BorderLayout.WEST);
            row.add(textCol, BorderLayout.CENTER);
            row.add(actTime, BorderLayout.EAST);
            container.add(row);

            if (idx < result.length - 1) {
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(241, 245, 249));
                container.add(sep);
            }
        }
    }

    private String getRelativeTime(java.sql.Timestamp ts) {
        if (ts == null) return "";
        long diff = System.currentTimeMillis() - ts.getTime();
        diff = diff / 1000;
        if (diff < 0) return "Just now";
        if (diff < 60) return diff + " seconds ago";
        if (diff < 3600) return (diff / 60) + " minutes ago";
        if (diff < 86400) return (diff / 3600) + " hours ago";
        if (diff < 2592000) return (diff / 86400) + " days ago";
        if (diff < 31536000) return (diff / 2592000) + " months ago";
        return (diff / 31536000) + " years ago";
    }

    private void refreshDashboard() {
        refreshTimer = new Timer(10000, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadDashboardStatistics();
            }
        });
        refreshTimer.start();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        DashboardBtn = new javax.swing.JButton();
        ManageItemsBtn = new javax.swing.JButton();
        ViewDonationsBtn = new javax.swing.JButton();
        btnUsersReport = new javax.swing.JButton();
        DonationItemsReport = new javax.swing.JButton();
        ManageUsersBtn = new javax.swing.JButton();
        SettingsBtn = new javax.swing.JButton();
        LogoutBtn = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        lblWelcome16 = new javax.swing.JLabel();
        lblWelcome17 = new javax.swing.JLabel();
        pnlMain = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Community Donation System - Admin Dashboard");
        setBackground(new java.awt.Color(245, 247, 251));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(30, 58, 138));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Community Donation System");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(1330, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(12, Short.MAX_VALUE)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11))
        );

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1400, 68));

        jPanel1.setBackground(new java.awt.Color(15, 23, 42));

        DashboardBtn.setBackground(new java.awt.Color(30, 41, 59));
        DashboardBtn.setForeground(new java.awt.Color(255, 255, 255));
        DashboardBtn.setText("  Dashboard");
        DashboardBtn.setBorderPainted(false);
        DashboardBtn.setFocusPainted(false);
        DashboardBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        DashboardBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DashboardBtnActionPerformed(evt);
            }
        });

        ManageItemsBtn.setBackground(new java.awt.Color(30, 41, 59));
        ManageItemsBtn.setForeground(new java.awt.Color(255, 255, 255));
        ManageItemsBtn.setText("  Manage Items");
        ManageItemsBtn.setBorderPainted(false);
        ManageItemsBtn.setFocusPainted(false);
        ManageItemsBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ManageItemsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ManageItemsBtnActionPerformed(evt);
            }
        });

        ViewDonationsBtn.setBackground(new java.awt.Color(30, 41, 59));
        ViewDonationsBtn.setForeground(new java.awt.Color(255, 255, 255));
        ViewDonationsBtn.setText("  View Donations");
        ViewDonationsBtn.setBorderPainted(false);
        ViewDonationsBtn.setFocusPainted(false);
        ViewDonationsBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ViewDonationsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ViewDonationsBtnActionPerformed(evt);
            }
        });

        btnUsersReport.setBackground(new java.awt.Color(30, 41, 59));
        btnUsersReport.setForeground(new java.awt.Color(255, 255, 255));
        btnUsersReport.setText("  Users Report");
        btnUsersReport.setBorderPainted(false);
        btnUsersReport.setFocusPainted(false);
        btnUsersReport.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnUsersReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUsersReportActionPerformed(evt);
            }
        });

        DonationItemsReport.setBackground(new java.awt.Color(30, 41, 59));
        DonationItemsReport.setForeground(new java.awt.Color(255, 255, 255));
        DonationItemsReport.setText("  Donation Items Report");
        DonationItemsReport.setBorderPainted(false);
        DonationItemsReport.setFocusPainted(false);
        DonationItemsReport.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        DonationItemsReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DonationItemsReportActionPerformed(evt);
            }
        });

        ManageUsersBtn.setBackground(new java.awt.Color(30, 41, 59));
        ManageUsersBtn.setForeground(new java.awt.Color(255, 255, 255));
        ManageUsersBtn.setText("  Manage Users");
        ManageUsersBtn.setBorderPainted(false);
        ManageUsersBtn.setFocusPainted(false);
        ManageUsersBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ManageUsersBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ManageUsersBtnActionPerformed(evt);
            }
        });

        SettingsBtn.setBackground(new java.awt.Color(30, 41, 59));
        SettingsBtn.setForeground(new java.awt.Color(255, 255, 255));
        SettingsBtn.setText("  Settings");
        SettingsBtn.setBorderPainted(false);
        SettingsBtn.setFocusPainted(false);
        SettingsBtn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        SettingsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SettingsBtnActionPerformed(evt);
            }
        });

        LogoutBtn.setBackground(new java.awt.Color(30, 41, 59));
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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(DashboardBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(ManageItemsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(ViewDonationsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnUsersReport, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(DonationItemsReport, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
            .addComponent(ManageUsersBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(SettingsBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(LogoutBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(DashboardBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(ManageItemsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(ViewDonationsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnUsersReport, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(DonationItemsReport, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(ManageUsersBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(SettingsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(LogoutBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(571, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 68, 230, 832));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblWelcome16.setForeground(new java.awt.Color(30, 41, 59));
        lblWelcome16.setText("Date: 00/00/2026");

        lblWelcome17.setForeground(new java.awt.Color(71, 85, 85));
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
                .addContainerGap())
        );

        getContentPane().add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(1140, 8, 240, 52));

        pnlMain.setBackground(new java.awt.Color(245, 247, 251));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 372, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 65, Short.MAX_VALUE)
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 372, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 65, Short.MAX_VALUE)
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 372, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 65, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlMainLayout = new javax.swing.GroupLayout(pnlMain);
        pnlMain.setLayout(pnlMainLayout);
        pnlMainLayout.setHorizontalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );
        pnlMainLayout.setVerticalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(747, Short.MAX_VALUE))
        );

        getContentPane().add(pnlMain, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 68, 1180, 832));
        pnlMain.getAccessibleContext().setAccessibleDescription("");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void DashboardBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DashboardBtnActionPerformed
        resetButtons();
        DashboardBtn.setBackground(new Color(59, 130, 246));
    }//GEN-LAST:event_DashboardBtnActionPerformed

    private void ManageItemsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ManageItemsBtnActionPerformed
        resetButtons();
        ManageItemsBtn.setBackground(new Color(52, 152, 219));
        ManageItems v = new ManageItems();
        v.setVisible(true);
    }//GEN-LAST:event_ManageItemsBtnActionPerformed

    private void ViewDonationsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ViewDonationsBtnActionPerformed
        resetButtons();
        ViewDonationsBtn.setBackground(new Color(52, 152, 219));
        ViewDonations v = new ViewDonations();
        v.setVisible(true);
    }//GEN-LAST:event_ViewDonationsBtnActionPerformed

    private void btnUsersReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsersReportActionPerformed
        resetButtons(); try {

    JasperReport report =
        JasperCompileManager.compileReport(
        "src/community_donation/UsersReport.jrxml");

    Connection con =
        DBConnection.getConnection();

    JasperPrint print =
        JasperFillManager.fillReport(
        report, null, con);

    JasperViewer.viewReport(print, false);

} catch (Exception e) {

    JOptionPane.showMessageDialog(this,
        e.getMessage());

}
        btnUsersReport.setBackground(new Color(52, 152, 219));
    }//GEN-LAST:event_btnUsersReportActionPerformed

    private void DonationItemsReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DonationItemsReportActionPerformed
        resetButtons();   try {

        JasperReport report =
            JasperCompileManager.compileReport(
                "src/community_donation/ItemsReport.jrxml"
            );

        Connection con = DBConnection.getConnection();

        JasperPrint print =
            JasperFillManager.fillReport(
                report, null, con
            );

        JasperViewer.viewReport(print, false);

    } catch (Exception e) {

        JOptionPane.showMessageDialog(this, e.getMessage());

    }
        DonationItemsReport.setBackground(new Color(52, 152, 219));
    }//GEN-LAST:event_DonationItemsReportActionPerformed

    private void ManageUsersBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ManageUsersBtnActionPerformed
        resetButtons();
        ManageUsersBtn.setBackground(new Color(52, 152, 219));
        ManageUsers v = new ManageUsers();
        v.setVisible(true);
    }//GEN-LAST:event_ManageUsersBtnActionPerformed

    private void LogoutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LogoutBtnActionPerformed
        resetButtons();
        LogoutBtn.setBackground(new Color(52, 152, 219));
        dispose();
        
    }//GEN-LAST:event_LogoutBtnActionPerformed

    private void SettingsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SettingsBtnActionPerformed
        // Settings button action
    }//GEN-LAST:event_SettingsBtnActionPerformed

    private void resetButtons() {
        Color normalBtn = new Color(30, 41, 59);
        DashboardBtn.setBackground(normalBtn);
        ManageItemsBtn.setBackground(normalBtn);
        ViewDonationsBtn.setBackground(normalBtn);
        btnUsersReport.setBackground(normalBtn);
        ManageUsersBtn.setBackground(normalBtn);
        LogoutBtn.setBackground(normalBtn);
    }

    private void showReportsDialog() {
        String[] options = {"Donation Items Report", "Users Report", "User Messages Report", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Select the report you want to generate.",
            "Reports Center",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
        if (choice >= 0 && choice < 3) {
            openSelectedReport(options[choice]);
        }
        btnUsersReport.setBackground(new Color(59, 130, 246));
    }

    private void openSelectedReport(String reportName) {
        String jrxmlFile;
        String idField;
        switch (reportName) {
            case "Donation Items Report":
                jrxmlFile = "src/community_donation/ItemsReport.jrxml";
                idField = "item_id";
                break;
            case "Users Report":
                jrxmlFile = "src/community_donation/UsersReport.jrxml";
                idField = "user_id";
                break;
            case "User Messages Report":
                jrxmlFile = "src/community_donation/UserMessagesReport.jrxml";
                idField = "donation_id";
                break;
            default:
                return;
        }

        final int[] printChoice = new int[]{-1};
        JDialog printDialog = new JDialog(this, "Print Options", true);
        printDialog.setSize(340, 210);
        printDialog.setLocationRelativeTo(this);
        printDialog.setResizable(false);
        printDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel titleLabel = new JLabel("PRINT OPTIONS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(new Color(30, 41, 59));
        panel.add(titleLabel, gbc);

        String[] btnLabels = {"Print Selected Record", "Print Selected Records", "Print All Records", "Cancel"};
        for (int i = 0; i < btnLabels.length; i++) {
            gbc.gridy++;
            JButton btn = new JButton(btnLabels[i]);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setFocusPainted(false);
            btn.setBackground(new Color(241, 245, 249));
            btn.setForeground(new Color(30, 41, 59));
            btn.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(209, 213, 219), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            final int idx = i;
            btn.addActionListener(e -> {
                printChoice[0] = idx;
                printDialog.dispose();
            });
            panel.add(btn, gbc);
        }

        printDialog.add(panel);
        printDialog.setVisible(true);

        if (printChoice[0] < 0 || printChoice[0] > 2) return;

        try {
            if (printChoice[0] == 2) {
                JasperReport report = JasperCompileManager.compileReport(jrxmlFile);
                Connection con = DBConnection.getConnection();
                if (con == null) {
                    JOptionPane.showMessageDialog(this, "Database connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                JasperPrint print = JasperFillManager.fillReport(report, new java.util.HashMap<String, Object>(), con);
                con.close();
                JasperViewer.viewReport(print, false);
                return;
            }

            String filterSuffix;
            String filterPrefix;
            if (printChoice[0] == 0) {
                String input = JOptionPane.showInputDialog(this, "Enter " + idField + ":");
                if (input == null || input.trim().isEmpty()) return;
                Integer.parseInt(input.trim());
                filterSuffix = idField + " = " + input.trim();
                filterPrefix = " WHERE ";
            } else {
                String input = JOptionPane.showInputDialog(this, "Enter " + idField + " values (comma-separated):");
                if (input == null || input.trim().isEmpty()) return;
                String[] parts = input.trim().split(",");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < parts.length; i++) {
                    String val = parts[i].trim();
                    Integer.parseInt(val);
                    if (i > 0) sb.append(", ");
                    sb.append(val);
                }
                filterSuffix = idField + " IN (" + sb.toString() + ")";
                filterPrefix = " WHERE ";
            }

            StringBuilder jrxmlContent = new StringBuilder();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(jrxmlFile))) {
                String line;
                boolean inQuery = false;
                StringBuilder queryBuilder = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    if (line.contains("<queryString")) {
                        inQuery = true;
                        jrxmlContent.append(line).append("\n");
                    } else if (inQuery && line.contains("ORDER BY")) {
                        queryBuilder.append(line);
                        String sql = queryBuilder.toString();
                        if (sql.contains("WHERE") || sql.contains("where")) {
                            filterPrefix = " AND ";
                        }
                        jrxmlContent.append(line.replace("ORDER BY", filterPrefix + filterSuffix + " ORDER BY")).append("\n");
                        inQuery = false;
                        queryBuilder.setLength(0);
                    } else {
                        if (inQuery) {
                            queryBuilder.append(line).append(" ");
                        }
                        if (line.contains("</queryString>")) {
                            inQuery = false;
                        }
                        jrxmlContent.append(line).append("\n");
                    }
                }
            }

            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JasperReport report = JasperCompileManager.compileReport(new java.io.ByteArrayInputStream(jrxmlContent.toString().getBytes("UTF-8")));
            JasperPrint print = JasperFillManager.fillReport(report, new java.util.HashMap<String, Object>(), con);
            con.close();
            JasperViewer.viewReport(print, false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID value.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AdminDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton DashboardBtn;
    private javax.swing.JButton DonationItemsReport;
    private javax.swing.JButton LogoutBtn;
    private javax.swing.JButton ManageItemsBtn;
    private javax.swing.JButton ManageUsersBtn;
    private javax.swing.JButton SettingsBtn;
    private javax.swing.JButton ViewDonationsBtn;
    private javax.swing.JButton btnUsersReport;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JLabel lblWelcome16;
    private javax.swing.JLabel lblWelcome17;
    private javax.swing.JPanel pnlMain;
    // End of variables declaration//GEN-END:variables
}
