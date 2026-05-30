package com.wallet;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {

        Connection con = null;

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create connection
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/digital_wallet",
                "root",
                "abdullah.olaf1"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return con;
    }
}