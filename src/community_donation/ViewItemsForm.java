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
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ViewItemsForm extends javax.swing.JFrame {

    private JTextField txtSearchBar;
    private JLabel lblStatTotal;
    private JLabel lblStatOpen;
    private JLabel lblStatClosed;
    private JLabel lblStatAvailable;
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

    public ViewItemsForm() {
        initComponents();
        rebuildModernUI();
        loadItems();

        addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowGainedFocus(java.awt.event.WindowEvent e) {
                loadItems();
                loadStats();
            }
        });
    }

    private void rebuildModernUI() {
        setTitle("Community Donation System - View Donation Projects");
        setMinimumSize(new Dimension(980, 590));
        setSize(1120, 650);
        setResizable(false);
        setLocationRelativeTo(null);

        Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(null);
        cp.setBackground(new Color(245, 247, 251));

        int W = getWidth();
        int H = getHeight();
        int headerH = 50;
        int statH = 82;
        int pad = 12;
        int gap = 4;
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
        logoPanel.setBounds(16, 7, 36, 36);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 34, 34);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(34, 34, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) { }
        logoPanel.add(logoLabel);
        header.add(logoPanel);

        JLabel hTitle = new JLabel("Available Donation Projects");
        hTitle.setBounds(62, 4, 500, 24);
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        hTitle.setForeground(Color.WHITE);
        header.add(hTitle);

        JLabel hSub = new JLabel("Browse available community donation projects.");
        hSub.setBounds(62, 28, 550, 18);
        hSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hSub.setForeground(new Color(147, 197, 253));
        header.add(hSub);

        // Avatar + user info
        JPanel avatarContainer = new JPanel(new BorderLayout(10, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.setBounds(W - 310, 6, 220, 40);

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
        avatarLabel.setPreferredSize(new Dimension(36, 36));
        try {
            ImageIcon avatarIcon = new ImageIcon(getClass().getResource("Images/User Avatar.png"));
            Image scaledAvatar = avatarIcon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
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
        dateCard.setBounds(W - 560, 6, 220, 38);

        lblDateTime = new JLabel();
        lblDateTime.setBounds(10, 3, 200, 16);
        lblDateTime.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblDateTime.setForeground(Color.WHITE);
        dateCard.add(lblDateTime);

        JLabel lblMosque = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosque.setBounds(10, 20, 200, 15);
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

        JPanel statCard1 = createStatCard("Total Projects", "0", new Color(139, 92, 246), "All Items");
        lblStatTotal = (JLabel) statCard1.getClientProperty("valueLabel");
        statCard1.setBounds(pad, statY, cardW, statH);

        JPanel statCard2 = createStatCard("Open Projects", "0", new Color(59, 130, 246), "Needs Donations");
        lblStatOpen = (JLabel) statCard2.getClientProperty("valueLabel");
        statCard2.setBounds(pad + (cardW + cardGap), statY, cardW, statH);

        JPanel statCard3 = createStatCard("Closed Projects", "0", new Color(34, 197, 94), "Fully Donated");
        lblStatClosed = (JLabel) statCard3.getClientProperty("valueLabel");
        statCard3.setBounds(pad + (cardW + cardGap) * 2, statY, cardW, statH);

        JPanel statCard4 = createStatCard("Available Items", "0", new Color(249, 115, 22), "Ready to Donate");
        lblStatAvailable = (JLabel) statCard4.getClientProperty("valueLabel");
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
                        BorderFactory.createEmptyBorder(15, 14, 7, 14)));
                    c.setLocation(c.getX(), c.getY() + 3);
                    c.repaint();
                }
            });
            cp.add(c);
        }

        loadStats();

        // ──────────── TABLE CARD ────────────
        int tableY = statY + statH + gap;
        int tableH = H - tableY - gap;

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
        searchIcon.setBounds(contentW - 348, 20, 24, 28);
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        tableCard.add(searchIcon);

        txtSearchBar = new JTextField("Search donation project...");
        txtSearchBar.setBounds(contentW - 324, 20, 290, 28);
        txtSearchBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtSearchBar.setForeground(new Color(148, 163, 184));
        txtSearchBar.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)));

        txtSearchBar.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtSearchBar.getText().equals("Search donation project...")) {
                    txtSearchBar.setText("");
                    txtSearchBar.setForeground(new Color(51, 65, 85));
                }
            }
            public void focusLost(FocusEvent e) {
                if (txtSearchBar.getText().isEmpty()) {
                    txtSearchBar.setText("Search donation project...");
                    txtSearchBar.setForeground(new Color(148, 163, 184));
                }
            }
        });

        styleTable();
        DefaultTableModel model = (DefaultTableModel) tblItems.getModel();
        final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblItems.setRowSorter(sorter);

        txtSearchBar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String query = txtSearchBar.getText().trim();
                if (query.isEmpty() || query.equals("Search donation project...")) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
                }
            }
        });
        tableCard.add(txtSearchBar);

        jScrollPane2.setBounds(6, 56, contentW - 36, tableH - 76);
        tableCard.add(jScrollPane2);

        cp.add(tableCard);

        // ──────────── BUTTON BAR ────────────
        int btnH = 36;

        btnBack.setBackground(new Color(15, 23, 42));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setPreferredSize(new Dimension(150, btnH));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setContentAreaFilled(false);
        btnBack.setOpaque(false);
        btnBack.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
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
        btnBack.setBounds(contentW - 165, tableH - btnH - 8, 150, btnH);

        final Color origBg = new Color(15, 23, 42);
        final Color hoverBg = origBg.brighter();
        btnBack.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnBack.setBackground(hoverBg);
                btnBack.repaint();
            }
            public void mouseExited(MouseEvent e) {
                btnBack.setBackground(origBg);
                btnBack.repaint();
            }
        });
        tableCard.add(btnBack);

        cp.add(tableCard);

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
        JTableHeader header = tblItems.getTableHeader();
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

        tblItems.setRowHeight(34);
        tblItems.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblItems.setBackground(Color.WHITE);
        tblItems.setGridColor(new Color(241, 245, 249));
        tblItems.setSelectionBackground(new Color(59, 130, 246));
        tblItems.setSelectionForeground(Color.WHITE);
        tblItems.setShowHorizontalLines(true);
        tblItems.setShowVerticalLines(false);
        tblItems.setIntercellSpacing(new Dimension(0, 1));
        tblItems.setFillsViewportHeight(true);

        tblItems.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return c;
            }
        });

        tblItems.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value != null ? value.toString() : "";
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);
                if (!isSelected) {
                    switch (status) {
                        case "Open":
                            label.setBackground(new Color(220, 252, 231));
                            label.setForeground(new Color(22, 163, 74));
                            break;
                        case "Closed":
                            label.setBackground(new Color(229, 231, 235));
                            label.setForeground(new Color(107, 114, 128));
                            break;
                        case "Cancelled":
                            label.setBackground(new Color(254, 226, 226));
                            label.setForeground(new Color(220, 38, 38));
                            break;
                        default:
                            label.setBackground(Color.WHITE);
                            label.setForeground(new Color(51, 65, 85));
                    }
                }
                label.setText("  " + status + "  ");
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setBorder(BorderFactory.createCompoundBorder(
                    new RoundBorder(label.getForeground(), 10),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)));
                return label;
            }
        });

        jScrollPane2.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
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
        jScrollPane2.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane2.setBorder(BorderFactory.createEmptyBorder());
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
            BorderFactory.createEmptyBorder(15, 14, 7, 14)));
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

    private void loadStats() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatTotal.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items WHERE status='Open'");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatOpen.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM items WHERE status='Closed'");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatClosed.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement(
                     "SELECT COUNT(*) FROM items WHERE status='Open' AND remaining_amount > 0");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatAvailable.setText(String.valueOf(rs.getInt(1)));
            }
        } catch (Exception e) {
            System.out.println("Stats load error: " + e.getMessage());
        }
    }

    private void loadItems() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblItems.getModel();
            model.setRowCount(0);

            Connection con = DBConnection.getConnection();
            String sql =
                "SELECT i.item_name, i.description, i.needed_amount, "
              + "COALESCE(SUM(d.amount), 0) AS collected_amount, "
              + "GREATEST(i.needed_amount - COALESCE(SUM(d.amount), 0), 0) AS remaining_amount, "
              + "i.status "
              + "FROM items i "
              + "LEFT JOIN donations d ON i.item_id = d.item_id "
              + "WHERE i.status = 'Open' "
              + "GROUP BY i.item_name, i.description, i.needed_amount, i.status";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            System.out.println("Loading donation projects...");

            while (rs.next()) {
                System.out.println("Found: " + rs.getString("item_name"));
                model.addRow(new Object[]{
                    rs.getString("item_name"),
                    rs.getString("description"),
                    rs.getDouble("needed_amount"),
                    rs.getDouble("collected_amount"),
                    rs.getDouble("remaining_amount"),
                    rs.getString("status")
                });
            }

            System.out.println("Rows loaded: " + model.getRowCount());

            tblItems.revalidate();
            tblItems.repaint();
        } catch (Exception e) {
            System.out.println("loadItems error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        cardPanel = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblItems = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(245, 247, 251));
        setMinimumSize(new java.awt.Dimension(950, 620));

        jPanel1.setBackground(new java.awt.Color(30, 58, 138));
        jPanel1.setPreferredSize(new java.awt.Dimension(0, 70));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Available Donation Projects");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15));
        lblSubtitle.setForeground(new java.awt.Color(199, 219, 255));
        lblSubtitle.setText("Browse available community donation projects.");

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
                .addContainerGap(10, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(0, Short.MAX_VALUE))
        );

        cardPanel.setBackground(new java.awt.Color(255, 255, 255));

        tblItems.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Item Name", "Description", "Target Amount", "Collected Amount", "Remaining Amount", "Status"
            }
        ));
        tblItems.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblItemsMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblItems);

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2)
                .addGap(18, 18, 18))
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2)
                .addGap(18, 18, 18))
        );

        btnBack.setBackground(new java.awt.Color(37, 99, 235));
        btnBack.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setText("Back");
        btnBack.setPreferredSize(new java.awt.Dimension(150, 48));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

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
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tblItemsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblItemsMouseClicked
    }//GEN-LAST:event_tblItemsMouseClicked

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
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
            java.util.logging.Logger.getLogger(ViewItemsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ViewItemsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ViewItemsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ViewItemsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ViewItemsForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblItems;
    // End of variables declaration//GEN-END:variables
}
