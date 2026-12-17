package com.lostfound.controller;

import com.lostfound.dao.UserDAO;
import com.lostfound.db.DBConnection;
import com.lostfound.model.User;
import com.lostfound.util.PasswordUtil;
import com.lostfound.util.ValidationUtil;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Handles separate administrator registration (with secret code), login, and logout.
 */
@WebServlet(urlPatterns = {"/admin/register", "/admin/login", "/admin/logout"})
public class AdminAuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/admin/register":
                req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
                break;
            case "/admin/login":
                req.getRequestDispatcher("/admin-login.jsp").forward(req, res);
                break;
            case "/admin/logout":
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                res.sendRedirect(req.getContextPath() + "/admin/login?message=Admin+logged+out.");
                break;
            default:
                res.sendRedirect(req.getContextPath() + "/admin/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/admin/register".equals(path)) {
            handleAdminRegister(req, res);
        } else if ("/admin/login".equals(path)) {
            handleAdminLogin(req, res);
        }
    }

    private void handleAdminRegister(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String adminCode = ValidationUtil.trim(req.getParameter("adminCode"));

        if (ValidationUtil.isBlank(fullName) || ValidationUtil.isBlank(email)
                || ValidationUtil.isBlank(password) || ValidationUtil.isBlank(confirmPassword)
                || ValidationUtil.isBlank(adminCode)) {
            req.setAttribute("error", "All fields including the Admin Registration Code are required.");
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            return;
        }
        if (password.length() < 6) {
            req.setAttribute("error", "Password must be at least 6 characters long.");
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            return;
        }
        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            return;
        }
        if (!DBConnection.getAdminRegistrationCode().equals(adminCode)) {
            req.setAttribute("error", "Invalid Admin Registration Code. Ordinary users cannot register as administrators.");
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                req.setAttribute("error", "An account with this email already exists.");
                req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
                return;
            }

            User admin = new User();
            admin.setFullName(fullName);
            admin.setEmail(email);
            admin.setPhone(null);
            admin.setStudentId(null);
            admin.setPassword(PasswordUtil.hashPassword(password));
            admin.setRole("ADMIN");

            if (userDAO.registerUser(admin)) {
                res.sendRedirect(req.getContextPath() + "/admin/login?message=Admin+account+created.+Please+log+in.");
            } else {
                req.setAttribute("error", "Admin registration failed. Please try again.");
                req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/admin-register.jsp").forward(req, res);
        }
    }

    private void handleAdminLogin(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");

        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("/admin-login.jsp").forward(req, res);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
                req.setAttribute("error", "Invalid administrator credentials.");
                req.getRequestDispatcher("/admin-login.jsp").forward(req, res);
                return;
            }
            if (!user.isAdmin()) {
                req.setAttribute("error", "Access denied. This account does not have administrator privileges.");
                req.getRequestDispatcher("/admin-login.jsp").forward(req, res);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/admin-login.jsp").forward(req, res);
        }
    }
}
