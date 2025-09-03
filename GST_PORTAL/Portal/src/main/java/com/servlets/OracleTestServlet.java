package com.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class OracleTestServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String jdbcURL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
        String dbUser = "mitush";
        String dbPassword = "mitush123";

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPassword);

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM employees");

            out.println("<html><body><h2>Employee Data:</h2><ul>");
            while (rs.next()) {
            	out.println("<table border='1'>");
            	out.println("<tr><th>CIF_ID</th><th>PAN</th><th>Contact</th></tr>");
            	out.println("<tr><td>" + rs.getString("CIF_ID") + "</td>" +
            	            "<td>" + rs.getString("PAN") + "</td>" +
            	            "<td>" + rs.getString("Contact") + "</td></tr>");
            	out.println("</table>");


            }
            out.println("</ul></body></html>");

            conn.close();
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response); // reuse doGet logic
    }
}
