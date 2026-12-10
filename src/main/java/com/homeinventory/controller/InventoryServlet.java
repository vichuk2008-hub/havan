package com.homeinventory.controller;

import com.homeinventory.dao.CategoryDAO;
import com.homeinventory.dao.InventoryDAO;
import com.homeinventory.dao.NotificationDAO;
import com.homeinventory.model.InventoryItem;
import com.homeinventory.model.User;
import com.homeinventory.service.InventoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/inventory")
public class InventoryServlet extends HttpServlet {
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final InventoryService inventoryService = new InventoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        long userId = ((User) request.getSession().getAttribute("user")).getId();
        try {
            request.setAttribute("pageTitle", "Inventory");
            request.setAttribute("activePage", "inventory");
            String search = request.getParameter("search");
            String sort = request.getParameter("sort");
            long categoryId = parseOptionalId(request.getParameter("category"));
            request.setAttribute("items", inventoryDAO.getAll(userId, search, categoryId, sort));
            request.setAttribute("categories", categoryDAO.getAll(userId));
            request.setAttribute("search", search == null ? "" : search);
            request.setAttribute("selectedCategory", categoryId);
            request.setAttribute("selectedSort", sort == null ? "" : sort);
            request.getRequestDispatcher("/WEB-INF/views/inventory.jsp").forward(request, response);
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid category filter.");
        } catch (SQLException exception) {
            getServletContext().log("Inventory query failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Inventory data is temporarily unavailable.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long userId = ((User) request.getSession().getAttribute("user")).getId();
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                if (!inventoryDAO.delete(userId, id)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                    return;
                }
                request.getSession().setAttribute("flash", "Item removed from your inventory.");
            } else if ("stock".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                if (quantity < 0 || quantity > 1_000_000) throw new IllegalArgumentException("Quantity must be between 0 and 1,000,000.");
                if (!inventoryDAO.updateStock(userId, id, quantity)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                    return;
                }
                request.getSession().setAttribute("flash", "Stock quantity updated.");
            } else if ("add".equals(action) || "update".equals(action)) {
                InventoryItem item = InventoryService.fromForm(userId, request.getParameter("id"),
                        request.getParameter("categoryId"), request.getParameter("name"),
                        request.getParameter("quantity"), request.getParameter("purchasePrice"),
                        request.getParameter("purchaseDate"), request.getParameter("expiryDate"),
                        request.getParameter("warrantyExpiry"), request.getParameter("brand"),
                        request.getParameter("location"), request.getParameter("description"),
                        request.getParameter("imageUrl"));
                if (inventoryDAO.hasDuplicate(userId, item.getName(), item.getId())) {
                    request.getSession().setAttribute("flash", "Possible duplicate: an item with this name is already in your inventory.");
                    if ("update".equals(action)) {
                        if (!inventoryService.update(userId, item)) {
                            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Item or category not found.");
                            return;
                        }
                        notificationDAO.addDuplicateWarning(userId, item.getId(), item.getName());
                    } else {
                        long itemId = inventoryService.create(userId, item);
                        notificationDAO.addDuplicateWarning(userId, itemId, item.getName());
                    }
                } else if ("update".equals(action)) {
                    if (!inventoryService.update(userId, item)) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Item or category not found.");
                        return;
                    }
                    request.getSession().setAttribute("flash", "Item details updated.");
                } else {
                    inventoryService.create(userId, item);
                    request.getSession().setAttribute("flash", "Item added to your inventory.");
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown inventory action.");
                return;
            }
            notificationDAO.ensureInventoryAlerts(userId);
            response.sendRedirect(request.getContextPath() + "/inventory");
        } catch (IllegalArgumentException exception) {
            request.getSession().setAttribute("flashError", exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/inventory");
        } catch (SQLException exception) {
            getServletContext().log("Inventory update failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "The inventory could not be updated.");
        }
    }

    private static long parseOptionalId(String value) {
        if (value == null || value.isBlank()) return 0;
        long id = Long.parseLong(value);
        if (id < 0) throw new IllegalArgumentException("Invalid category.");
        return id;
    }
}
