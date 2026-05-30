package com.wallet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/transactions")
public class TransactionsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM transactions ORDER BY transaction_id DESC";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            out.println("<html><head>");
            out.println("<title>Transaction History</title>");

            // 🎨 CSS Styling
            out.println("<style>");
            out.println("body { font-family: Arial; background: #f4f6f9; margin: 0; padding: 20px; }");
            out.println(".container { max-width: 900px; margin: auto; background: white; padding: 20px; border-radius: 10px; box-shadow: 0px 5px 20px rgba(0,0,0,0.1);} ");
            out.println("h2 { text-align: center; color: #1e3c72; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            out.println("th { background: #1e3c72; color: white; padding: 10px; }");
            out.println("td { padding: 10px; text-align: center; border-bottom: 1px solid #ddd; }");
            out.println("tr:hover { background: #f1f1f1; }");
            out.println(".back { display:block; text-align:center; margin-top:20px; }");
            out.println(".back a { text-decoration:none; color:#1e3c72; font-weight:bold; }");
            out.println("</style>");

            out.println("</head><body>");

            out.println("<div class='container'>");
            out.println("<h2>📊 Transaction History</h2>");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Sender</th><th>Receiver</th><th>Amount</th><th>Date</th></tr>");

            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("transaction_id") + "</td>");
                out.println("<td>" + rs.getString("sender_wallet") + "</td>");
                out.println("<td>" + rs.getString("receiver_wallet") + "</td>");
                out.println("<td>" + rs.getInt("amount") + "</td>");
                out.println("<td>" + rs.getTimestamp("transaction_date") + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            out.println("<div class='back'><a href='dashboard.html'>← Back to Dashboard</a></div>");

            out.println("</div>");
            out.println("</body></html>");

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error loading transactions</h3>");
        }
    }
}