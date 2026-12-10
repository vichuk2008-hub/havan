package com.homeinventory.controller;

import com.homeinventory.dao.CategoryDAO;
import com.homeinventory.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/categories")
public class CategoriesServlet extends HttpServlet {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            long userId = ((User) request.getSession().getAttribute("user")).getId();
            request.setAttribute("pageTitle", "Categories");
            request.setAttribute("activePage", "categories");
            request.setAttribute("categories", categoryDAO.getAll(userId));
            request.getRequestDispatcher("/WEB-INF/views/categories.jsp").forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Category query failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Categories are temporarily unavailable.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        if (name == null || name.trim().isEmpty() || name.trim().length() > 80) {
            request.getSession().setAttribute("flashError", "Category name is required and must be 80 characters or fewer.");
            response.sendRedirect(request.getContextPath() + "/categories");
            return;
        }
        try {
            long userId = ((User) request.getSession().getAttribute("user")).getId();
            categoryDAO.insert(userId, name.trim());
            request.getSession().setAttribute("flash", "Category created.");
            response.sendRedirect(request.getContextPath() + "/categories");
        } catch (SQLException exception) {
            if (exception.getErrorCode() == 1062) {
                request.getSession().setAttribute("flashError", "You already have a category with that name.");
                response.sendRedirect(request.getContextPath() + "/categories");
                return;
            }
            getServletContext().log("Category creation failed.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "The category could not be created.");
        }
    }
}
