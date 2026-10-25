package com.lifeline.controller;

import com.lifeline.model.Admin;
import com.lifeline.service.AdminService;
import com.lifeline.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller managing Admin Login, Logout, and Profile/Password modifications.
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/logout", "/admin/profile"})
public class AuthServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/login".equalsIgnoreCase(path)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("adminUser") != null) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        } else if ("/logout".equalsIgnoreCase(path)) {
            // Redirect GET /logout to login to prevent inadvertent logout via link prefetching
            response.sendRedirect(request.getContextPath() + "/login");
        } else if ("/admin/profile".equalsIgnoreCase(path)) {
            request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/login".equalsIgnoreCase(path)) {
            handleLogin(request, response);
        } else if ("/logout".equalsIgnoreCase(path)) {
            handleLogout(request, response);
        } else if ("/admin/profile".equalsIgnoreCase(path)) {
            handlePasswordChange(request, response);
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = ValidationUtil.clean(request.getParameter("username"));
        String password = request.getParameter("password");

        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            request.setAttribute("errorMessage", "Please provide both username and password.");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        Admin admin = adminService.authenticate(username, password);
        if (admin != null) {
            // Mitigate session fixation by invalidating old session and creating a new one
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes
            session.setAttribute("adminUser", admin);

            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            // Generic message that does not disclose whether the username exists
            request.setAttribute("errorMessage", "Invalid username or password. Please try again.");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login?logout=success");
    }

    private void handlePasswordChange(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Admin admin = (session != null) ? (Admin) session.getAttribute("adminUser") : null;

        if (admin == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String currentPass = request.getParameter("currentPassword");
        String newPass = request.getParameter("newPassword");
        String confirmPass = request.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(newPass) || !newPass.equals(confirmPass)) {
            request.setAttribute("errorMessage", "New password and confirmation do not match.");
            request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
            return;
        }

        try {
            boolean changed = adminService.changePassword(admin.getAdminId(), currentPass, newPass);
            if (changed) {
                request.setAttribute("successMessage", "Password updated successfully!");
            } else {
                request.setAttribute("errorMessage", "Could not update password.");
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
    }
}
