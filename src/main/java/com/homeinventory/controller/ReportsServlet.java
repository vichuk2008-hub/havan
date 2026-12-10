package com.homeinventory.controller;

import com.homeinventory.dao.ReportDAO;
import com.homeinventory.model.InventoryItem;
import com.homeinventory.model.User;
import com.homeinventory.dao.InventoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@WebServlet("/reports")
public class ReportsServlet extends HttpServlet {
    private final ReportDAO reportDAO = new ReportDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        long userId = ((User) request.getSession().getAttribute("user")).getId();
        try {
            if ("csv".equals(request.getParameter("export"))) {
                exportCsv(userId, response);
                return;
            }
            request.setAttribute("pageTitle", "Reports");
            request.setAttribute("activePage", "reports");
            request.setAttribute("overview", reportDAO.getOverview(userId));
            request.setAttribute("categories", reportDAO.getCategoryTotals(userId));
            request.setAttribute("monthly", reportDAO.getMonthlyReport(userId));
            request.setAttribute("lowStock", reportDAO.getLowStock(userId));
            request.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Report generation failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Reports are temporarily unavailable.");
        }
    }

    private void exportCsv(long userId, HttpServletResponse response) throws SQLException, IOException {
        List<InventoryItem> items = inventoryDAO.getAll(userId, "", 0, "name");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"home-inventory-" + LocalDate.now() + ".csv\"");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        var writer = response.getWriter();
        writer.write("Name,Category,Quantity,Purchase price,Purchase date,Expiry date,Warranty expiry,Brand,Location,Description\r\n");
        for (InventoryItem item : items) {
            writeCsvRow(writer, item.getName(), item.getCategoryName(), String.valueOf(item.getQuantity()),
                    item.getPurchasePrice().toPlainString(), date(item.getPurchaseDate()), date(item.getExpiryDate()),
                    date(item.getWarrantyExpiry()), item.getBrand(), item.getLocation(), item.getDescription());
        }
        writer.flush();
    }

    private static String date(LocalDate date) { return date == null ? "" : date.toString(); }

    private static void writeCsvRow(java.io.PrintWriter writer, String... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) writer.write(',');
            String value = sanitizeCsvCell(values[i]);
            writer.write("\"" + value.replace("\"", "\"\"") + "\"");
        }
        writer.write("\r\n");
    }

    static String sanitizeCsvCell(String value) {
        if (value == null || value.isEmpty()) return "";
        int firstVisible = 0;
        while (firstVisible < value.length()) {
            char character = value.charAt(firstVisible);
            if (Character.isWhitespace(character) || Character.isISOControl(character) || character == '\uFEFF') {
                firstVisible++;
            } else {
                break;
            }
        }
        if (firstVisible < value.length() && "=+-@".indexOf(value.charAt(firstVisible)) >= 0) {
            return "'" + value;
        }
        return value;
    }
}
