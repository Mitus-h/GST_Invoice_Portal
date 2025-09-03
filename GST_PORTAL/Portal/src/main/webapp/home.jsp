<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    session.invalidate();
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    String message = request.getParameter("message");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>GST Invoice Portal - PNB</title>
    <style>
        body {
            margin: 0;
            font-family: 'Segoe UI', sans-serif;
            background-color: #fff8e1;
        }

        .header-center {
            text-align: center;
            background-color: #800000;
            padding: 20px;
            border-bottom: 3px solid #ffcc00;
        }

        .logo-img {
            height: 60px;
            margin-bottom: 10px;
        }

        .portal-title {
            color: white;
            font-size: 28px;
            margin: 0;
            font-weight: bold;
        }

        .container {
            background-color: white;
            border-radius: 10px;
            border: 2px solid #800000;
            max-width: 700px;
            margin: 40px auto;
            padding: 30px;
            box-shadow: 0 0 15px rgba(128, 0, 0, 0.3);
        }

        h1.head {
            text-align: center;
            color: #800000;
            margin-bottom: 10px;
            font-size: 26px;
        }

        table {
            width: 100%;
            margin-top: 20px;
        }

        td {
            padding: 12px;
            vertical-align: middle;
        }

        input[type="text"] {
            width: 100%;
            padding: 8px;
            font-size: 16px;
            border: 1px solid #999;
            border-radius: 6px;
            box-sizing: border-box;
        }

        .form-label {
            font-size: 16px;
            font-weight: 500;
            color: #800000;
        }

        .refresh-btn {
            background-color: transparent;
            border: none;
            font-size: 22px;
            cursor: pointer;
            color: #800000;
        }

        .refresh-btn:hover {
            color: #b30000;
        }

        .submit-row {
            text-align: center;
            margin-top: 20px;
        }

        button[type="submit"] {
            background-color: #800000;
            color: white;
            font-size: 18px;
            padding: 10px 30px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
        }

        button[type="submit"]:hover {
            background-color: #a30000;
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
    </style>

    <script>
        let currentCaptcha = '';

        function generateCaptcha() {
            const canvas = document.getElementById("captchaCanvas");
            const ctx = canvas.getContext("2d");
            const chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
            currentCaptcha = '';

            // Clear canvas
            ctx.clearRect(0, 0, canvas.width, canvas.height);

            // Fill background
            ctx.fillStyle = "#fff3cd";
            ctx.fillRect(0, 0, canvas.width, canvas.height);

            // Noise lines
            for (let i = 0; i < 4; i++) {
                ctx.beginPath();
                ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height);
                ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height);
                ctx.strokeStyle = "rgba(0, 0, 0, 0.2)";
                ctx.lineWidth = 1;
                ctx.stroke();
            }

            // Draw characters
            ctx.font = "bold 26px Verdana";
            ctx.fillStyle = "#800000";

            for (let i = 0; i < 6; i++) {
                const char = chars.charAt(Math.floor(Math.random() * chars.length));
                currentCaptcha += char;
                const x = 20 + i * 20;
                const y = 35 + Math.random() * 5;
                const angle = (Math.random() - 0.5) * 0.4;

                ctx.save();
                ctx.translate(x, y);
                ctx.rotate(angle);
                ctx.fillText(char, 0, 0);
                ctx.restore();
            }

            // Add random dots
            for (let i = 0; i < 30; i++) {
                ctx.beginPath();
                ctx.arc(Math.random() * canvas.width, Math.random() * canvas.height, 1.2, 0, 2 * Math.PI);
                ctx.fillStyle = "rgba(0, 0, 0, 0.2)";
                ctx.fill();
            }

            document.getElementById("userCaptcha").value = "";
        }

        function validateCaptcha(event) {
            const userInput = document.getElementById("userCaptcha").value.trim();
            if (userInput !== currentCaptcha) {
                event.preventDefault();
                alert("CAPTCHA does not match!");
                generateCaptcha();
                return false;
            }
            return true;
        }

        window.onload = function () {
            document.getElementById("myform").reset();
            generateCaptcha();

            const alertBox = document.getElementById("logoutAlert");
            if (alertBox) {
                setTimeout(() => {
                    alertBox.style.display = 'none';
                }, 3000);
            }
        };

        if (window.history && window.history.pushState) {
            window.history.pushState(null, "", window.location.href);
            window.onpopstate = function () {
                window.location.replace("home.jsp?message=logout");
            };
        }
    </script>
</head>
<body>

<div class="header-center">
    <img src="https://images.seeklogo.com/logo-png/38/1/punjab-national-bank-pnb-logo-png_seeklogo-386963.png"
         alt="PNB Logo" class="logo-img">
    <h1 class="portal-title">GST INVOICE PORTAL</h1>
</div>

<div class="container">
    <% if ("logout".equals(message)) { %>
        <div id="logoutAlert" class="alert-success">Logout successfully.</div>
    <% } %>

    <h1 class="head">Login to Continue</h1>

    <form id="myform" action="SubmitServlet" method="post" onsubmit="return validateCaptcha(event)">
        <table>
            <tr>
                <td><label class="form-label">PAN:</label></td>
                <td colspan="2">
                    <input type="text" name="user_PAN" placeholder="Enter PAN" required />
                </td>
            </tr>

            <tr>
                <td><label class="form-label">CIF ID:</label></td>
                <td colspan="2">
                    <input type="text" name="user_CIF" placeholder="Enter CIF ID" required />
                </td>
            </tr>

            <tr>
                <td><label class="form-label">CAPTCHA:</label></td>
                <td colspan="2">
                    <div style="display: flex; align-items: center; gap: 15px;">
                        <canvas id="captchaCanvas" width="150" height="50"
                            style="border: 2px dashed #800000; background-color: #fff3cd; border-radius: 6px;"></canvas>

                        <button type="button" class="refresh-btn" onclick="generateCaptcha()" title="Refresh Captcha">
                            <span>&#x21bb;</span>
                        </button>
                    </div>
                    <div style="margin-top: 10px;">
                        <input type="text" id="userCaptcha" name="userCaptcha" placeholder="Enter CAPTCHA shown above" required
                            style="margin-top: 5px; width: 100%; padding: 8px; font-size: 16px; border-radius: 6px; border: 1px solid #ccc;" />
                    </div>
                </td>
            </tr>

            <tr>
                <td colspan="3" class="submit-row">
                    <button type="submit">SUBMIT</button>
                </td>
            </tr>
        </table>
    </form>
</div>
</body>
</html>
