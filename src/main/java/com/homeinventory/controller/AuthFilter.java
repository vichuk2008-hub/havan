package com.homeinventory.controller;

import com.homeinventory.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter("/*")
public class AuthFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpRequest.setCharacterEncoding("UTF-8");
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "DENY");
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        HttpSession session = httpRequest.getSession(true);
        if (session.getAttribute("csrfToken") == null) {
            byte[] token = new byte[32];
            RANDOM.nextBytes(token);
            session.setAttribute("csrfToken", Base64.getUrlEncoder().withoutPadding().encodeToString(token));
        }
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        boolean publicPath = path.equals("/") || path.equals("/index.jsp") || path.equals("/login")
                || path.equals("/register") || path.startsWith("/assets/");
        if ("POST".equalsIgnoreCase(httpRequest.getMethod())) {
            String expected = (String) session.getAttribute("csrfToken");
            String submitted = httpRequest.getParameter("csrfToken");
            if (expected == null || !expected.equals(submitted)) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token. Reload the page and try again.");
                return;
            }
        }
        User user = (User) session.getAttribute("user");
        if (!publicPath && user == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }
        if (user != null) httpRequest.setAttribute("currentUser", user);
        chain.doFilter(request, response);
    }
}
