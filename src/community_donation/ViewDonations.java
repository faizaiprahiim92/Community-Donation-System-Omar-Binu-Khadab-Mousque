/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package community_donation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ViewDonations extends javax.swing.JFrame {

    private TableRowSorter<DefaultTableModel> sorter;
    private JLabel lblStatTotal;
    private JLabel lblStatCount;
    private JLabel lblStatAmount;
    private JLabel lblStatAvg;
    private JLabel lblDateTime;
    private Timer clockTimer;

    private static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        RoundBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) { return new Insets(radius/2+1, radius/2+1, radius/2+1, radius/2+1); }
    }

    public ViewDonations() {
        initComponents();
        loadDonations();
        rebuildModernUI();
    }

    private void rebuildModernUI() {
        setTitle("Community Donation System - Manage Donations");
        setMinimumSize(new Dimension(1000, 690));
        setSize(1140, 760);
        setLocationRelativeTo(null);

        Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(null);
        cp.setBackground(new Color(245, 247, 251));

        int W = getWidth();
        int H = getHeight();
        int headerH = 60;
        int statH = 84;
        int pad = 12;
        int gap = 8;
        int footerH = 28;
        int contentW = W - 2 * pad;

        // ──────────── HEADER ────────────
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(30, 58, 138));
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        header.setBounds(0, 0, W, headerH);
        header.setOpaque(false);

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
        logoPanel.setBounds(14, 9, 40, 40);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 36, 36);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) { }
        logoPanel.add(logoLabel);
        header.add(logoPanel);

        JLabel hTitle = new JLabel("Manage Donations");
        hTitle.setBounds(66, 6, 500, 26);
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hTitle.setForeground(Color.WHITE);
        header.add(hTitle);

        JLabel hSub = new JLabel("View, search and manage all community donations.");
        hSub.setBounds(66, 32, 550, 18);
        hSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hSub.setForeground(new Color(147, 197, 253));
        header.add(hSub);

        // Avatar + user info
        JPanel avatarContainer = new JPanel(new BorderLayout(10, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.setBounds(W - 310, 7, 220, 46);

        JLabel avatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setColor(new Color(59, 130, 246, 40));
                g2.fillOval(-2, -2, getWidth() + 4, getHeight() + 4);
                g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.setColor(new Color(30, 41, 59));
                g2.fillOval(0, 0, getWidth(), getHeight());
                if (getIcon() != null) {
                    g2.drawImage(((ImageIcon) getIcon()).getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                g2.dispose();
            }
        };
        avatarLabel.setPreferredSize(new Dimension(40, 40));
        try {
            ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/User Avatar.png"));
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } catch (Exception e) {
            try {
                ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/Default User Avatar..png"));
                Image scaledAvatar = avatarIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledAvatar));
            } catch (Exception e2) { }
        }

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel("Administrator");
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblRole = new JLabel("System Manager");
        lblRole.setForeground(new Color(147, 197, 253));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        userInfoPanel.add(lblUsername);
        userInfoPanel.add(lblRole);

        avatarContainer.add(avatarLabel, BorderLayout.WEST);
        avatarContainer.add(userInfoPanel, BorderLayout.CENTER);
        header.add(avatarContainer);

        // Date/time card
        JPanel dateCard = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 41, 59));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        dateCard.setOpaque(false);
        dateCard.setBounds(W - 560, 8, 230, 42);

        lblDateTime = new JLabel();
        lblDateTime.setBounds(10, 4, 210, 18);
        lblDateTime.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDateTime.setForeground(Color.WHITE);
        dateCard.add(lblDateTime);

        JLabel lblMosque = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosque.setBounds(10, 22, 210, 16);
        lblMosque.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        lblMosque.setForeground(new Color(147, 197, 253));
        dateCard.add(lblMosque);

        header.add(dateCard);

        updateDateTime();
        clockTimer = new Timer(1000, e -> updateDateTime());
        clockTimer.start();

        cp.add(header);

        // ──────────── STAT CARDS ────────────
        int statY = headerH + gap;
        int cardGap = 6;
        int cardW = (contentW - 3 * cardGap) / 4;

        JPanel statCard1 = createStatCard("Total Donations", "0", new Color(139, 92, 246), "All Records");
        lblStatTotal = (JLabel) statCard1.getClientProperty("valueLabel");
        statCard1.setBounds(pad, statY, cardW, statH);

        JPanel statCard2 = createStatCard("Donor Count", "0", new Color(59, 130, 246), "Unique Donors");
        lblStatCount = (JLabel) statCard2.getClientProperty("valueLabel");
        statCard2.setBounds(pad + (cardW + cardGap), statY, cardW, statH);

        JPanel statCard3 = createStatCard("Total Amount", "$0", new Color(34, 197, 94), "Donated");
        lblStatAmount = (JLabel) statCard3.getClientProperty("valueLabel");
        statCard3.setBounds(pad + (cardW + cardGap) * 2, statY, cardW, statH);

        JPanel statCard4 = createStatCard("Average Donation", "$0", new Color(249, 115, 22), "Per Donation");
        lblStatAvg = (JLabel) statCard4.getClientProperty("valueLabel");
        statCard4.setBounds(pad + (cardW + cardGap) * 3, statY, cardW, statH);

        for (JPanel c : new JPanel[]{statCard1, statCard2, statCard3, statCard4}) {
            c.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    c.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(180, 190, 210), 15),
                        BorderFactory.createEmptyBorder(7, 14, 7, 14)));
                    c.setLocation(c.getX(), c.getY() - 3);
                    c.repaint();
                }
                public void mouseExited(MouseEvent e) {
                    c.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(226, 232, 240), 15),
                        BorderFactory.createEmptyBorder(7, 14, 7, 14)));
                    c.setLocation(c.getX(), c.getY() + 3);
                    c.repaint();
                }
            });
            cp.add(c);
        }

        loadStats();

        // ──────────── TABLE CARD ────────────
        int tableY = statY + statH + gap;
        int tableBottom = H - footerH - gap;
        int tableH = tableBottom - tableY - 70;

        JPanel tableCard = new JPanel(null) {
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
        tableCard.setOpaque(true);
        tableCard.setBackground(Color.WHITE);
        tableCard.setBounds(pad, tableY, contentW, tableH);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel searchIcon = new JLabel("\uD83D\uDD0D");
        searchIcon.setBounds(contentW - 348, 6, 26, 26);
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        tableCard.add(searchIcon);

        final JTextField searchField = new JTextField("Search donation...");
        searchField.setBounds(contentW - 322, 6, 284, 26);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setForeground(new Color(148, 163, 184));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)));

        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search donation...")) {
                    searchField.setText("");
                    searchField.setForeground(new Color(51, 65, 85));
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search donation...");
                    searchField.setForeground(new Color(148, 163, 184));
                }
            }
        });

        styleTable();
        DefaultTableModel model = (DefaultTableModel) tblDonations.getModel();
        sorter = new TableRowSorter<>(model);
        tblDonations.setRowSorter(sorter);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String query = searchField.getText().trim();
                if (query.isEmpty() || query.equals("Search donation...")) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
                }
            }
        });
        tableCard.add(searchField);

        jScrollPane1.setBounds(6, 38, contentW - 32, tableH - 98);
        tableCard.add(jScrollPane1);

        cp.add(tableCard);

        // ──────────── BUTTON BAR ────────────
        int btnY = tableBottom + gap;
        int btnH = 38;
        int btnGap = 10;

        styleButton(btnDelete, new Color(220, 38, 38), 150, btnH);
        btnDelete.setBounds(pad, tableH - btnH - 14, 150, btnH);

        styleButton(btnBack, new Color(15, 23, 42), 150, btnH);
        btnBack.setBounds(contentW - 165, tableH - btnH - 14, 150, btnH);

        for (JButton btn : new JButton[]{btnDelete, btnBack}) {
            final Color origBtnBg = btn.getBackground();
            final Color hoverBtnBg = origBtnBg.brighter();
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(hoverBtnBg);
                    btn.repaint();
                }
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(origBtnBg);
                    btn.repaint();
                }
            });
        }
        tableCard.add(btnDelete);
        tableCard.add(btnBack);

        // ──────────── FOOTER ────────────
        JPanel footer = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        footer.setBounds(0, H - footerH, W, footerH);
        footer.setOpaque(false);

        JLabel fLeft = new JLabel("\u00a9 2026 Community Donation System");
        fLeft.setBounds(20, 0, 350, footerH);
        fLeft.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fLeft.setForeground(new Color(148, 163, 184));
        fLeft.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(fLeft);

        JLabel fCenter = new JLabel("Omar Bin Al-Khattab Mosque");
        fCenter.setBounds(W / 2 - 150, 0, 300, footerH);
        fCenter.setFont(new Font("Segoe UI", Font.BOLD, 11));
        fCenter.setForeground(new Color(147, 197, 253));
        fCenter.setHorizontalAlignment(SwingConstants.CENTER);
        fCenter.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(fCenter);

        JLabel fRight = new JLabel("Version 1.0.0");
        fRight.setBounds(W - 170, 0, 150, footerH);
        fRight.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fRight.setForeground(new Color(148, 163, 184));
        fRight.setHorizontalAlignment(SwingConstants.RIGHT);
        fRight.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(fRight);

        cp.add(footer);

        cp.remove(jPanel1);

        cp.revalidate();
        cp.repaint();
    }

    private void updateDateTime() {
        if (lblDateTime == null) return;
        java.text.SimpleDateFormat dateFmt = new java.text.SimpleDateFormat("EEE, MMM dd, yyyy");
        java.text.SimpleDateFormat timeFmt = new java.text.SimpleDateFormat("hh:mm a");
        java.util.Date now = new java.util.Date();
        lblDateTime.setText(dateFmt.format(now) + "  |  " + timeFmt.format(now));
    }

    private void styleTable() {
        JTableHeader header = tblDonations.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder());

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(15, 23, 42));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return label;
            }
        });

        tblDonations.setRowHeight(34);
        tblDonations.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDonations.setBackground(Color.WHITE);
        tblDonations.setGridColor(new Color(241, 245, 249));
        tblDonations.setSelectionBackground(new Color(59, 130, 246));
        tblDonations.setSelectionForeground(Color.WHITE);
        tblDonations.setShowHorizontalLines(true);
        tblDonations.setShowVerticalLines(false);
        tblDonations.setIntercellSpacing(new Dimension(0, 1));
        tblDonations.setFillsViewportHeight(true);

        tblDonations.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return c;
            }
        });

        tblDonations.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!isSelected) {
                    label.setForeground(new Color(22, 163, 74));
                }
                if (value != null) {
                    try {
                        double amount = Double.parseDouble(value.toString());
                        label.setText(String.format("$%,.2f", amount));
                    } catch (NumberFormatException e) {
                        label.setText(value.toString());
                    }
                }
                return label;
            }
        });

        jScrollPane1.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.trackColor = new Color(245, 247, 251);
                this.thumbColor = new Color(203, 213, 225);
            }
            @Override
            protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override
            protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                return btn;
            }
        });
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane1.setBorder(BorderFactory.createEmptyBorder());
    }

    private void styleButton(JButton btn, Color bg, int w, int h) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(w, h));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                super.paint(g, c);
                g2.dispose();
            }
        });
    }

    private JPanel createStatCard(String title, String value, Color accent, String subtitle) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 15, 15);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 15),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final Color ic = accent;
        JLabel iconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight());
                g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 20));
                g2.fillOval(0, 0, size, size);
                g2.setColor(new Color(ic.getRed(), ic.getGreen(), ic.getBlue(), 35));
                g2.fillOval(2, 2, size - 4, size - 4);
                g2.dispose();
            }
        };
        iconLabel.setPreferredSize(new Dimension(32, 32));
        iconLabel.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(new Color(100, 116, 139));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valLabel.setForeground(new Color(30, 58, 138));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        subLabel.setForeground(new Color(148, 163, 184));

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(1));
        textPanel.add(valLabel);
        textPanel.add(Box.createVerticalStrut(1));
        textPanel.add(subLabel);

        card.setLayout(new BorderLayout(10, 0));
        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.putClientProperty("valueLabel", valLabel);

        return card;
    }

    private void loadStats() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatTotal.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(DISTINCT user_id) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatCount.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COALESCE(SUM(amount),0) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble(1);
                    lblStatAmount.setText(String.format("$%,.0f", total));
                }
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COALESCE(AVG(amount),0) FROM donations");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    double avg = rs.getDouble(1);
                    lblStatAvg.setText(String.format("$%,.0f", avg));
                }
            }
        } catch (Exception e) {
            System.out.println("Stats load error: " + e.getMessage());
        }
    }

    public void loadDonations() {
        try {
            Connection con = DBConnection.getConnection();
            String sql =
                "SELECT d.donation_id, u.full_name, i.item_name, d.amount, d.message, d.date "
              + "FROM donations d "
              + "INNER JOIN users u ON d.user_id=u.user_id "
              + "INNER JOIN items i ON d.item_id=i.item_id";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblDonations.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("donation_id"),
                    rs.getString("full_name"),
                    rs.getString("item_name"),
                    rs.getDouble("amount"),
                    rs.getString("message"),
                    rs.getString("date")
                });
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenu1 = new javax.swing.JMenu();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonations = new javax.swing.JTable();
        txtSearch = new javax.swing.JTextField();
        btnDelete = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        jMenu1.setText("jMenu1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(49, 123, 151));

        jLabel1.setFont(new java.awt.Font("Yu Mincho Demibold", 1, 36));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("All Donations Management");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(209, 209, 209))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblDonations.setFont(new java.awt.Font("Yu Gothic UI Semilight", 1, 14));
        tblDonations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Donation ID", "Donor Name", "Item Name", "Amount", "Message", "Date"
            }
        ));
        tblDonations.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane1.setViewportView(tblDonations);

        txtSearch.setFont(new java.awt.Font("Yu Gothic UI Semilight", 1, 14));
        txtSearch.setName("txtSearch");

        btnDelete.setBackground(new java.awt.Color(164, 61, 61));
        btnDelete.setFont(new java.awt.Font("Yu Mincho Demibold", 1, 24));
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Delete");
        btnDelete.setBorderPainted(false);
        btnDelete.setFocusPainted(false);
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        btnBack.setBackground(new java.awt.Color(19, 82, 164));
        btnBack.setFont(new java.awt.Font("Yu Mincho Demibold", 1, 24));
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setText("Back");
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Tw Cen MT Condensed", 1, 24));
        jLabel3.setText("Search Donation:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(88, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 517, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(131, 131, 131))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnDelete)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBack)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int row = tblDonations.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a donation");
            return;
        }

        int donationId = Integer.parseInt(
                tblDonations.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this donation?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DBConnection.getConnection();

                int itemId = 0;
                try (PreparedStatement pstItem = con.prepareStatement(
                        "SELECT item_id FROM donations WHERE donation_id=?")) {
                    pstItem.setInt(1, donationId);
                    try (ResultSet rs = pstItem.executeQuery()) {
                        if (rs.next()) {
                            itemId = rs.getInt("item_id");
                        }
                    }
                }

                String sql = "DELETE FROM donations WHERE donation_id=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, donationId);
                pst.executeUpdate();

                if (itemId > 0) {
                    DBConnection.recalculateItem(itemId);
                }

                JOptionPane.showMessageDialog(this, "Donation deleted successfully");
                loadDonations();
                loadStats();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e);
            }
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        AdminDashboard admin = new AdminDashboard();
        admin.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ViewDonations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ViewDonations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ViewDonations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ViewDonations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ViewDonations().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnDelete;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblDonations;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
