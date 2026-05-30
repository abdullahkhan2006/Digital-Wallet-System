package com.wallet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        System.out.println("NAME = " + name);
        System.out.println("EMAIL = " + email);
        System.out.println("PASS = " + password);

        try {
            // insert user into DB
            UserDAO.registerUser(name, email, password);

            // redirect to login page after successful registration
            response.sendRedirect("login.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<h2>Registration Failed! Check console.</h2>");
        }
    }
}