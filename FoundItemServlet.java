package com.lostfound.controller;

import com.lostfound.dao.ClaimDAO;
import com.lostfound.dao.FoundItemDAO;
import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.FoundItem;
import com.lostfound.model.User;
import com.lostfound.util.FileUploadUtil;
import com.lostfound.util.ValidationUtil;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

/**
 * Handles reporting, browsing, searching, editing, and deleting found items,
 * as well as viewing the current user's own reports.
 */
@WebServlet(urlPatterns = {
    "/found-items",
    "/found-items/view",
    "/report-found",
    "/found-items/edit",
    "/found-items/delete",
    "/my-reports"
})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class FoundItemServlet extends HttpServlet {

    private final FoundItemDAO foundItemDAO = new FoundItemDAO();
    private final LostItemDAO lostItemDAO = new LostItemDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/found-items":
                    listFoundItems(req, res);
                    break;
                case "/found-items/view":
                    viewFoundItem(req, res);
                    break;
                case "/report-found":
                    req.getRequestDispatcher("/report-found.jsp").forward(req, res);
                    break;
                case "/found-items/edit":
                    showEditForm(req, res);
                    break;
                case "/my-reports":
                    showMyReports(req, res);
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/found-items");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/found-items.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/report-found":
                    createFoundItem(req, res);
                    break;
                case "/found-items/edit":
                    updateFoundItem(req, res);
                    break;
                case "/found-items/delete":
                    deleteFoundItem(req, res);
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/found-items");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
        }
    }

    private void listFoundItems(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        String keyword = ValidationUtil.trim(req.getParameter("q"));
        String category = ValidationUtil.trim(req.getParameter("category"));
        String location = ValidationUtil.trim(req.getParameter("location"));

        List<FoundItem> items = foundItemDAO.findAll(keyword, category, location, 0);
        req.setAttribute("foundItems", items);
        req.getRequestDispatcher("/found-items.jsp").forward(req, res);
    }

    private void viewFoundItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        int id = parseId(req.getParameter("id"));
        if (id <= 0) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Invalid+item+ID.");
            return;
        }
        FoundItem item = foundItemDAO.findById(id);
        if (item == null) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Found+item+not+found.");
            return;
        }
        User currentUser = (User) req.getSession().getAttribute("user");
        boolean alreadyClaimed = currentUser != null && claimDAO.hasUserClaimed(id, currentUser.getUserId());
        req.setAttribute("alreadyClaimed", alreadyClaimed);
        req.setAttribute("itemType", "found");
        req.setAttribute("foundItem", item);
        req.getRequestDispatcher("/item-details.jsp").forward(req, res);
    }

    private void showMyReports(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        req.setAttribute("myLostItems", lostItemDAO.findByUserId(user.getUserId()));
        req.setAttribute("myFoundItems", foundItemDAO.findByUserId(user.getUserId()));
        req.getRequestDispatcher("/my-reports.jsp").forward(req, res);
    }

    private void createFoundItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        FoundItem item = extractAndValidate(req);
        if (item == null) {
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
            return;
        }
        item.setUserId(user.getUserId());

        try {
            Part imagePart = req.getPart("image");
            String imagePath = FileUploadUtil.saveImage(imagePart, getServletContext());
            item.setImagePath(imagePath);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
            return;
        }

        if (foundItemDAO.create(item)) {
            res.sendRedirect(req.getContextPath() + "/found-items?message=Found+item+reported+successfully.");
        } else {
            req.setAttribute("error", "Failed to save found item report.");
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
        }
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("id"));
        FoundItem item = foundItemDAO.findById(id);
        if (item == null || item.getUserId() != user.getUserId()) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=You+can+only+edit+your+own+reports.");
            return;
        }
        req.setAttribute("editItem", item);
        req.getRequestDispatcher("/report-found.jsp").forward(req, res);
    }

    private void updateFoundItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("foundId"));
        FoundItem existing = foundItemDAO.findById(id);
        if (existing == null || existing.getUserId() != user.getUserId()) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Unauthorized+action.");
            return;
        }

        FoundItem updated = extractAndValidate(req);
        if (updated == null) {
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
            return;
        }
        updated.setFoundId(id);

        try {
            Part imagePart = req.getPart("image");
            String imagePath = FileUploadUtil.saveImage(imagePart, getServletContext());
            updated.setImagePath(imagePath);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
            return;
        }

        if (foundItemDAO.updateOwned(updated, user.getUserId())) {
            res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + id + "&message=Report+updated.");
        } else {
            req.setAttribute("error", "Failed to update report.");
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-found.jsp").forward(req, res);
        }
    }

    private void deleteFoundItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("id"));
        if (foundItemDAO.deleteOwned(id, user.getUserId())) {
            res.sendRedirect(req.getContextPath() + "/found-items?message=Found+item+report+deleted.");
        } else {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Unable+to+delete+report.");
        }
    }

    private FoundItem extractAndValidate(HttpServletRequest req) {
        String itemName = ValidationUtil.trim(req.getParameter("itemName"));
        String category = ValidationUtil.trim(req.getParameter("category"));
        String description = ValidationUtil.trim(req.getParameter("description"));
        String dateStr = ValidationUtil.trim(req.getParameter("dateFound"));
        String locationFound = ValidationUtil.trim(req.getParameter("locationFound"));
        String contactDetails = ValidationUtil.trim(req.getParameter("contactDetails"));

        if (ValidationUtil.isBlank(itemName) || ValidationUtil.isBlank(category)
                || ValidationUtil.isBlank(description) || ValidationUtil.isBlank(dateStr)
                || ValidationUtil.isBlank(locationFound) || ValidationUtil.isBlank(contactDetails)) {
            req.setAttribute("error", "All required fields must be filled out.");
            return null;
        }

        Date dateFound;
        try {
            dateFound = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Invalid date format.");
            return null;
        }

        FoundItem item = new FoundItem();
        item.setItemName(itemName);
        item.setCategory(category);
        item.setDescription(description);
        item.setDateFound(dateFound);
        item.setLocationFound(locationFound);
        item.setContactDetails(contactDetails);
        return item;
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
