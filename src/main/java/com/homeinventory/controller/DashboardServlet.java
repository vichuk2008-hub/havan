package com.homeinventory.controller;

import com.homeinventory.dao.InventoryDAO;
import com.homeinventory.dao.NotificationDAO;
import com.homeinventory.dao.ReportDAO;
import com.homeinventory.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final ReportDAO reportDAO = new ReportDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        long userId = ((User) request.getSession().getAttribute("user")).getId();
        try {
            request.setAttribute("pageTitle", "Overview");
            request.setAttribute("activePage", "dashboard");
            notificationDAO.ensureInventoryAlerts(userId);
            request.setAttribute("overview", reportDAO.getOverview(userId));
            request.setAttribute("categories", reportDAO.getCategoryTotals(userId));
            request.setAttribute("monthly", reportDAO.getMonthlyPurchases(userId));
            request.setAttribute("recentItems", reportDAO.getRecentItems(userId, 5));
            request.setAttribute("notifications", notificationDAO.getAll(userId));
            request.setAttribute("unreadCount", notificationDAO.countUnread(userId));
            request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Dashboard query failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Dashboard data is temporarily unavailable.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long userId = ((User) request.getSession().getAttribute("user")).getId();
            notificationDAO.markAllRead(userId);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException exception) {
            getServletContext().log("Notification update failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Notifications could not be updated.");
        }
    }
}
