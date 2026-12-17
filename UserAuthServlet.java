package com.lostfound.controller;

import com.lostfound.dao.UserDAO;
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
 * Handles student/user registration, login, and logout.
 */
@WebServlet(urlPatterns = {"/register", "/login", "/logout"})
public class UserAuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/register":
                req.getRequestDispatcher("/register.jsp").forward(req, res);
                break;
            case "/login":
                req.getRequestDispatcher("/login.jsp").forward(req, res);
                break;
            case "/logout":
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                res.sendRedirect(req.getContextPath() + "/login?message=You+have+been+logged+out.");
                break;
            default:
                res.sendRedirect(req.getContextPath() + "/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/register".equals(path)) {
            handleRegister(req, res);
        } else if ("/login".equals(path)) {
            handleLogin(req, res);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String phone = ValidationUtil.trim(req.getParameter("phone"));
        String studentId = ValidationUtil.trim(req.getParameter("studentId"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(fullName) || ValidationUtil.isBlank(email)
                || ValidationUtil.isBlank(phone) || ValidationUtil.isBlank(studentId)
                || ValidationUtil.isBlank(password) || ValidationUtil.isBlank(confirmPassword)) {
            req.setAttribute("error", "All fields are required.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            req.setAttribute("error", "Please enter a valid phone number.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        if (password.length() < 6) {
            req.setAttribute("error", "Password must be at least 6 characters long.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        if (!password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                req.setAttribute("error", "An account with this email already exists.");
                req.getRequestDispatcher("/register.jsp").forward(req, res);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setStudentId(studentId);
            user.setPassword(PasswordUtil.hashPassword(password));
            user.setRole("USER");

            if (userDAO.registerUser(user)) {
                res.sendRedirect(req.getContextPath() + "/login?message=Registration+successful.+Please+log+in.");
            } else {
                req.setAttribute("error", "Registration failed. Please try again.");
                req.getRequestDispatcher("/register.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, res);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");

        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Email and password are required.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/login.jsp").forward(req, res);
                return;
            }
            if (user.isAdmin()) {
                req.setAttribute("error", "Administrators must sign in through the Admin Login page.");
                req.getRequestDispatcher("/login.jsp").forward(req, res);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            res.sendRedirect(req.getContextPath() + "/home");
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/login.jsp").forward(req, res);
        }
    }
}
