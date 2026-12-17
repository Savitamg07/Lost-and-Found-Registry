package com.lostfound.controller;

import com.lostfound.dao.ClaimDAO;
import com.lostfound.dao.FoundItemDAO;
import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.Claim;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Handles simple administrator operations: viewing reports/claims,
 * approving/rejecting/returning claims, and deleting inappropriate reports.
 */
@WebServlet(urlPatterns = {
    "/admin/dashboard",
    "/admin/claim-action",
    "/admin/delete-lost",
    "/admin/delete-found"
})
public class AdminDashboardServlet extends HttpServlet {

    private final LostItemDAO lostItemDAO = new LostItemDAO();
    private final FoundItemDAO foundItemDAO = new FoundItemDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            req.setAttribute("claims", claimDAO.findAll());
            req.setAttribute("lostItems", lostItemDAO.findAll(null, null, null, 0));
            req.setAttribute("foundItems", foundItemDAO.findAll(null, null, null, 0));
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
        }
        req.getRequestDispatcher("/admin-dashboard.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/admin/claim-action":
                    handleClaimAction(req, res);
                    break;
                case "/admin/delete-lost":
                    int lostId = parseId(req.getParameter("id"));
                    lostItemDAO.deleteByAdmin(lostId);
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard?message=Lost+item+report+deleted.");
                    break;
                case "/admin/delete-found":
                    int foundId = parseId(req.getParameter("id"));
                    foundItemDAO.deleteByAdmin(foundId);
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard?message=Found+item+report+deleted.");
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            }
        } catch (SQLException e) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Database+error.");
        }
    }

    private void handleClaimAction(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {
        int claimId = parseId(req.getParameter("claimId"));
        String action = req.getParameter("action");

        Claim claim = claimDAO.findById(claimId);
        if (claim == null) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Claim+not+found.");
            return;
        }

        if ("approve".equals(action)) {
            claimDAO.updateStatus(claimId, "Approved");
            foundItemDAO.updateStatus(claim.getFoundId(), "Claimed");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?message=Claim+approved.");
        } else if ("reject".equals(action)) {
            claimDAO.updateStatus(claimId, "Rejected");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?message=Claim+rejected.");
        } else if ("return".equals(action)) {
            claimDAO.updateStatus(claimId, "Returned");
            foundItemDAO.updateStatus(claim.getFoundId(), "Returned");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?message=Item+marked+as+returned.");
        } else {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?error=Invalid+action.");
        }
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
