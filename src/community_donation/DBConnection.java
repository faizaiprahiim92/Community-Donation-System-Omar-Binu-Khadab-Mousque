/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package community_donation;

/**
 *
 * @author HP
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBConnection {

    public static Connection getConnection() {

        Connection con = null;

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/community_donation_db",
                    "root",
                    ""
            );

            System.out.println("Connected");

        } catch (Exception e) {

            System.out.println(e);

        }

        return con;
    }

    public static void recalculateItem(int itemId) {
        try (Connection con = getConnection()) {
            double collected = 0;
            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT COALESCE(SUM(amount), 0) FROM donations WHERE item_id = ?")) {
                pst.setInt(1, itemId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) collected = rs.getDouble(1);
                }
            }

            double target = 0;
            String currentStatus = "Open";
            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT needed_amount, status FROM items WHERE item_id = ?")) {
                pst.setInt(1, itemId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        target = rs.getDouble(1);
                        currentStatus = rs.getString("status");
                    }
                }
            }

            double remaining = Math.max(target - collected, 0);
            String newStatus = (collected >= target) ? "Closed" : currentStatus;

            try (PreparedStatement pst = con.prepareStatement(
                    "UPDATE items SET collected_amount = ?, remaining_amount = ?, status = ? WHERE item_id = ?")) {
                pst.setDouble(1, collected);
                pst.setDouble(2, remaining);
                pst.setString(3, newStatus);
                pst.setInt(4, itemId);
                pst.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
