package com.servlets;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class FetchGSTINServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String userCIF = request.getParameter("user_CIF");
        String account = request.getParameter("user_account");

        if (userCIF != null) userCIF = userCIF.trim().toUpperCase();
        if (account != null) account = account.trim().toUpperCase();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521/XEPDB1",
                "mitush", "mitush123"
            );

            String query;
            if (account != null && !account.isEmpty()) {
                // Only show GSTINs linked to this account & CIF_ID
            	query = "SELECT DISTINCT TRIM(GL.GSTIN) AS GSTIN " +
            	        "FROM GST_LOGS GL " +
            	        "JOIN GST_DETAILS GD ON " +
            	        "     UPPER(TRIM(GL.CIF_ID)) = UPPER(TRIM(GD.CIF_ID)) " +
            	        "WHERE UPPER(TRIM(GD.CIF_ID)) = ? AND UPPER(TRIM(GD.LV_CUSTACCT)) = ?";

                ps = conn.prepareStatement(query);
                ps.setString(1, userCIF);
                ps.setString(2, account);
            } else {
                // Show all GSTINs for the CIF_ID
                query = "SELECT DISTINCT TRIM(GSTIN) AS GSTIN FROM GST_LOGS WHERE UPPER(TRIM(CIF_ID)) = ?";
                ps = conn.prepareStatement(query);
                ps.setString(1, userCIF);
            }

            rs = ps.executeQuery();
            out.println("<option value=\"\" disabled selected>Select GSTIN</option>");
            boolean found = false;

            while (rs.next()) {
                String gstin = rs.getString("GSTIN");
                if (gstin != null && !gstin.trim().isEmpty()) {
                    out.println("<option value=\"" + escapeHtml(gstin) + "\">" + escapeHtml(gstin) + "</option>");
                    found = true;
                }
            }

            
            	if (!found) {
            	    out.println("<option value=\"\" disabled selected>No GSTINs found</option>");
            	}

            
            
            request.setAttribute("gstinFound", found);

        } catch (Exception e) {
            out.println("<option disabled selected>No GSTINs found</option>");
            e.printStackTrace(out);
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (conn != null) conn.close(); } catch (Exception ignore) {}
        }
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
