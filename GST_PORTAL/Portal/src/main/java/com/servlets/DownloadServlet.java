// Password Encryption 
/*
 * package com.servlets;
 * 
 * import com.itextpdf.text.*; import com.itextpdf.text.pdf.*;
 * 
 * import javax.servlet.ServletException; import javax.servlet.http.*; import
 * java.io.*; import java.sql.*; import java.text.SimpleDateFormat;
 * 
 * public class DownloadServlet extends HttpServlet {
 * 
 * protected void doPost(HttpServletRequest request, HttpServletResponse
 * response) throws ServletException, IOException {
 * 
 * String userCIF = request.getParameter("user_CIF"); String selectedGSTIN =
 * request.getParameter("selected_gstin"); String year =
 * request.getParameter("user_Year"); String month =
 * request.getParameter("user_Month"); String userPAN =
 * request.getParameter("user_PAN");
 * 
 * if (userPAN == null || userPAN.trim().isEmpty()) { throw new
 * IllegalArgumentException("PAN cannot be null or empty for encryption"); }
 * 
 * response.setContentType("application/pdf");
 * response.setHeader("Content-Disposition", "attachment; filename=CIF_ID_" +
 * userCIF + ".pdf"); response.setHeader("Cache-Control", "no-store");
 * response.setHeader("Pragma", "no-cache");
 * 
 * try (OutputStream outStream = response.getOutputStream()) {
 * generateInvoicePDF(userCIF, selectedGSTIN, year, month, userPAN, outStream);
 * } catch (Exception e) { e.printStackTrace(); throw new
 * ServletException("PDF generation failed: " + e.getMessage(), e); } }
 * 
 * public static void generateInvoicePDF(String userCIF, String selectedGSTIN,
 * String year, String month, String userPAN,OutputStream outStream) throws
 * Exception { Document document = new Document(); PdfWriter writer = null; try
 * { writer = PdfWriter.getInstance(document, outStream);
 * 
 * 
 * writer.setEncryption( userPAN.trim().toUpperCase().getBytes(),
 * userPAN.trim().toUpperCase().getBytes(), PdfWriter.ALLOW_PRINTING,
 * PdfWriter.ENCRYPTION_AES_256 );
 * 
 * document.open();
 * 
 * Class.forName("oracle.jdbc.driver.OracleDriver"); Connection conn =
 * DriverManager.getConnection( "jdbc:oracle:thin:@localhost:1521/XEPDB1",
 * "mitush", "mitush123" );
 * 
 * String invoiceQuery =
 * "SELECT DISTINCT d.IN_MASTERINVOICENO, d.LV_INVOICEDATE, d.LV_SOLADDRESS, d.LV_SOLGSTNO, d.CIF_ID, "
 * +
 * "d.LV_CUSTNAME, d.LV_CUSTADDR1, d.LV_CUSTADDR2, d.LV_CUSTCITY, d.LV_CUSTPIN, d.LV_CUSTSTATE, d.LV_STATECODE "
 * + "FROM GST_DETAILS d " +
 * "JOIN GST_LOGS l ON TRIM(d.CIF_ID) = TRIM(l.CIF_ID) " +
 * "WHERE UPPER(TRIM(d.CIF_ID)) = ? AND TRIM(l.GSTIN) = ?";
 * 
 * PreparedStatement ps = conn.prepareStatement(invoiceQuery); ps.setString(1,
 * userCIF.trim().toUpperCase()); ps.setString(2, selectedGSTIN.trim());
 * ResultSet rs = ps.executeQuery();
 * 
 * SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
 * 
 * if (rs.next()) { // Add logo try { Image logo =
 * Image.getInstance("C:/Users/hp/Desktop/PNB_LOGO.jpeg"); logo.scaleToFit(250,
 * 100); logo.setAlignment(Image.ALIGN_CENTER); document.add(logo); } catch
 * (Exception e) { e.printStackTrace(); document.add(new
 * Paragraph("Logo not found or failed to load.")); }
 * 
 * document.add(new Paragraph(" ")); Paragraph title = new
 * Paragraph("TAX INVOICE", FontFactory.getFont(FontFactory.HELVETICA_BOLD,
 * 14)); title.setAlignment(Element.ALIGN_CENTER); document.add(title);
 * document.add(new Paragraph(" "));
 * 
 * // Header PdfPTable headerTable = new PdfPTable(2);
 * headerTable.setWidthPercentage(100); headerTable.addCell("Branch Address");
 * headerTable.addCell(rs.getString("LV_SOLADDRESS"));
 * headerTable.addCell("Branch GSTIN");
 * headerTable.addCell(rs.getString("LV_SOLGSTNO"));
 * headerTable.addCell("Invoice No");
 * headerTable.addCell(rs.getString("IN_MASTERINVOICENO")); Date invoiceDate =
 * rs.getDate("LV_INVOICEDATE"); headerTable.addCell("Invoice Date");
 * headerTable.addCell(invoiceDate != null ? sdf.format(invoiceDate) : "N/A");
 * headerTable.addCell("Cust ID"); headerTable.addCell(rs.getString("CIF_ID"));
 * document.add(headerTable);
 * 
 * // Customer section document.add(new Paragraph(" ")); PdfPTable billTable =
 * new PdfPTable(2); billTable.setWidthPercentage(100); billTable.addCell(new
 * PdfPCell(new Phrase("Bill To",
 * FontFactory.getFont(FontFactory.HELVETICA_BOLD))) {{
 * setBackgroundColor(BaseColor.LIGHT_GRAY); }}); billTable.addCell(new
 * PdfPCell(new Phrase("Supplied To",
 * FontFactory.getFont(FontFactory.HELVETICA_BOLD))) {{
 * setBackgroundColor(BaseColor.LIGHT_GRAY); }});
 * 
 * String custName = rs.getString("LV_CUSTNAME"); String fullAddress =
 * String.join(", ", rs.getString("LV_CUSTADDR1"), rs.getString("LV_CUSTADDR2"),
 * rs.getString("LV_CUSTCITY"), rs.getString("LV_CUSTPIN"));
 * 
 * billTable.addCell("Customer Name: " + custName); billTable.addCell("Name: " +
 * custName); billTable.addCell("Address: " + fullAddress);
 * billTable.addCell("Address: " + fullAddress); billTable.addCell("State: " +
 * rs.getString("LV_CUSTSTATE")); billTable.addCell("State: " +
 * rs.getString("LV_CUSTSTATE")); billTable.addCell("State Code: " +
 * rs.getString("LV_STATECODE")); billTable.addCell("State Code: " +
 * rs.getString("LV_STATECODE")); billTable.addCell("GSTIN / UIN: " +
 * selectedGSTIN); billTable.addCell("GSTIN / UIN: " + selectedGSTIN);
 * document.add(billTable);
 * 
 * // Transactions document.add(new Paragraph(" ")); PdfPTable txnTable = new
 * PdfPTable(11); txnTable.setWidthPercentage(100);
 * txnTable.setSpacingBefore(10f);
 * 
 * String[] headers = {"S.No", "Tran ID", "Tran Date", "Description", "SAC",
 * "Taxable", "CGST", "SGST", "UGST", "IGST", "Total"}; for (String h : headers)
 * { PdfPCell cell = new PdfPCell(new Phrase(h));
 * cell.setBackgroundColor(BaseColor.LIGHT_GRAY); txnTable.addCell(cell); }
 * 
 * String txnQuery =
 * "SELECT d.LV_CHRGTRANID, d.LV_CHRGTRANDATE, d.LV_DESCOFSERVICE, d.LV_CODEOFSERVICE, "
 * +
 * "d.LV_CHRGAMT, d.LV_CGSTAMT, d.LV_SGSTAMT, d.LV_UGSTAMT, d.LV_IGSTAMT, d.LV_TOTAMT "
 * + "FROM GST_DETAILS d " +
 * "JOIN GST_LOGS l ON TRIM(d.CIF_ID) = TRIM(l.CIF_ID) " +
 * "WHERE UPPER(TRIM(d.CIF_ID)) = ? AND TRIM(l.GSTIN) = ?";
 * 
 * boolean hasMonthYear = (year != null && !year.isEmpty() && month != null &&
 * !month.isEmpty()); if (hasMonthYear) { txnQuery +=
 * " AND EXTRACT(YEAR FROM d.LV_INVOICEDATE) = ? AND EXTRACT(MONTH FROM d.LV_INVOICEDATE) = ?"
 * ; }
 * 
 * PreparedStatement txnStmt = conn.prepareStatement(txnQuery);
 * txnStmt.setString(1, userCIF.trim().toUpperCase()); txnStmt.setString(2,
 * selectedGSTIN.trim());
 * 
 * int paramIndex = 3; if (hasMonthYear) { txnStmt.setInt(paramIndex++,
 * Integer.parseInt(year)); txnStmt.setInt(paramIndex, Integer.parseInt(month));
 * }
 * 
 * ResultSet txnRs = txnStmt.executeQuery();
 * 
 * int sno = 1; boolean hasTransactions = false; while (txnRs.next()) {
 * hasTransactions = true; txnTable.addCell(String.valueOf(sno++));
 * txnTable.addCell(txnRs.getString("LV_CHRGTRANID")); Date sqlDate =
 * txnRs.getDate("LV_CHRGTRANDATE"); txnTable.addCell(sqlDate != null ?
 * sdf.format(sqlDate) : "N/A");
 * txnTable.addCell(txnRs.getString("LV_DESCOFSERVICE"));
 * txnTable.addCell(txnRs.getString("LV_CODEOFSERVICE"));
 * txnTable.addCell(txnRs.getString("LV_CHRGAMT"));
 * txnTable.addCell(txnRs.getString("LV_CGSTAMT"));
 * txnTable.addCell(txnRs.getString("LV_SGSTAMT"));
 * txnTable.addCell(txnRs.getString("LV_UGSTAMT"));
 * txnTable.addCell(txnRs.getString("LV_IGSTAMT"));
 * txnTable.addCell(txnRs.getString("LV_TOTAMT")); }
 * 
 * if (hasTransactions) { document.add(txnTable); } else { document.add(new
 * Paragraph("No transactions found for the selected month and year.",
 * FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, BaseColor.RED))); }
 * 
 * txnRs.close(); txnStmt.close(); } else { document.add(new
 * Paragraph("No invoice found for given CIF_ID and GSTIN.")); }
 * 
 * rs.close(); ps.close(); conn.close(); } catch (Exception e) {
 * e.printStackTrace(); } finally { if (document != null && document.isOpen()) {
 * document.close(); } if (writer != null) { writer.close(); } } } }
 */

