package com.servlets;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;

public class OTPVerifyServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userPAN = request.getParameter("user_PAN");
        String userCIF = request.getParameter("user_CIF");
        String userOtp = request.getParameter("user_otp");

        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("otp") == null) {
            response.getWriter().println("<script>alert('Session expired. Please try again.'); window.location='home.jsp';</script>");
            return;
        }

        String actualOtp = (String) session.getAttribute("otp");
        
        Integer attempts = (Integer) session.getAttribute("otpAttempts");
        if (attempts == null) attempts = 0;

        if (userOtp.equals(actualOtp)) {
            // OTP matched
        	session.removeAttribute("otpAttempts");
            session.removeAttribute("otp");
            session.setAttribute("userPAN", userPAN);
            session.setAttribute("userCIF", userCIF);

            response.sendRedirect("GSTdetails.jsp");
        } else {
            attempts++;
            session.setAttribute("otpAttempts", attempts);
           
            if (attempts >= 3) {
                session.setAttribute("otpBlocked", true);
                session.setAttribute("resendMessage", "All attempts failed. OTP entry blocked.");
                
            } else {
                session.setAttribute("resendMessage", "Invalid OTP. Please try again. Attempts left: " + (3 - attempts));
            }
            response.sendRedirect("otpverify.jsp");
        }
    }
}
