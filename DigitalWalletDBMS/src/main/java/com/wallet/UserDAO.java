package com.wallet;
import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;

public class UserDAO {

    public static void registerUser(String name, String email, String password) {

        try {
        	Class.forName("com.mysql.cj.jdbc.Driver");
        	
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/digital_wallet",
                "root",
                "abdullah.olaf1"
            );

            // 1. Insert user
            String userQuery = "INSERT INTO users(name, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(userQuery, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);

            ps.executeUpdate();

            // 2. Get generated user_id
            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {
                int userId = rs.getInt(1);

                // 3. Create wallet
                String walletQuery = "INSERT INTO wallets(user_id, balance) VALUES (?, ?)";
                PreparedStatement ps2 = con.prepareStatement(walletQuery);

                ps2.setInt(1, userId);
                ps2.setDouble(2, 0);

                ps2.executeUpdate();
            }

            System.out.println("User + Wallet Created Successfully!");

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static boolean loginUser(String email, String password) {

        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/digital_wallet",
                "root",
                "abdullah.olaf1"
            );

            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Login Successful!");
                return true;
            } else {
                System.out.println("Invalid Email or Password!");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    public static void transferMoney(int senderWalletId, int receiverWalletId, double amount) {

        Connection con = null;

        try {
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/digital_wallet",
                "root",
                "abdullah.olaf1"
            );

            // IMPORTANT: start transaction
            con.setAutoCommit(false);

            // 1. deduct from sender
            String deductQuery = "UPDATE wallets SET balance = balance - ? WHERE wallet_id = ?";
            PreparedStatement ps1 = con.prepareStatement(deductQuery);
            ps1.setDouble(1, amount);
            ps1.setInt(2, senderWalletId);
            ps1.executeUpdate();

            // 2. add to receiver
            String addQuery = "UPDATE wallets SET balance = balance + ? WHERE wallet_id = ?";
            PreparedStatement ps2 = con.prepareStatement(addQuery);
            ps2.setDouble(1, amount);
            ps2.setInt(2, receiverWalletId);
            ps2.executeUpdate();

            // 3. insert transaction record
            String transQuery = "INSERT INTO transactions(sender_wallet, receiver_wallet, amount) VALUES (?, ?, ?)";
            PreparedStatement ps3 = con.prepareStatement(transQuery);
            ps3.setInt(1, senderWalletId);
            ps3.setInt(2, receiverWalletId);
            ps3.setDouble(3, amount);
            ps3.executeUpdate();

            // commit transaction
            con.commit();

            System.out.println("Transfer Successful!");

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                    System.out.println("Transaction Failed. Rolled Back.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();
        }
    }
    
    public static void showTransactions() {

        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/digital_wallet",
                "root",
                "abdullah.olaf1"
            );

            String query = "SELECT * FROM transactions";
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(query);

            System.out.println("Transaction History:");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("transaction_id") + " | " +
                    rs.getInt("sender_wallet") + " → " +
                    rs.getInt("receiver_wallet") + " | " +
                    rs.getDouble("amount") + " | " +
                    rs.getTimestamp("transaction_date")
                );
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}