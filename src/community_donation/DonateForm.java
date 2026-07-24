package community_donation;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DonateForm extends javax.swing.JFrame {

    private int userId;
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

    public DonateForm(int userId) {
        this.userId = userId;
        initComponents();
        loadItems();
        setLocationRelativeTo(null);
        rebuildModernUI();
    }

    public void loadItems() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement("SELECT item_name FROM items WHERE status='Open'");
             ResultSet rs = pst.executeQuery()) {
            cmbItems.removeAllItems();
            while (rs.next()) {
                cmbItems.addItem(rs.getString("item_name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        cardPanel = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbItems = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtMessage = new javax.swing.JTextArea();
        btnDonate = new javax.swing.JButton();
        ClearBtn = new javax.swing.JButton();
        BackBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(245, 247, 251));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(30, 58, 138));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Make a Donation");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(199, 219, 255));
        lblSubtitle.setText("Support Omar Bin Al-Khattab Mosque");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lblSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        cardPanel.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(30, 58, 138));
        jLabel2.setText("Donation Amount (USD)");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(30, 58, 138));
        jLabel3.setText("Donation Category");

        txtAmount.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAmount.setName("txtAmount"); // NOI18N
        txtAmount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAmountActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(30, 58, 138));
        jLabel4.setText("Donation Message (Optional)");

        cmbItems.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbItems.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtMessage.setColumns(35);
        txtMessage.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtMessage.setLineWrap(true);
        txtMessage.setRows(6);
        txtMessage.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtMessage);

        btnDonate.setBackground(new java.awt.Color(34, 197, 94));
        btnDonate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnDonate.setForeground(new java.awt.Color(255, 255, 255));
        btnDonate.setText("Donate");
        btnDonate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDonateActionPerformed(evt);
            }
        });

        ClearBtn.setBackground(new java.awt.Color(100, 116, 139));
        ClearBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        ClearBtn.setForeground(new java.awt.Color(255, 255, 255));
        ClearBtn.setText("Clear");
        ClearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClearBtnActionPerformed(evt);
            }
        });

        BackBtn.setBackground(new java.awt.Color(37, 99, 235));
        BackBtn.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        BackBtn.setForeground(new java.awt.Color(255, 255, 255));
        BackBtn.setText("Back");
        BackBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BackBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout cardPanelLayout = new javax.swing.GroupLayout(cardPanel);
        cardPanel.setLayout(cardPanelLayout);
        cardPanelLayout.setHorizontalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardPanelLayout.createSequentialGroup()
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(cardPanelLayout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbItems, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, cardPanelLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDonate, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(ClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(BackBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(25, 25, 25))
        );
        cardPanelLayout.setVerticalGroup(
            cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, cardPanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbItems, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(35, 35, 35)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(35, 35, 35)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(66, 66, 66)
                .addGroup(cardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BackBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDonate, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(cardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        setBounds(0, 0, 762, 577);
    }// </editor-fold>//GEN-END:initComponents

    private void txtAmountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAmountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAmountActionPerformed

    private void ClearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearBtnActionPerformed
txtAmount.setText("");

txtMessage.setText("");

      // TODO add your handling code here:
    }//GEN-LAST:event_ClearBtnActionPerformed

    private void BackBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackBtnActionPerformed
    dispose();        // TODO add your handling code here:
    }//GEN-LAST:event_BackBtnActionPerformed

    private void btnDonateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDonateActionPerformed
      try{

          if (cmbItems.getSelectedItem() == null) {
              JOptionPane.showMessageDialog(this, "Please select a donation project.");
              return;
          }

          String itemName = cmbItems.getSelectedItem().toString();

          int itemId = 0;
          String itemStatus = "Open";
          try (Connection con = DBConnection.getConnection();
               PreparedStatement pstItem = con.prepareStatement(
                    "SELECT item_id, status FROM items WHERE item_name=?")) {
              pstItem.setString(1, itemName);
              try (ResultSet rs = pstItem.executeQuery()) {
                  if (rs.next()) {
                      itemId = rs.getInt("item_id");
                      itemStatus = rs.getString("status");
                  }
              }
          }

          if (itemId == 0) {
              JOptionPane.showMessageDialog(this, "Item not found.");
              return;
          }

          if ("Closed".equals(itemStatus) || "Cancelled".equals(itemStatus)) {
              JOptionPane.showMessageDialog(this,
                  "This donation project has been completed. No further donations are accepted.");
              return;
          }

          double amount = Double.parseDouble(txtAmount.getText());

          if (amount <= 0) {
              JOptionPane.showMessageDialog(this, "Please enter a valid donation amount.");
              return;
          }

          int confirm = JOptionPane.showConfirmDialog(
                  this,
                  "Are you sure the information is correct?",
                  "Confirm Donation",
                  JOptionPane.OK_CANCEL_OPTION
          );

          if(confirm == JOptionPane.OK_OPTION){

              try (Connection con = DBConnection.getConnection()) {

                  try (PreparedStatement pst = con.prepareStatement(
                          "INSERT INTO donations(user_id,item_id,amount,message,date) VALUES(?,?,?,?,?)")) {

                      pst.setInt(1, userId);
                      pst.setInt(2, itemId);
                      pst.setDouble(3, amount);
                      pst.setString(4, txtMessage.getText());
                      pst.setDate(5, new java.sql.Date(System.currentTimeMillis()));
                      pst.executeUpdate();
                  }

                  DBConnection.recalculateItem(itemId);
              }

              JOptionPane.showMessageDialog(this,
                      "Thank you for your donation!");

              txtAmount.setText("");
              txtMessage.setText("");
              loadItems();
          }

}catch(Exception e){

    JOptionPane.showMessageDialog(this, e);

}// TODO add your handling code here:
    }//GEN-LAST:event_btnDonateActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DonateForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DonateForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DonateForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DonateForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DonateForm(2).setVisible(true);
            }
        });
    }

    private void rebuildModernUI() {
        setTitle("Community Donation System - Make a Donation");
        setMinimumSize(new Dimension(780, 560));
        setSize(850, 650);
        setLocationRelativeTo(null);

        Container cp = getContentPane();
        cp.removeAll();
        cp.setLayout(null);
        cp.setBackground(new Color(245, 247, 251));

        int W = getWidth();
        int H = getHeight();
        int headerH = 70;
        int footerH = 32;
        int pad = 25;
        int gap = 20;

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
        logoPanel.setBounds(18, 13, 44, 44);

        JLabel logoLabel = new JLabel();
        logoLabel.setBounds(2, 2, 40, 40);
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("download (1).png"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledLogo));
        } catch (Exception e) { }
        logoPanel.add(logoLabel);
        header.add(logoPanel);

        JLabel hTitle = new JLabel("Make a Donation");
        hTitle.setBounds(72, 8, 500, 30);
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        hTitle.setForeground(Color.WHITE);
        header.add(hTitle);

        JLabel hSub = new JLabel("Support Omar Bin Al-Khattab Mosque");
        hSub.setBounds(72, 38, 550, 20);
        hSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hSub.setForeground(new Color(147, 197, 253));
        header.add(hSub);

        // Avatar + user info
        JPanel avatarContainer = new JPanel(new java.awt.BorderLayout(10, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.setBounds(W - 310, 10, 220, 50);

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
        userInfoPanel.setLayout(new javax.swing.BoxLayout(userInfoPanel, javax.swing.BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);
        JLabel lblUsername = new JLabel("Donor");
        lblUsername.setForeground(Color.WHITE);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel lblRole = new JLabel("Community Member");
        lblRole.setForeground(new Color(147, 197, 253));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        userInfoPanel.add(lblUsername);
        userInfoPanel.add(lblRole);

        avatarContainer.add(avatarLabel, java.awt.BorderLayout.WEST);
        avatarContainer.add(userInfoPanel, java.awt.BorderLayout.CENTER);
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
        dateCard.setBounds(W - 560, 12, 230, 46);

        lblDateTime = new JLabel();
        lblDateTime.setBounds(10, 4, 210, 18);
        lblDateTime.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDateTime.setForeground(Color.WHITE);
        dateCard.add(lblDateTime);

        JLabel lblMosque = new JLabel("Omar Bin Al-Khattab Mosque");
        lblMosque.setBounds(10, 24, 210, 16);
        lblMosque.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        lblMosque.setForeground(new Color(147, 197, 253));
        dateCard.add(lblMosque);

        header.add(dateCard);

        updateDateTime();
        clockTimer = new Timer(1000, e -> updateDateTime());
        clockTimer.start();

        cp.add(header);

        // ──────────── FORM CARD ────────────
        int contentW = W - 2 * pad;
        int formY = headerH + gap;
        int formCardW = Math.min(contentW, 600);
        int formCardX = (W - formCardW) / 2;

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

        int innerW = formCardW - 60;

        // Form title with blue icon accent
        JLabel formTitleIcon = new JLabel("\u2764");
        formTitleIcon.setBounds(20, 18, 30, 28);
        formTitleIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        formTitleIcon.setForeground(new Color(59, 130, 246));
        formCard.add(formTitleIcon);

        JLabel formTitle = new JLabel("Donation Details");
        formTitle.setBounds(50, 18, 400, 28);
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        formTitle.setForeground(new Color(30, 58, 138));
        formCard.add(formTitle);

        int fieldY = 58;
        int fieldH = 36;
        int labelH = 22;
        int fieldGap = 12;

        // Row 1: Category
        JLabel lblCat = new JLabel("Donation Category");
        styleLabel(lblCat);
        lblCat.setBounds(20, fieldY, innerW, labelH);
        formCard.add(lblCat);

        cmbItems.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbItems.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        cmbItems.setBounds(20, fieldY + labelH + 4, innerW, fieldH);
        formCard.add(cmbItems);

        // Row 2: Amount
        int row2Y = fieldY + labelH + 4 + fieldH + fieldGap;
        JLabel lblAmt = new JLabel("Donation Amount (USD)");
        styleLabel(lblAmt);
        lblAmt.setBounds(20, row2Y, innerW, labelH);
        formCard.add(lblAmt);

        styleTextField(txtAmount);
        txtAmount.setBounds(20, row2Y + labelH + 4, innerW, fieldH);
        formCard.add(txtAmount);

        // Row 3: Message
        int row3Y = row2Y + labelH + 4 + fieldH + fieldGap;
        JLabel lblMsg = new JLabel("Donation Message (Optional)");
        styleLabel(lblMsg);
        lblMsg.setBounds(20, row3Y, innerW, labelH);
        formCard.add(lblMsg);

        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMessage.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        txtMessage.setBackground(new Color(248, 250, 252));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        jScrollPane1.setBorder(BorderFactory.createEmptyBorder());
        jScrollPane1.getViewport().setBackground(new Color(248, 250, 252));
        jScrollPane1.setBounds(20, row3Y + labelH + 4, innerW, 100);
        formCard.add(jScrollPane1);

        // Row 4: Buttons
        int row4Y = row3Y + labelH + 4 + 100 + fieldGap + 10;
        int btnH = 42;
        int btnGap = 16;
        int btnW = (innerW - 2 * btnGap) / 3;

        styleButton(btnDonate, new Color(34, 197, 94), btnW, btnH);
        btnDonate.setBounds(20, row4Y, btnW, btnH);
        formCard.add(btnDonate);

        styleButton(ClearBtn, new Color(100, 116, 139), btnW, btnH);
        ClearBtn.setBounds(20 + btnW + btnGap, row4Y, btnW, btnH);
        formCard.add(ClearBtn);

        styleButton(BackBtn, new Color(15, 23, 42), btnW, btnH);
        BackBtn.setBounds(20 + 2 * (btnW + btnGap), row4Y, btnW, btnH);
        formCard.add(BackBtn);

        for (JButton btn : new JButton[]{btnDonate, ClearBtn, BackBtn}) {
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

        int formCardH = row4Y + btnH + 25;
        formCard.setBounds(formCardX, formY, formCardW, formCardH);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(226, 232, 240), 18),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        cp.add(formCard);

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

    private void styleLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(51, 65, 85));
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(202, 210, 225), 10),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)));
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BackBtn;
    private javax.swing.JButton ClearBtn;
    private javax.swing.JButton btnDonate;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JComboBox<String> cmbItems;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextArea txtMessage;
    // End of variables declaration//GEN-END:variables
}
