package com.servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class SubmitServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    	response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1
    	response.setHeader("Pragma", "no-cache"); // HTTP 1.0
    	response.setDateHeader("Expires", 0); // Proxies


    	String userPAN = request.getParameter("user_PAN").toUpperCase().trim();
    	String userCIF = request.getParameter("user_CIF").toUpperCase().trim();


        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String jdbcURL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
        String dbUser = "mitush";
        String dbPassword = "mitush123";

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPassword);

            String query = "SELECT * FROM GST_DETAILS WHERE UPPER(PAN) = ? AND UPPER(CIF_ID) = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, userPAN.toUpperCase().trim());
            ps.setString(2, userCIF.toUpperCase().trim());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Match found
            	
            	  	String fetchMobile = "SELECT CONTACT FROM GST_DETAILS WHERE UPPER(PAN) = ? AND UPPER(CIF_ID) = ?";
            	    PreparedStatement mobileStmt = conn.prepareStatement(fetchMobile);
            	    mobileStmt.setString(1, userPAN.toUpperCase().trim());
            	    mobileStmt.setString(2, userCIF.toUpperCase().trim());
            	    ResultSet mobileResult = mobileStmt.executeQuery();

            	    if (mobileResult.next()) {
            	        String mobile = mobileResult.getString("CONTACT");
            	        String maskedMobile = "xxxxxx" + mobile.substring(mobile.length() - 4);
            	        
            	        String otp = generateOTP(); // "123456"
            	        sendOTP(mobile, otp);       // Print to console for now

            	        //  Store OTP in session for verification
            	        HttpSession session = request.getSession();
            	        session.setAttribute("otp", otp);
            	        session.setAttribute("mobile", mobile);

            	        // Set attributes and forward to OTP page
            	        request.setAttribute("userPAN", userPAN);
            	        request.setAttribute("userCIF", userCIF);
            	        request.setAttribute("maskedMobile", maskedMobile);
            	        request.getRequestDispatcher("otpverify.jsp").forward(request, response);
            	    } else {
            	    	request.getSession().invalidate();
            	        out.println("<script>alert('Mobile number not found for this record'); window.location='home.jsp';</script>");
            	    }
                 
            } else {
                // No match found — check each field separately
                String panQuery = "SELECT 1 FROM GST_DETAILS WHERE UPPER(PAN) = ?";
                String cifQuery = "SELECT 1 FROM GST_DETAILS WHERE UPPER(CIF_ID) = ?";

                PreparedStatement panCheck = conn.prepareStatement(panQuery);
                panCheck.setString(1, userPAN.toUpperCase().trim());
                ResultSet panResult = panCheck.executeQuery();

                PreparedStatement cifCheck = conn.prepareStatement(cifQuery);
                cifCheck.setString(1, userCIF.toUpperCase().trim());
                ResultSet cifResult = cifCheck.executeQuery();

                boolean panExists = panResult.next();
                boolean cifExists = cifResult.next();

                if (!panExists && !cifExists) {
                    out.println("<script>");
                    out.println("alert('Both PAN and CIF_ID are incorrect');");
                    request.getSession().invalidate();
                    out.println("window.location = 'home.jsp';");
                    out.println("</script>");
                } else if (!panExists) {
                    out.println("<script>");
                    out.println("alert('PAN Mismatch. Please provide details as registered with the bank.');");
                    request.getSession().invalidate();
                    out.println("window.location = 'home.jsp';");
                    out.println("</script>");
                } else if (!cifExists) {
                    out.println("<script>");
                    out.println("alert('CIF_ID Mismatch. Please provide details as registered with the bank.');");
                    request.getSession().invalidate();
                    out.println("window.location = 'home.jsp';");
                    out.println("</script>");
                } else {
                    out.println("<script>");
                    out.println("alert('PAN and CIF_ID do not match the same record');");
                    request.getSession().invalidate();
                    out.println("window.location = 'home.jsp';");
                    out.println("</script>");
                }

            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
    
	/* For Actual API integration 
	 * private String generateOTP() { int otp = (int)(Math.random() * 900000) +
	 * 100000; return String.valueOf(otp); }
	 * 
	 * 
	 * private void sendOTP(String phoneNumber, String otp) throws IOException {
	 * 
	 * 
	 * String apiKey =
	 * "PUDVZmH0i3ajw29YgNSvol8Bp5zQI7JFf1My6nxGEhsdRAWkLXisB1tKFjwNognHOcQJ2XTdm73EqulR";
	 * String apiURL = "https://www.fast2sms.com/dev/bulkV2";
	 * 
	 * // ✅ Replace this with your actual approved template ID from Fast2SMS String
	 * messageId = "123456"; // For example
	 * 
	 * // ✅ Ensure phoneNumber is 10 digits (no +91) URL url = new URL(apiURL);
	 * HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	 * conn.setDoOutput(true); conn.setRequestMethod("POST");
	 * conn.setRequestProperty("authorization", apiKey);
	 * conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
	 * 
	 * // ✅ Use the correct post body String postData = "variables_values=" +
	 * URLEncoder.encode(otp, "UTF-8") + "&route=otp" + "&numbers=" +
	 * URLEncoder.encode(phoneNumber, "UTF-8") + "&message=" +
	 * URLEncoder.encode(messageId, "UTF-8");
	 * 
	 * OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
	 * writer.write(postData); writer.flush(); writer.close();
	 * 
	 * BufferedReader reader = new BufferedReader(new
	 * InputStreamReader(conn.getInputStream())); StringBuilder response = new
	 * StringBuilder(); String line; while ((line = reader.readLine()) != null) {
	 * response.append(line); } reader.close();
	 * 
	 * System.out.println("OTP Sent! Response: " + response.toString()); }
	 */
    
    // OTP
    
    private String generateOTP() {
        return "123456"; 
    }

    private void sendOTP(String phoneNumber, String otp) {
        // Simulate sending by printing the OTP
        System.out.println("OTP to be sent to " + phoneNumber + ": " + otp);
    }

}
