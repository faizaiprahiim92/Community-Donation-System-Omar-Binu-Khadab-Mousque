package community_donation;

import java.awt.Image;
import javax.swing.ImageIcon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class ManageUsers extends javax.swing.JFrame {

    public ManageUsers() {
        initComponents();
        loadUsers();
        btnClear.doClick();
        setLocationRelativeTo(null);
        rebuildModernUI();
    }

    private JTextField txtSearchBar;
    private JLabel lblStatTotal;
    private JLabel lblStatActive;
    private JLabel lblStatAdmins;
    private JLabel lblStatNew;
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

    private void styleTable() {
        javax.swing.table.JTableHeader header = tblUsers.getTableHeader();
        header.setBackground(new java.awt.Color(15, 23, 42));
        header.setForeground(new java.awt.Color(255, 255, 255));
        header.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        header.setOpaque(true);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder());

        tblUsers.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                javax.swing.JLabel label = (javax.swing.JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new java.awt.Color(15, 23, 42));
                label.setForeground(new java.awt.Color(255, 255, 255));
                label.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
                label.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                label.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, new java.awt.Color(30, 41, 59)),
                    javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return label;
            }
        });

        tblUsers.setRowHeight(34);
        tblUsers.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblUsers.setBackground(new java.awt.Color(255, 255, 255));
        tblUsers.setGridColor(new java.awt.Color(241, 245, 249));
        tblUsers.setSelectionBackground(new java.awt.Color(59, 130, 246));
        tblUsers.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblUsers.setShowHorizontalLines(true);
        tblUsers.setShowVerticalLines(false);
        tblUsers.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblUsers.setFillsViewportHeight(true);

        tblUsers.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? java.awt.Color.WHITE : new java.awt.Color(248, 250, 252));
                }
                return c;
            }
        });

        jScrollPane1.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override
            protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new java.awt.Dimension(0, 0));
                return btn;
            }
        });
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder());
    }

    private void rebuildModernUI() {
        setTitle("Community Donation System - Manage Users");
        setMinimumSize(new Dimension(980, 590));
        setSize(1120, 650);
        setLocationRelativeTo(null);

        Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(null);
        cp.setBackground(new Color(245, 247, 251));

        int W = getWidth();
        int H = getHeight();
        int headerH = 60;
        int pad = 12;
        int gap = 4;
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
        logoPanel.setBounds(16, 11, 38, 38);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 34, 34);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(34, 34, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) { }
        logoPanel.add(logoLabel);
        header.add(logoPanel);

        JLabel hTitle = new JLabel("Manage Users");
        hTitle.setBounds(64, 6, 500, 26);
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hTitle.setForeground(Color.WHITE);
        header.add(hTitle);

        JLabel hSub = new JLabel("Manage registered users and system accounts.");
        hSub.setBounds(64, 33, 550, 18);
        hSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hSub.setForeground(new Color(147, 197, 253));
        header.add(hSub);

        JPanel avatarContainer = new JPanel(new java.awt.BorderLayout(10, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.setBounds(W - 310, 8, 220, 44);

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
                g2.setStroke(new java.awt.BasicStroke(2f));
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
                Image scaledAvatar = avatarIcon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
                avatarLabel.setIcon(new ImageIcon(scaledAvatar));
            } catch (Exception e2) { }
        }

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new javax.swing.BoxLayout(userInfoPanel, javax.swing.BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel("Administrator");
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblRole = new JLabel("System Manager");
        lblRole.setForeground(new Color(147, 197, 253));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        userInfoPanel.add(lblUsername);
        userInfoPanel.add(lblRole);

        avatarContainer.add(avatarLabel, java.awt.BorderLayout.WEST);
        avatarContainer.add(userInfoPanel, java.awt.BorderLayout.CENTER);
        header.add(avatarContainer);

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
        dateCard.setBounds(W - 560, 10, 220, 40);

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

        // ──────────── FORM CARD ────────────
        int formY = headerH + gap;
        int formH = 178;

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
            BorderFactory.createEmptyBorder(7, 16, 5, 16)));

        JLabel formTitle = new JLabel("Add / Edit User");
        formTitle.setBounds(14, 6, 400, 18);
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formTitle.setForeground(new Color(30, 58, 138));
        formCard.add(formTitle);

        int fieldY1 = 28;
        int fieldLabelW = 110;
        int fieldH = 34;
        int fieldGapY = 2;
        int innerW = contentW - 40;
        int halfW = (innerW - fieldLabelW - 30 - fieldLabelW - 10) / 2;

        // Row 1: Full Name, Username
        JLabel lblFullName = new JLabel("Full Name:");
        styleLabel(lblFullName);
        lblFullName.setBounds(0, fieldY1, fieldLabelW, fieldH);
        formCard.add(lblFullName);

        styleTextField(txtFullName);
        txtFullName.setBounds(fieldLabelW + 5, fieldY1, halfW, fieldH);
        formCard.add(txtFullName);

        int col2X = fieldLabelW + halfW + 25;
        JLabel lblUsername2 = new JLabel("Username:");
        styleLabel(lblUsername2);
        lblUsername2.setBounds(col2X, fieldY1, fieldLabelW + 10, fieldH);
        formCard.add(lblUsername2);

        styleTextField(txtUsername);
        txtUsername.setBounds(col2X + fieldLabelW + 15, fieldY1, halfW, fieldH);
        formCard.add(txtUsername);

        // Row 2: Password, Confirm Password
        int row2Y = fieldY1 + fieldH + fieldGapY;
        JLabel lblPassword = new JLabel("Password:");
        styleLabel(lblPassword);
        lblPassword.setBounds(0, row2Y, fieldLabelW, fieldH);
        formCard.add(lblPassword);

        styleTextField(txtPassword);
        txtPassword.setBounds(fieldLabelW + 5, row2Y, halfW, fieldH);
        txtPassword.setEchoChar('\u2022');
        formCard.add(txtPassword);

        JLabel lblConfirm = new JLabel("Confirm Password:");
        styleLabel(lblConfirm);
        lblConfirm.setBounds(col2X, row2Y, fieldLabelW + 10, fieldH);
        formCard.add(lblConfirm);

        styleTextField(txtConfirmPassword);
        txtConfirmPassword.setBounds(col2X + fieldLabelW + 15, row2Y, halfW, fieldH);
        txtConfirmPassword.setEchoChar('\u2022');
        formCard.add(txtConfirmPassword);

        // Row 3: Secret Question, Secret Answer
        int row3Y = row2Y + fieldH + fieldGapY;
        JLabel lblSecretQ = new JLabel("Secret Question:");
        styleLabel(lblSecretQ);
        lblSecretQ.setBounds(0, row3Y, fieldLabelW + 20, fieldH);
        formCard.add(lblSecretQ);

        styleTextField(txtSecretQuestion);
        txtSecretQuestion.setBounds(fieldLabelW + 25, row3Y, halfW, fieldH);
        formCard.add(txtSecretQuestion);

        JLabel lblSecretA = new JLabel("Secret Answer:");
        styleLabel(lblSecretA);
        lblSecretA.setBounds(col2X, row3Y, fieldLabelW + 10, fieldH);
        formCard.add(lblSecretA);

        styleTextField(txtSecretAnswer);
        txtSecretAnswer.setBounds(col2X + fieldLabelW + 15, row3Y, halfW, fieldH);
        formCard.add(txtSecretAnswer);

        // Row 4: Buttons
        int btnY = row3Y + fieldH + 3;
        int btnH = 32;
        int btnGap = 12;
        int btnW = (innerW - 4 * btnGap) / 5;

        styleButton(btnAdd, new Color(34, 139, 94), btnW, btnH);
        btnAdd.setBounds(0, btnY, btnW, btnH);
        formCard.add(btnAdd);

        styleButton(btnUpdate, new Color(59, 130, 246), btnW, btnH);
        btnUpdate.setBounds(btnW + btnGap, btnY, btnW, btnH);
        formCard.add(btnUpdate);

        styleButton(btnDelete, new Color(220, 38, 38), btnW, btnH);
        btnDelete.setBounds(2 * (btnW + btnGap), btnY, btnW, btnH);
        formCard.add(btnDelete);

        styleButton(btnClear, new Color(100, 116, 139), btnW, btnH);
        btnClear.setBounds(3 * (btnW + btnGap), btnY, btnW, btnH);
        formCard.add(btnClear);

        styleButton(btnBack, new Color(15, 23, 42), btnW, btnH);
        btnBack.setBounds(4 * (btnW + btnGap), btnY, btnW, btnH);
        formCard.add(btnBack);

        for (JButton btn : new JButton[]{btnAdd, btnUpdate, btnDelete, btnClear, btnBack}) {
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
        int maxTableH = 340;
        int availableTableH = H - footerH - gap - tableY;
        int tableH = Math.min(maxTableH, availableTableH);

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
            BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel searchIcon = new JLabel("\uD83D\uDD0D");
        searchIcon.setBounds(contentW - 352, 8, 28, 28);
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        tableCard.add(searchIcon);

        txtSearchBar = new JTextField("Search user...");
        txtSearchBar.setBounds(contentW - 325, 8, 290, 28);
        txtSearchBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSearchBar.setForeground(new Color(148, 163, 184));
        txtSearchBar.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)));

        txtSearchBar.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtSearchBar.getText().equals("Search user...")) {
                    txtSearchBar.setText("");
                    txtSearchBar.setForeground(new Color(51, 65, 85));
                }
            }
            public void focusLost(FocusEvent e) {
                if (txtSearchBar.getText().isEmpty()) {
                    txtSearchBar.setText("Search user...");
                    txtSearchBar.setForeground(new Color(148, 163, 184));
                }
            }
        });

        styleTable();
        DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
        final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tblUsers.setRowSorter(sorter);

        txtSearchBar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String query = txtSearchBar.getText().trim();
                if (query.isEmpty() || query.equals("Search user...")) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
                }
            }
        });
        tableCard.add(txtSearchBar);

        jScrollPane1.setBounds(8, 42, contentW - 40, tableH - 58);
        tableCard.add(jScrollPane1);

        cp.add(tableCard);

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
        fLeft.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        fLeft.setForeground(new Color(148, 163, 184));
        fLeft.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(fLeft);

        JLabel fCenter = new JLabel("Omar Bin Al-Khattab Mosque");
        fCenter.setBounds(W / 2 - 150, 0, 300, footerH);
        fCenter.setFont(new Font("Segoe UI", Font.BOLD, 10));
        fCenter.setForeground(new Color(147, 197, 253));
        fCenter.setHorizontalAlignment(SwingConstants.CENTER);
        fCenter.setVerticalAlignment(SwingConstants.CENTER);
        footer.add(fCenter);

        JLabel fRight = new JLabel("Version 1.0.0");
        fRight.setBounds(W - 170, 0, 150, footerH);
        fRight.setFont(new Font("Segoe UI", Font.PLAIN, 10));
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

    private void styleLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(51, 65, 85));
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        tf.setBackground(new Color(248, 250, 252));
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
            BorderFactory.createEmptyBorder(13, 14, 5, 14)));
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
        textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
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

        card.setLayout(new java.awt.BorderLayout(10, 0));
        card.add(iconLabel, java.awt.BorderLayout.WEST);
        card.add(textPanel, java.awt.BorderLayout.CENTER);
        card.putClientProperty("valueLabel", valLabel);

        return card;
    }

    private void loadStats() {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatTotal.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatActive.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatAdmins.setText(String.valueOf(rs.getInt(1)));
            }
            try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM users WHERE MONTH(created_at) = MONTH(CURDATE()) AND YEAR(created_at) = YEAR(CURDATE())");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) lblStatNew.setText(String.valueOf(rs.getInt(1)));
            }
        } catch (Exception e) {
            System.out.println("Stats load error: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();
        btnBack = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        txtFullName = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        txtConfirmPassword = new javax.swing.JPasswordField();
        txtSecretQuestion = new javax.swing.JTextField();
        txtSecretAnswer = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(49, 123, 151));

        jLabel1.setFont(new java.awt.Font("Yu Mincho Demibold", 1, 36));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Manage Users");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(365, 365, 365))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblUsers.setFont(new java.awt.Font("Yu Gothic UI Semilight", 1, 14));
        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Full Name", "Username", "Password", "Secret Question", "Secret Answer", "Created At"
            }
        ));
        tblUsers.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tblUsers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUsersMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblUsers);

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

        btnDelete.setBackground(new java.awt.Color(220, 38, 38));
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

        btnUpdate.setBackground(new java.awt.Color(59, 130, 246));
        btnUpdate.setFont(new java.awt.Font("Yu Mincho Demibold", 1, 24));
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Update");
        btnUpdate.setBorderPainted(false);
        btnUpdate.setFocusPainted(false);
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnClear.setBackground(new java.awt.Color(71, 85, 105));
        btnClear.setFont(new java.awt.Font("Yu Mincho", 1, 18));
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        btnAdd.setBackground(new java.awt.Color(34, 139, 94));
        btnAdd.setFont(new java.awt.Font("Yu Mincho", 1, 18));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void loadUsers() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM users");
             ResultSet rs = pst.executeQuery()) {

            DefaultTableModel model = (DefaultTableModel) tblUsers.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("secret_question"),
                    rs.getString("secret_answer"),
                    rs.getString("created_at")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        AdminDashboard admin = new AdminDashboard();
        admin.setVisible(true);
        dispose();
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        try {
            int row = tblUsers.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select User First");
                return;
            }
            int userId = Integer.parseInt(tblUsers.getValueAt(row, 0).toString());
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement("DELETE FROM users WHERE user_id=?");
            pst.setInt(1, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "User Deleted");
            loadUsers();
            loadStats();
            btnClear.doClick();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {
            int row = tblUsers.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select User First");
                return;
            }
            int userId = Integer.parseInt(tblUsers.getValueAt(row, 0).toString());

            if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!");
                return;
            }

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(
                    "UPDATE users SET full_name=?, username=?, password=?, secret_question=?, secret_answer=? WHERE user_id=?")) {

                pst.setString(1, txtFullName.getText());
                pst.setString(2, txtUsername.getText());
                pst.setString(3, txtPassword.getText());
                pst.setString(4, txtSecretQuestion.getText());
                pst.setString(5, txtSecretAnswer.getText());
                pst.setInt(6, userId);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Updated");
                loadUsers();
                loadStats();
                btnClear.doClick();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        txtFullName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtConfirmPassword.setText("");
        txtSecretQuestion.setText("");
        txtSecretAnswer.setText("");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        try {
            if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!");
                return;
            }

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO users(full_name, username, password, secret_question, secret_answer) VALUES(?,?,?,?,?)")) {

                pst.setString(1, txtFullName.getText());
                pst.setString(2, txtUsername.getText());
                pst.setString(3, txtPassword.getText());
                pst.setString(4, txtSecretQuestion.getText());
                pst.setString(5, txtSecretAnswer.getText());
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Added Successfully");
                loadUsers();
                loadStats();
                btnClear.doClick();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString());
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void tblUsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUsersMouseClicked
        int row = tblUsers.getSelectedRow();
        txtFullName.setText(tblUsers.getValueAt(row, 1).toString());
        txtUsername.setText(tblUsers.getValueAt(row, 2).toString());
        txtPassword.setText(tblUsers.getValueAt(row, 3).toString());
        txtConfirmPassword.setText("");
        txtSecretQuestion.setText(tblUsers.getValueAt(row, 4).toString());
        txtSecretAnswer.setText(tblUsers.getValueAt(row, 5).toString());
    }//GEN-LAST:event_tblUsersMouseClicked

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ManageUsers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManageUsers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManageUsers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManageUsers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ManageUsers().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblUsers;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JPasswordField txtConfirmPassword;
    private javax.swing.JTextField txtSecretQuestion;
    private javax.swing.JTextField txtSecretAnswer;
    // End of variables declaration//GEN-END:variables
}
