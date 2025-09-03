<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    String userPAN = (String) request.getAttribute("userPAN");
    String userCIF = (String) request.getAttribute("userCIF");
    String maskedMobile = (String) request.getAttribute("maskedMobile");
    Boolean otpBlocked = (Boolean) session.getAttribute("otpBlocked");
    if (otpBlocked == null) otpBlocked = false;

    if (userPAN == null) userPAN = (String) session.getAttribute("userPAN");
    else session.setAttribute("userPAN", userPAN);

    if (userCIF == null) userCIF = (String) session.getAttribute("userCIF");
    else session.setAttribute("userCIF", userCIF);

    if (maskedMobile == null) maskedMobile = (String) session.getAttribute("maskedMobile");
    else session.setAttribute("maskedMobile", maskedMobile);

    String resendMsg = (String) session.getAttribute("resendMessage");
    if (resendMsg != null) session.removeAttribute("resendMessage");

    if (userPAN == null || userCIF == null) {
        response.sendRedirect("home.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>OTP Verification - GST Invoice Portal</title>
    <style>
        body {
            font-family: 'Segoe UI', sans-serif;
            background-color: #fff8e1;
            margin: 0;
            padding: 0;
        }

        .header-center {
            text-align: center;
            background-color: #800000;
            padding: 20px 10px;
            border-bottom: 4px solid #ffcc00;
        }

        .logo-img {
            height: 60px;
            margin-bottom: 8px;
        }

        .portal-title {
            color: white;
            font-size: 28px;
            margin: 0;
            font-weight: 600;
        }

        .container {
            width: 65%;
            margin: 30px auto;
            padding: 30px 40px;
            background-color: white;
            border-radius: 10px;
            border: 2px solid #800000;
            box-shadow: 0 0 10px rgba(128, 0, 0, 0.2);
        }

        .form-row {
            display: flex;
            align-items: center;
            margin-bottom: 20px;
            gap: 20px;
        }

        .form-row label {
            flex: 1.2;
            font-size: 16px;
            font-weight: 500;
            color: #800000;
        }

        .form-row input {
            flex: 2.5;
            padding: 10px;
            font-size: 16px;
            border-radius: 6px;
            border: 1px solid #ccc;
            outline: none;
        }

        .submit-row {
            text-align: center;
            margin-top: 30px;
        }

        .submit-row button {
            padding: 10px 25px;
            font-size: 16px;
            background-color: #800000;
            color: white;
            border: none;
            border-radius: 6px;
            margin: 0 10px;
            cursor: pointer;
        }

        .info-message {
            font-weight: bold;
            color: #333;
            text-align: center;
            margin: 20px 0 10px;
        }

        .alert-success {
            background-color: #d4edda;
            color: #155724;
            padding: 10px;
            border: 1px solid #c3e6cb;
            border-radius: 5px;
            margin-bottom: 15px;
            text-align: center;
        }
    	.styled-btn {
    		padding: 10px 25px;
    	font-size: 16px;
	    background-color: #800000;
	    color: white;
	    border: none;
	    border-radius: 6px;
	    margin: 0 10px;
	    cursor: pointer;
}
        
    </style>
    <script>
        let countdown = 5;  //60 
        let interval;

        function startTimer() {
            const resendBtn = document.getElementById("resendBtn");
            const timer = document.getElementById("timer");

            resendBtn.disabled = true;
            timer.innerText = "Resend available in " + countdown + "s";

            interval = setInterval(() => {
                countdown--;
                if (countdown <= 0) {
                    clearInterval(interval);
                    resendBtn.disabled = false;
                    timer.innerText = "";
                    countdown = 60;
                } else {
                    timer.innerText = "Resend available in " + countdown + "s";
                }
            }, 1000);
        }

        window.onload = function () {
            if (performance.navigation.type === 2) {
                location.reload(true);
            }
            startTimer();
        };
    </script>
</head>
<body>
<div class="header-center">
    <img src="https://images.seeklogo.com/logo-png/38/1/punjab-national-bank-pnb-logo-png_seeklogo-386963.png"
         alt="PNB Logo" class="logo-img">
    <h1 class="portal-title">GST INVOICE PORTAL</h1>
</div>

    <div class="container">
        <% if (resendMsg != null) { %>
            <div class="alert-success"><%= resendMsg %></div>
        <% } %>

        <form action="OTPVerifyServlet" method="post">
            <div class="form-row">
                <label>PAN:</label>
                <input type="text" name="user_PAN" value="<%= userPAN %>" readonly />
            </div>
            <div class="form-row">
                <label>CIF ID:</label>
                <input type="text" name="user_CIF" value="<%= userCIF %>" readonly />
            </div>
            <div class="info-message">Enter OTP sent to: <%= maskedMobile %></div>
            <div class="form-row">
                <label>OTP:</label>
                <input type="text" name="user_otp" placeholder="Enter OTP" required <%= otpBlocked ? "disabled" : "" %> />
            </div>
            <div class="submit-row">
                <button type="submit" class="styled-btn" <%= otpBlocked ? "disabled" : "" %>>Verify</button>
				<button type="button" class="styled-btn" onclick="window.location.href='logout'">Cancel</button>

            </div>
        </form>

        <form action="ResendOTPServlet" method="post" style="text-align: center; margin-top: 15px;">
            <input type="hidden" name="user_PAN" value="<%= userPAN %>">
            <input type="hidden" name="user_CIF" value="<%= userCIF %>">
            <button type="submit" id="resendBtn" class="styled-btn" <%= otpBlocked ? "disabled" : "" %>>Resend OTP</button>

            <p id="timer" style="margin-top: 10px; color: gray;"></p>
        </form>

        <% if (otpBlocked) { %>
            <script>
                alert("All OTP verification attempts have failed. OTP entry has been blocked.");
                window.location.href = "home.jsp";
            </script>
        <% } %>
    </div>
</body>
</html>
