package com.homeinventory.controller;

import com.homeinventory.model.User;
import com.homeinventory.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.setAttribute("pageTitle", "Create account");
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            authService.register(request.getParameter("fullName"), request.getParameter("email"), request.getParameter("password"));
            User user = authService.login(request.getParameter("email"), request.getParameter("password"));
            request.changeSessionId();
            request.getSession().setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (IllegalArgumentException exception) {
            request.setAttribute("pageTitle", "Create account");
            request.setAttribute("error", exception.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Registration failed because of a database error.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "We could not create your account. Please try again.");
        }
    }
}
