<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    String userPAN = (String) session.getAttribute("userPAN");
    String userCIF = (String) session.getAttribute("userCIF");

    if (userPAN == null || userCIF == null) {
        response.sendRedirect("home.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>GST Invoice Details</title>

    <!-- Font + Theme -->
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

        .form-row input,
        .form-row select {
            flex: 2.5;
            padding: 10px;
            font-size: 16px;
            border-radius: 6px;
            border: 1px solid #ccc;
            box-sizing: border-box;
            outline: none;
        }

        .form-row input:focus,
        .form-row select:focus {
            border-color: #800000;
            box-shadow: 0 0 4px rgba(128, 0, 0, 0.4);
        }

        .submit-row {
            text-align: center;
            margin-top: 30px;
        }

        button {
            padding: 10px 25px;
            font-size: 16px;
            background-color: #800000;
            color: white;
            border: none;
            border-radius: 6px;
            margin: 0 10px;
            cursor: pointer;
        }

        button:disabled {
            background-color: #aaa;
            cursor: not-allowed;
        }

        .hidden {
            display: none;
        }
    </style>

    <!-- Scripts -->
    <script>
        if (window.history && window.history.pushState) {
            window.history.pushState(null, "", window.location.href);
            window.onpopstate = function () {
                window.location.replace("home.jsp?message=logout");
            };
        }

        window.onload = function () {
            if (performance.navigation.type === 2) {
                location.reload(true);
            }
            fetchGSTINs();
            updateMonthOptions();
            document.querySelector('input[name="user_account"]').addEventListener("input", fetchGSTINs);
        };

        function fetchGSTINs() {
            const account = document.querySelector('input[name="user_account"]').value.trim();
            const cifId = document.querySelector('input[name="user_CIF"]').value.trim();
            const gstinDropdown = document.getElementById("user_GSTIN");

            const params = new URLSearchParams();
            params.append("user_CIF", cifId);
            if (account.length > 0) params.append("user_account", account);

            fetch("FetchGSTINServlet", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: params.toString()
            })
            .then(response => response.text())
            .then(data => gstinDropdown.innerHTML = data)
            .catch(() => gstinDropdown.innerHTML = "<option disabled selected>Error loading GSTINs</option>");
        }

        function updateMonthOptions() {
            const year = parseInt(document.getElementById("user_Year").value);
            const monthSelect = document.getElementById("user_Month");
            const current = new Date();
            const currentYear = current.getFullYear();
            const currentMonth = current.getMonth();

            monthSelect.innerHTML = '<option value="" disabled selected>Select Month</option>';
            if (!year) return monthSelect.disabled = true;

            const monthNames = [
                { value: "01", name: "Jan" }, { value: "02", name: "Feb" }, { value: "03", name: "Mar" },
                { value: "04", name: "Apr" }, { value: "05", name: "May" }, { value: "06", name: "June" },
                { value: "07", name: "July" }, { value: "08", name: "Aug" }, { value: "09", name: "Sep" },
                { value: "10", name: "Oct" }, { value: "11", name: "Nov" }, { value: "12", name: "Dec" }
            ];

            const max = (year === currentYear) ? currentMonth - 1 : 11;
            monthSelect.disabled = false;
            for (let i = 0; i <= max; i++) {
                const opt = document.createElement("option");
                opt.value = monthNames[i].value;
                opt.text = monthNames[i].name;
                monthSelect.appendChild(opt);
            }
        }

        function updateSelectedGSTIN(select) {
            document.getElementById("selected_gstin").value = select.value;
        }

        function validateForm() {
            const gstin = document.getElementById("user_GSTIN").value;
            const year = document.getElementById("user_Year").value;
            const month = document.getElementById("user_Month").value;

            if (!gstin || document.getElementById("user_GSTIN").selectedOptions[0].text === "No GSTINs found") {
                alert("Please select a valid GSTIN.");
                return false;
            }
            if (!year) {
                alert("Please select a Year.");
                return false;
            }
            if (!month) {
                alert("Please select a Month.");
                return false;
            }
            return true;
        }
    </script>
</head>
<body>

    <!-- Header -->
<div class="header-center">
    <img src="https://images.seeklogo.com/logo-png/38/1/punjab-national-bank-pnb-logo-png_seeklogo-386963.png"
         alt="PNB Logo" class="logo-img">
    <h1 class="portal-title">GST INVOICE PORTAL</h1>
</div>

    <!-- Content Box -->
    <div class="container">
        <form action="DownloadServlet" method="post" onsubmit="return validateForm();">
            <input type="hidden" name="selected_gstin" id="selected_gstin">
            <input type="hidden" name="invoice_no" value="">

            <div class="form-row">
                <label>PAN:</label>
                <input type="text" name="user_PAN" value="<%= userPAN %>" readonly>
            </div>

            <div class="form-row">
                <label>CIF ID:</label>
                <input type="text" name="user_CIF" value="<%= userCIF %>" readonly>
            </div>

            <div class="form-row">
                <label>Account Number:</label>
                <input type="text" name="user_account" placeholder="Enter here">
            </div>

            <div class="form-row">
                <label for="user_GSTIN">GSTIN(s):</label>
                <select id="user_GSTIN" name="user_GSTIN" onchange="updateSelectedGSTIN(this)">
                    <option value="" disabled selected>Select GSTIN</option>
                </select>
            </div>

            <div class="form-row">
                <label for="user_Year">Year:</label>
                <select id="user_Year" name="user_Year" onchange="updateMonthOptions()">
                    <option value="">Select Year</option>
                    <option value="2023">2023</option>
                    <option value="2024">2024</option>
                    <option value="2025">2025</option>
                </select>
            </div>

            <div class="form-row">
                <label for="user_Month">Month:</label>
                <select id="user_Month" name="user_Month" disabled>
                    <option value="">Select Month</option>
                </select>
            </div>

            <div class="submit-row">
                <button type="submit">Download</button>
                <button type="button" onclick="window.location.href='logout'">Logout</button>
            </div>
        </form>
    </div>
</body>
</html>
