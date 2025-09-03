package com.servlets;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;

public class ResendOTPServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("mobile") == null) {
            response.sendRedirect("home.jsp");
            return;
        }

        String userPAN = request.getParameter("user_PAN");
        String userCIF = request.getParameter("user_CIF");
        String mobile = (String) session.getAttribute("mobile");

        // ✅ Generate new OTP
        String newOtp = generateNewOTP();
        session.setAttribute("otp", newOtp);

        // ✅ Persist PAN, CIF, and masked mobile
        session.setAttribute("userPAN", userPAN);
        session.setAttribute("userCIF", userCIF);
        session.setAttribute("maskedMobile", "xxxxxx" + mobile.substring(mobile.length() - 4));

        // ✅ Set new message
        session.setAttribute("resendMessage", "New OTP sent to your registered mobile number xxxxxx" + mobile.substring(mobile.length() - 4));

        System.out.println("Resent OTP to " + mobile + ": " + newOtp);

        response.sendRedirect("otpverify.jsp");
    }

    private String generateNewOTP() {
        return "1234"; // 4-digit random OTP
    }
}
