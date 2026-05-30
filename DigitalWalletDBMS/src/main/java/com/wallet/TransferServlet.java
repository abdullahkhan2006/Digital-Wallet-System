package com.wallet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/transfer")
public class TransferServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        // DEBUG SESSION CHECK (correct place)
        System.out.println("SESSION USER = " + request.getSession().getAttribute("user"));

        String sender = (String) request.getSession().getAttribute("user");
        String receiver = request.getParameter("receiver");
        int amount = Integer.parseInt(request.getParameter("amount"));

        try {
            Connection con = DBConnection.getConnection();

            // 1. check sender balance
            String sql = "SELECT balance FROM users WHERE email=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, sender);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int balance = rs.getInt("balance");

                if (balance >= amount) {

                    // 2. deduct sender
                    PreparedStatement ps1 = con.prepareStatement(
                        "UPDATE users SET balance = balance - ? WHERE email=?"
                    );
                    ps1.setInt(1, amount);
                    ps1.setString(2, sender);
                    ps1.executeUpdate();

                    // 3. add receiver
                    PreparedStatement ps2 = con.prepareStatement(
                        "UPDATE users SET balance = balance + ? WHERE email=?"
                    );
                    ps2.setInt(1, amount);
                    ps2.setString(2, receiver);
                    ps2.executeUpdate();

                    // 4. log transaction
                    String txn = "INSERT INTO transactions (sender_wallet, receiver_wallet, amount) VALUES (?, ?, ?)";
                    PreparedStatement ps3 = con.prepareStatement(txn);
                    ps3.setString(1, sender);
                    ps3.setString(2, receiver);
                    ps3.setInt(3, amount);

                    int rows = ps3.executeUpdate();
                    System.out.println("DEBUG: Transactions inserted rows = " + rows);

                    response.getWriter().println("<h2>Transfer Successful!</h2>");
                    response.getWriter().println("<p>Transaction rows inserted: " + rows + "</p>");

                } else {
                    response.getWriter().println("<h2>Insufficient Balance!</h2>");
                }

            } else {
                response.getWriter().println("<h2>Sender not found!</h2>");
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<h2>Error occurred: " + e.getMessage() + "</h2>");
        }
    }
}