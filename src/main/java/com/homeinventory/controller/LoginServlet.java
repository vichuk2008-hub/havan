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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.setAttribute("pageTitle", "Sign in");
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            User user = authService.login(request.getParameter("email"), request.getParameter("password"));
            if (user == null) {
                request.setAttribute("pageTitle", "Sign in");
                request.setAttribute("error", "Email or password is incorrect.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }
            request.changeSessionId();
            request.getSession().setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException exception) {
            getServletContext().log("Login failed because of a database error.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "We could not sign you in. Please try again.");
        }
    }
}
