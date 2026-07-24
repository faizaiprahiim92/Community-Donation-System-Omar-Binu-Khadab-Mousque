package community_donation;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;

public class userDonationsFrom extends javax.swing.JFrame {

    private int userId;

    private JLabel lblDateTime;
    private Timer clockTimer;
    private JLabel lblStatTotalDonations;
    private JLabel lblStatTotalAmount;
    private JLabel lblStatAvgAmount;
    private JLabel lblStatUpdatesLeft;
    private JTextField txtSearchBar;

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
        public Insets getBorderInsets(Component c) { return new Insets(radius / 2 + 1, radius / 2 + 1, radius / 2 + 1, radius / 2 + 1); }
    }

    public userDonationsFrom(int userId) {
        this.userId = userId;
        initComponents();
        loadMyDonations();
        setLocationRelativeTo(null);
        rebuildModernUI();
    }

    private void updateDateTime() {
        if (lblDateTime == null) return;
        java.text.SimpleDateFormat dateFmt = new java.text.SimpleDateFormat("EEE, MMM dd, yyyy");
        java.text.SimpleDateFormat timeFmt = new java.text.SimpleDateFormat("hh:mm a");
        java.util.Date now = new java.util.Date();
        lblDateTime.setText(dateFmt.format(now) + "  |  " + timeFmt.format(now));
    }

    private void loadMyDonations() {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
            "SELECT d.donation_id,"
          + "i.item_name,"
          + "d.amount,"
          + "d.message,"
          + "d.date,"
          + "(3-d.update_count) AS updates_left "
          + "FROM donations d "
          + "INNER JOIN items i "
          + "ON d.item_id=i.item_id "
          + "WHERE d.user_id=?";

            PreparedStatement pst =
            con.prepareStatement(sql);

            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            DefaultTableModel model =
            (DefaultTableModel) tblMyDonations.getModel();

            model.setRowCount(0);

            while (rs.next()) {

                model.addRow(new Object[]{

                    rs.getInt("donation_id"),
                    rs.getString("item_name"),
                    rs.getDouble("amount"),
                    rs.getString("message"),
                    rs.getString("date"),
                    rs.getInt("updates_left")

                });

            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, e);

        }
    }

    private void loadStats() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement(
                     "SELECT COUNT(*), COALESCE(SUM(amount),0), COALESCE(AVG(amount),0) FROM donations WHERE user_id=?")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        lblStatTotalDonations.setText(String.valueOf(rs.getInt(1)));
                        lblStatTotalAmount.setText(String.format("$%,.0f", rs.getDouble(2)));
                        lblStatAvgAmount.setText(String.format("$%,.0f", rs.getDouble(3)));
                    }
                }
            }
            try (PreparedStatement pst = con.prepareStatement(
                     "SELECT COALESCE(SUM(3 - update_count),0) FROM donations WHERE user_id=?")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        lblStatUpdatesLeft.setText(String.valueOf(rs.getInt(1)));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Stats load error: " + e.getMessage());
        }
    }

    private void styleTable() {
        JTableHeader header = tblMyDonations.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(new Color(255, 255, 255));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder());

        tblMyDonations.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(15, 23, 42));
                label.setForeground(new Color(255, 255, 255));
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return label;
            }
        });

        tblMyDonations.setRowHeight(34);
        tblMyDonations.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblMyDonations.setBackground(new Color(255, 255, 255));
        tblMyDonations.setGridColor(new Color(241, 245, 249));
        tblMyDonations.setSelectionBackground(new Color(59, 130, 246));
        tblMyDonations.setSelectionForeground(new Color(255, 255, 255));
        tblMyDonations.setShowHorizontalLines(true);
        tblMyDonations.setShowVerticalLines(false);
        tblMyDonations.setIntercellSpacing(new Dimension(0, 1));
        tblMyDonations.setFillsViewportHeight(true);

        tblMyDonations.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return c;
            }
        });

        tblMyDonations.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int updatesLeft = 0;
                try { updatesLeft = Integer.parseInt(value != null ? value.toString() : "0"); } catch (Exception ex) { }
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);
                if (!isSelected) {
                    switch (updatesLeft) {
                        case 3:
                            label.setBackground(new Color(220, 252, 231));
                            label.setForeground(new Color(22, 163, 74));
                            break;
                        case 2:
                            label.setBackground(new Color(255, 237, 213));
                            label.setForeground(new Color(234, 88, 12));
                            break;
                        case 1:
                            label.setBackground(new Color(254, 226, 226));
                            label.setForeground(new Color(220, 38, 38));
                            break;
                        default:
                            label.setBackground(new Color(229, 231, 235));
                            label.setForeground(new Color(75, 85, 99));
                            break;
                    }
                }
                label.setText("  " + updatesLeft + "  ");
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setBorder(BorderFactory.createCompoundBorder(
                    new RoundBorder(label.getForeground(), 10),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)
                ));
                return label;
            }
        });

        jScrollPane2.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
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
        jScrollPane2.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane2.setBorder(BorderFactory.createEmptyBorder());
    }

    private void rebuildModernUI() {
        setTitle("Community Donation System - My Donations");
        setMinimumSize(new Dimension(1050, 630));
        setSize(1200, 700);
        setResizable(false);
        setLocationRelativeTo(null);

        Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(null);
        cp.setBackground(new Color(245, 247, 251));

        int W = getWidth();
        int H = getHeight();
        int headerH = 50;
        int statH = 72;
        int pad = 12;
        int gap = 10;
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
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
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
        logoPanel.setBounds(14, 6, 36, 36);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 32, 32);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) { }
        logoPanel.add(logoLabel);
        header.add(logoPanel);

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 20));
        jLabel1.setForeground(Color.WHITE);
        jLabel1.setText("My Donations");
        jLabel1.setBounds(58, 4, 500, 22);
        header.add(jLabel1);

        lblSubtitle.setText("Manage and update your donations");
        lblSubtitle.setBounds(58, 26, 550, 16);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSubtitle.setForeground(new Color(147, 197, 253));
        header.add(lblSubtitle);

        // Avatar + user info
        JPanel avatarContainer = new JPanel(new BorderLayout(10, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.setBounds(W - 310, 5, 220, 40);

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
        avatarLabel.setPreferredSize(new Dimension(32, 32));
        try {
            ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/User Avatar.png"));
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaledAvatar));
        } catch (Exception e) {
            try {
                ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/Default User Avatar..png"));
                Image scaledAvatar = avatarIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledAvatar));
            } catch (Exception e2) { }
        }

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel("User");
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblRole = new JLabel("Member");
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
        dateCard.setBounds(W - 560, 6, 220, 36);

        lblDateTime = new JLabel();
        lblDateTime.setBounds(10, 2, 200, 14);
        lblDateTime.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblDateTime.setForeground(Color.WHITE);
        dateCard.add(lblDateTime);

        JLabel lblMosque = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosque.setBounds(10, 18, 200, 14);
        lblMosque.setFont(new Font("Segoe UI", Font.PLAIN, 8));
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

        JPanel statCard1 = createStatCard("Total Donations", "0", new Color(139, 92, 246), "All Donations");
        lblStatTotalDonations = (JLabel) statCard1.getClientProperty("valueLabel");
        statCard1.setBounds(pad, statY, cardW, statH);

        JPanel statCard2 = createStatCard("Total Amount", "$0", new Color(59, 130, 246), "Donated Sum");
        lblStatTotalAmount = (JLabel) statCard2.getClientProperty("valueLabel");
        statCard2.setBounds(pad + (cardW + cardGap), statY, cardW, statH);

        JPanel statCard3 = createStatCard("Average Amount", "$0", new Color(34, 197, 94), "Per Donation");
        lblStatAvgAmount = (JLabel) statCard3.getClientProperty("valueLabel");
        statCard3.setBounds(pad + (cardW + cardGap) * 2, statY, cardW, statH);

        JPanel statCard4 = createStatCard("Updates Left", "0", new Color(249, 115, 22), "Remaining Updates");
        lblStatUpdatesLeft = (JLabel) statCard4.getClientProperty("valueLabel");
        statCard4.setBounds(pad + (cardW + cardGap) * 3, statY, cardW, statH);

        for (JPanel c : new JPanel[]{statCard1, statCard2, statCard3, statCard4}) {
            c.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    c.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(180, 190, 210), 15),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                    c.setLocation(c.getX(), c.getY() - 3);
                    c.repaint();
                }
                public void mouseExited(MouseEvent e) {
                    c.setBorder(BorderFactory.createCompoundBorder(
                        new RoundBorder(new Color(226, 232, 240), 15),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                    c.setLocation(c.getX(), c.getY() + 3);
                    c.repaint();
                }
            });
            cp.add(c);
        }

        loadStats();

        // ──────────── FORM CARD ────────────
        int formY = statY + statH + gap;
        int formH = 232;

        JPanel formCard = new JPanel(null) {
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
        formCard.setOpaque(true);
        formCard.setBackground(Color.WHITE);
        formCard.setBounds(pad, formY, contentW, formH);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));

        JLabel formTitle = new JLabel("Update Donation");
        formTitle.setBounds(0, 4, 400, 16);
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        formTitle.setForeground(new Color(30, 58, 138));
        formCard.add(formTitle);

        int fieldY1 = 28;
        int fieldLabelW = 140;
        int fieldH = 36;
        int fieldGapY = 8;
        int innerW = contentW - 40;

        jLabel3.setText("Donation Amount");
        jLabel3.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jLabel3.setForeground(new Color(51, 65, 85));
        jLabel3.setBounds(0, fieldY1, fieldLabelW, fieldH);
        formCard.add(jLabel3);

        txtAmount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAmount.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        txtAmount.setBackground(new Color(248, 250, 252));
        txtAmount.setBounds(fieldLabelW + 5, fieldY1, innerW - fieldLabelW - 5, fieldH);
        formCard.add(txtAmount);

        int row2Y = fieldY1 + fieldH + fieldGapY;

        jLabel4.setText("Donation Message");
        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jLabel4.setForeground(new Color(51, 65, 85));
        jLabel4.setBounds(0, row2Y, fieldLabelW, fieldH);
        formCard.add(jLabel4);

        txtMessage.setColumns(35);
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtMessage.setLineWrap(true);
        txtMessage.setRows(4);
        txtMessage.setWrapStyleWord(true);
        txtMessage.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        txtMessage.setBackground(new Color(248, 250, 252));
        jScrollPane3.setViewportView(txtMessage);
        jScrollPane3.setBounds(fieldLabelW + 5, row2Y, innerW - fieldLabelW - 5, 72);
        formCard.add(jScrollPane3);

        int btnY = row2Y + 72 + 10;
        int btnH = 34;
        int btnGap = 12;
        int btnW = 180;

        styleButton(btnUpdate, new Color(34, 197, 94), btnW, btnH);
        btnUpdate.setBounds(0, btnY, btnW, btnH);
        formCard.add(btnUpdate);

        styleButton(btnBack, new Color(15, 23, 42), 150, btnH);
        btnBack.setBounds(btnW + btnGap, btnY, 150, btnH);
        formCard.add(btnBack);

        for (JButton btn : new JButton[]{btnUpdate, btnBack}) {
            final Color origBg = btn.getBackground();
            final Color hoverBg = origBg.brighter();
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(hoverBg);
                    btn.repaint();
                }
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(origBg);
                    btn.repaint();
                }
            });
        }

        cp.add(formCard);

        // ──────────── TABLE CARD ────────────
        int tableY = formY + formH + gap;
        int tableH = H - tableY - pad;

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
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel searchIcon = new JLabel("\uD83D\uDD0D");
        searchIcon.setBounds(contentW - 352, 6, 26, 24);
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        tableCard.add(searchIcon);

        txtSearchBar = new JTextField("Search my donations...");
        txtSearchBar.setBounds(contentW - 325, 6, 290, 24);
        txtSearchBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSearchBar.setForeground(new Color(148, 163, 184));
        txtSearchBar.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)));

        txtSearchBar.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtSearchBar.getText().equals("Search my donations...")) {
                    txtSearchBar.setText("");
                    txtSearchBar.setForeground(new Color(51, 65, 85));
                }
            }
            public void focusLost(FocusEvent e) {
                if (txtSearchBar.getText().isEmpty()) {
                    txtSearchBar.setText("Search my donations...");
                    txtSearchBar.setForeground(new Color(148, 163, 184));
                }
            }
        });

        styleTable();
        DefaultTableModel model = (DefaultTableModel) tblMyDonations.getModel();
        final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblMyDonations.setRowSorter(sorter);

        txtSearchBar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String query = txtSearchBar.getText().trim();
                if (query.isEmpty() || query.equals("Search my donations...")) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
                }
            }
        });
        tableCard.add(txtSearchBar);

        jScrollPane2.setBounds(8, 36, contentW - 40, tableH - 48);
        tableCard.add(jScrollPane2);

        cp.add(tableCard);

        cp.remove(jPanel1);

        cp.revalidate();
        cp.repaint();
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
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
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
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setForeground(new Color(100, 116, 139));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMyDonations = new javax.swing.JTable();
        btnUpdate = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtMessage = new javax.swing.JTextArea();
        cardPanel = new javax.swing.JPanel();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(244, 247, 252));
        setMinimumSize(new java.awt.Dimension(980, 670));

        jPanel1.setBackground(new java.awt.Color(41, 66, 146));
        jPanel1.setPreferredSize(new java.awt.Dimension(0, 80));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("My Donations");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(220, 232, 255));
        lblSubtitle.setText("Manage and update your donations");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(13, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(13, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(30, 58, 138));
        jLabel3.setText("Donation Amount");

        txtAmount.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAmount.setName("txtAmount"); // NOI18N
        txtAmount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAmountActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(30, 58, 138));
        jLabel4.setText("Donation Message");

        tblMyDonations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Donation ID",
                "Item Name",
                "Amount",
                "Message",
                "Date",
                "Updates Left"
            }
        ));
        tblMyDonations.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMyDonationsMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblMyDonations);

        btnUpdate.setBackground(new java.awt.Color(34, 197, 94));
        btnUpdate.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update Donation");
        btnUpdate.setPreferredSize(new java.awt.Dimension(180, 42));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnBack.setBackground(new java.awt.Color(37, 99, 235));
        btnBack.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setText("Back");
        btnBack.setPreferredSize(new java.awt.Dimension(150, 42));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        txtMessage.setColumns(35);
        txtMessage.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtMessage.setLineWrap(true);
        txtMessage.setRows(6);
        txtMessage.setWrapStyleWord(true);
        jScrollPane3.setViewportView(txtMessage);

        cardPanel.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jScrollPane2)
                .addGap(25, 25, 25))
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addComponent(jLabel4)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

    }// </editor-fold>//GEN-END:initComponents

    private void txtAmountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAmountActionPerformed
        try {

            Connection con = DBConnection.getConnection();

            String sql =
            "SELECT donations.donation_id,"
            + "items.item_name,"
            + "donations.amount,"
            + "donations.date,"
            + "donations.message "
            + "FROM donations "
            + "INNER JOIN items "
            + "ON donations.item_id=items.item_id "
            + "WHERE items.item_name LIKE ?";

            PreparedStatement pst =
            con.prepareStatement(sql);

            pst.setString(1,
                "%" + txtAmount.getText() + "%");

            ResultSet rs = pst.executeQuery();

            DefaultTableModel model =
            (DefaultTableModel) tblMyDonations.getModel();

            model.setRowCount(0);

            while (rs.next()) {

                model.addRow(new Object[]{

                    rs.getInt("donation_id"),
                    rs.getString("item_name"),
                    rs.getDouble("amount"),
                    rs.getString("date"),
                    rs.getString("message")

                });

            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, e);

        }

        // TODO add your handling code here:
    }//GEN-LAST:event_txtAmountActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed

    try {

        int row = tblMyDonations.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
            this,
            "Please select a donation");

            return;
        }

        int donationId =
        Integer.parseInt(
        tblMyDonations.getValueAt(row, 0).toString());

        Connection con =
        DBConnection.getConnection();

        String checkSql =
        "SELECT update_count, item_id "
      + "FROM donations "
      + "WHERE donation_id=? "
      + "AND user_id=?";

        PreparedStatement check =
        con.prepareStatement(checkSql);

        check.setInt(1, donationId);
        check.setInt(2, userId);

        ResultSet rs = check.executeQuery();

        if (rs.next()) {

            int count =
            rs.getInt("update_count");

            int itemId = rs.getInt("item_id");

            if (count >= 3) {

                JOptionPane.showMessageDialog(
                this,
                "Maximum update limit reached");

                return;
            }

            String sql =
            "UPDATE donations "
          + "SET amount=?,"
          + "message=?,"
          + "update_count=update_count+1 "
          + "WHERE donation_id=? "
          + "AND user_id=?";

            PreparedStatement pst =
            con.prepareStatement(sql);

            pst.setDouble(
            1,
            Double.parseDouble(
            txtAmount.getText()));

            pst.setString(
            2,
            txtMessage.getText());

            pst.setInt(
            3,
            donationId);

            pst.setInt(
            4,
            userId);

            pst.executeUpdate();

            DBConnection.recalculateItem(itemId);

            JOptionPane.showMessageDialog(
            this,
            "Donation Updated Successfully");

            loadMyDonations();
            styleTable();
            loadStats();

        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(this, e);

    }        // TODO add your handling code here:
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
    

dispose();       // TODO add your handling code here:
    }//GEN-LAST:event_btnBackActionPerformed

    private void tblMyDonationsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMyDonationsMouseClicked
       int row = tblMyDonations.getSelectedRow();

txtAmount.setText(
tblMyDonations.getValueAt(row, 2).toString());

txtMessage.setText(
tblMyDonations.getValueAt(row, 3).toString()); // TODO add your handling code here:
    }//GEN-LAST:event_tblMyDonationsMouseClicked

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(userDonationsFrom.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(userDonationsFrom.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(userDonationsFrom.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(userDonationsFrom.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
          new userDonationsFrom(1).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tblMyDonations;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextArea txtMessage;
    // End of variables declaration//GEN-END:variables
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel cardPanel;
}