package com.servlets;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class DownloadServlet extends HttpServlet {
	


    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userCIF = request.getParameter("user_CIF");
        String selectedGSTIN = request.getParameter("selected_gstin");
        String year = request.getParameter("user_Year");
        String month = request.getParameter("user_Month");
        String userPAN = request.getParameter("user_PAN");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=CIF_ID_" + userCIF + ".pdf");

        try (OutputStream outStream = response.getOutputStream()) {
            generateInvoicePDF(userCIF, selectedGSTIN, year, month, outStream);
            response.flushBuffer();
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("PDF generation failed", e);
        }
    }

    public static void generateInvoicePDF(String userCIF, String selectedGSTIN, String year, String month, OutputStream outStream) {
        Document document = new Document(PageSize.A4, 36, 36, 60, 36);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, outStream);
            document.open();

            // Load font
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.WHITE);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            BaseColor headerBgColor = new BaseColor(128, 0, 0);
            BaseColor lightYellow = new BaseColor(255, 248, 225);

            // Add logo
            try {
                Image logo = Image.getInstance("C:/Users/hp/Desktop/PNB_LOGO.jpeg");
                logo.scaleToFit(200, 80);
                logo.setAlignment(Image.ALIGN_CENTER);
                document.add(logo);
            } catch (Exception e) {
                document.add(new Paragraph(" "));
            }

            PdfPTable titleTable = new PdfPTable(1);
            titleTable.setWidthPercentage(100);

            PdfPCell titleCell = new PdfPCell(new Phrase("TAX INVOICE", headingFont));
            titleCell.setBackgroundColor(headerBgColor);
            titleCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            titleCell.setPadding(10);
            titleCell.setBorder(Rectangle.NO_BORDER);

            titleTable.addCell(titleCell);
            document.add(titleTable);

            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521/XEPDB1", "mitush", "mitush123");

            String invoiceQuery = "SELECT DISTINCT d.IN_MASTERINVOICENO, d.LV_INVOICEDATE, d.LV_SOLADDRESS, d.LV_SOLGSTNO, " +
                "d.CIF_ID, d.LV_CUSTNAME, d.LV_CUSTADDR1, d.LV_CUSTADDR2, d.LV_CUSTCITY, d.LV_CUSTPIN, d.LV_CUSTSTATE, d.LV_STATECODE " +
                "FROM GST_DETAILS d JOIN GST_LOGS l ON TRIM(d.CIF_ID) = TRIM(l.CIF_ID) " +
                "WHERE UPPER(TRIM(d.CIF_ID)) = ? AND TRIM(l.GSTIN) = ?";

            PreparedStatement ps = conn.prepareStatement(invoiceQuery);
            ps.setString(1, userCIF.trim().toUpperCase());
            ps.setString(2, selectedGSTIN.trim());
            ResultSet rs = ps.executeQuery();

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

            if (rs.next()) {
                PdfPTable headerTable = new PdfPTable(2);
                headerTable.setWidthPercentage(100);
                headerTable.setSpacingBefore(15);
                headerTable.setSpacingAfter(10);
                headerTable.setWidths(new float[]{1.5f, 3.5f});

                String[][] headerData = {
                    {"Branch Address", rs.getString("LV_SOLADDRESS")},
                    {"Branch GSTIN", rs.getString("LV_SOLGSTNO")},
                    {"Invoice No", rs.getString("IN_MASTERINVOICENO")},
                    {"Invoice Date", sdf.format(rs.getDate("LV_INVOICEDATE"))},
                    {"Customer ID", rs.getString("CIF_ID")}
                };

                for (String[] row : headerData) {
                    PdfPCell labelCell = new PdfPCell(new Phrase(row[0], labelFont));
                    PdfPCell valueCell = new PdfPCell(new Phrase(row[1], valueFont));
                    labelCell.setBackgroundColor(lightYellow);
                    headerTable.addCell(labelCell);
                    headerTable.addCell(valueCell);
                }

                document.add(headerTable);

                // Customer Table
                PdfPTable custTable = new PdfPTable(2);
                custTable.setWidthPercentage(100);
                custTable.setSpacingAfter(15);

                String custName = rs.getString("LV_CUSTNAME");
                String fullAddr = String.join(", ",
                    rs.getString("LV_CUSTADDR1"), rs.getString("LV_CUSTADDR2"),
                    rs.getString("LV_CUSTCITY"), rs.getString("LV_CUSTPIN"));

                String[][] custData = {
                    {"Bill To", "Supplied To"},
                    {"Customer Name: " + custName, "Name: " + custName},
                    {"Address: " + fullAddr, "Address: " + fullAddr},
                    {"State: " + rs.getString("LV_CUSTSTATE"), "State: " + rs.getString("LV_CUSTSTATE")},
                    {"State Code: " + rs.getString("LV_STATECODE"), "State Code: " + rs.getString("LV_STATECODE")},
                    {"GSTIN / UIN: " + selectedGSTIN, "GSTIN / UIN: " + selectedGSTIN}
                };

                for (int i = 0; i < custData.length; i++) {
                    for (int j = 0; j < 2; j++) {
                        PdfPCell cell = new PdfPCell(new Phrase(custData[i][j], i == 0 ? tableHeaderFont : valueFont));
                        if (i == 0) cell.setBackgroundColor(headerBgColor);
                        else cell.setBackgroundColor(lightYellow);
                        cell.setPadding(5);
                        custTable.addCell(cell);
                    }
                }

                document.add(custTable);

                // Transactions Table
                PdfPTable txnTable = new PdfPTable(11);
                txnTable.setWidthPercentage(100);
                txnTable.setSpacingBefore(10f);
                txnTable.setHeaderRows(1);

                String[] txnHeaders = {"S.No", "Tran ID", "Tran Date", "Description", "SAC", "Taxable", "CGST", "SGST", "UGST", "IGST", "Total"};
                for (String h : txnHeaders) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
                    cell.setBackgroundColor(headerBgColor);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    txnTable.addCell(cell);
                }

                String txnQuery = "SELECT d.LV_CHRGTRANID, d.LV_CHRGTRANDATE, d.LV_DESCOFSERVICE, d.LV_CODEOFSERVICE, " +
                    "d.LV_CHRGAMT, d.LV_CGSTAMT, d.LV_SGSTAMT, d.LV_UGSTAMT, d.LV_IGSTAMT, d.LV_TOTAMT " +
                    "FROM GST_DETAILS d JOIN GST_LOGS l ON TRIM(d.CIF_ID) = TRIM(l.CIF_ID) " +
                    "WHERE UPPER(TRIM(d.CIF_ID)) = ? AND TRIM(l.GSTIN) = ?";

                if (year != null && month != null && !year.isEmpty() && !month.isEmpty()) {
                    txnQuery += " AND EXTRACT(YEAR FROM d.LV_INVOICEDATE) = ? AND EXTRACT(MONTH FROM d.LV_INVOICEDATE) = ?";
                }

                PreparedStatement txnStmt = conn.prepareStatement(txnQuery);
                txnStmt.setString(1, userCIF.trim().toUpperCase());
                txnStmt.setString(2, selectedGSTIN.trim());

                int paramIndex = 3;
                if (year != null && month != null && !year.isEmpty() && !month.isEmpty()) {
                    txnStmt.setInt(paramIndex++, Integer.parseInt(year));
                    txnStmt.setInt(paramIndex, Integer.parseInt(month));
                }

                ResultSet txnRs = txnStmt.executeQuery();

                int sno = 1;
               
                boolean hasTransactions = false;

                while (txnRs.next()) {
                    hasTransactions = true;
                    txnTable.addCell(String.valueOf(sno++));
                    txnTable.addCell(txnRs.getString("LV_CHRGTRANID"));
                    Date tdate = txnRs.getDate("LV_CHRGTRANDATE");
                    txnTable.addCell(tdate != null ? sdf.format(tdate) : "N/A");
                    txnTable.addCell(txnRs.getString("LV_DESCOFSERVICE"));
                    txnTable.addCell(txnRs.getString("LV_CODEOFSERVICE"));
                    txnTable.addCell(txnRs.getString("LV_CHRGAMT"));
                    txnTable.addCell(txnRs.getString("LV_CGSTAMT"));
                    txnTable.addCell(txnRs.getString("LV_SGSTAMT"));
                    txnTable.addCell(txnRs.getString("LV_UGSTAMT"));
                    txnTable.addCell(txnRs.getString("LV_IGSTAMT"));
                    txnTable.addCell(txnRs.getString("LV_TOTAMT"));
                }

                	if (hasTransactions) {
                		document.add(txnTable);
                	} else {
                		Paragraph noTxnMsg = new Paragraph("No transactions found for the selected month and year.",
                        FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 12, BaseColor.RED));
                		noTxnMsg.setSpacingBefore(10f);
                		document.add(noTxnMsg);
                }

                txnRs.close(); txnStmt.close();
            } else {
                document.add(new Paragraph("No invoice found for the given CIF_ID and GSTIN.", valueFont));
            }

            rs.close(); ps.close(); conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }

}
