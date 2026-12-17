package com.lostfound.controller;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.LostItem;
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
 * Handles reporting, browsing, searching, editing, and deleting lost items.
 */
@WebServlet(urlPatterns = {
    "/lost-items",
    "/lost-items/view",
    "/report-lost",
    "/lost-items/edit",
    "/lost-items/delete"
})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class LostItemServlet extends HttpServlet {

    private final LostItemDAO lostItemDAO = new LostItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/lost-items":
                    listLostItems(req, res);
                    break;
                case "/lost-items/view":
                    viewLostItem(req, res);
                    break;
                case "/report-lost":
                    req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
                    break;
                case "/lost-items/edit":
                    showEditForm(req, res);
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/lost-items");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/lost-items.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        try {
            switch (path) {
                case "/report-lost":
                    createLostItem(req, res);
                    break;
                case "/lost-items/edit":
                    updateLostItem(req, res);
                    break;
                case "/lost-items/delete":
                    deleteLostItem(req, res);
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/lost-items");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
        }
    }

    private void listLostItems(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        String keyword = ValidationUtil.trim(req.getParameter("q"));
        String category = ValidationUtil.trim(req.getParameter("category"));
        String location = ValidationUtil.trim(req.getParameter("location"));

        List<LostItem> items = lostItemDAO.findAll(keyword, category, location, 0);
        req.setAttribute("lostItems", items);
        req.getRequestDispatcher("/lost-items.jsp").forward(req, res);
    }

    private void viewLostItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        int id = parseId(req.getParameter("id"));
        if (id <= 0) {
            res.sendRedirect(req.getContextPath() + "/lost-items?error=Invalid+item+ID.");
            return;
        }
        LostItem item = lostItemDAO.findById(id);
        if (item == null) {
            res.sendRedirect(req.getContextPath() + "/lost-items?error=Lost+item+not+found.");
            return;
        }
        req.setAttribute("itemType", "lost");
        req.setAttribute("lostItem", item);
        req.getRequestDispatcher("/item-details.jsp").forward(req, res);
    }

    private void createLostItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        LostItem item = extractAndValidate(req, false);
        if (item == null) {
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
            return;
        }
        item.setUserId(user.getUserId());

        try {
            Part imagePart = req.getPart("image");
            String imagePath = FileUploadUtil.saveImage(imagePart, getServletContext());
            item.setImagePath(imagePath);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
            return;
        }

        if (lostItemDAO.create(item)) {
            res.sendRedirect(req.getContextPath() + "/lost-items?message=Lost+item+reported+successfully.");
        } else {
            req.setAttribute("error", "Failed to save lost item report.");
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
        }
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("id"));
        LostItem item = lostItemDAO.findById(id);
        if (item == null || item.getUserId() != user.getUserId()) {
            res.sendRedirect(req.getContextPath() + "/lost-items?error=You+can+only+edit+your+own+reports.");
            return;
        }
        req.setAttribute("editItem", item);
        req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
    }

    private void updateLostItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("lostId"));
        LostItem existing = lostItemDAO.findById(id);
        if (existing == null || existing.getUserId() != user.getUserId()) {
            res.sendRedirect(req.getContextPath() + "/lost-items?error=Unauthorized+action.");
            return;
        }

        LostItem updated = extractAndValidate(req, true);
        if (updated == null) {
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
            return;
        }
        updated.setLostId(id);

        try {
            Part imagePart = req.getPart("image");
            String imagePath = FileUploadUtil.saveImage(imagePart, getServletContext());
            updated.setImagePath(imagePath);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
            return;
        }

        if (lostItemDAO.updateOwned(updated, user.getUserId())) {
            res.sendRedirect(req.getContextPath() + "/lost-items/view?id=" + id + "&message=Report+updated.");
        } else {
            req.setAttribute("error", "Failed to update report.");
            req.setAttribute("editItem", existing);
            req.getRequestDispatcher("/report-lost.jsp").forward(req, res);
        }
    }

    private void deleteLostItem(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = parseId(req.getParameter("id"));
        if (lostItemDAO.deleteOwned(id, user.getUserId())) {
            res.sendRedirect(req.getContextPath() + "/lost-items?message=Lost+item+report+deleted.");
        } else {
            res.sendRedirect(req.getContextPath() + "/lost-items?error=Unable+to+delete+report.");
        }
    }

    private LostItem extractAndValidate(HttpServletRequest req, boolean isEdit) {
        String itemName = ValidationUtil.trim(req.getParameter("itemName"));
        String category = ValidationUtil.trim(req.getParameter("category"));
        String description = ValidationUtil.trim(req.getParameter("description"));
        String dateStr = ValidationUtil.trim(req.getParameter("dateLost"));
        String locationLost = ValidationUtil.trim(req.getParameter("locationLost"));
        String contactDetails = ValidationUtil.trim(req.getParameter("contactDetails"));
        String status = ValidationUtil.trim(req.getParameter("status"));

        if (ValidationUtil.isBlank(itemName) || ValidationUtil.isBlank(category)
                || ValidationUtil.isBlank(description) || ValidationUtil.isBlank(dateStr)
                || ValidationUtil.isBlank(contactDetails)) {
            req.setAttribute("error", "All required fields must be filled out.");
            return null;
        }

        Date dateLost;
        try {
            dateLost = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Invalid date format.");
            return null;
        }

        LostItem item = new LostItem();
        item.setItemName(itemName);
        item.setCategory(category);
        item.setDescription(description);
        item.setDateLost(dateLost);
        item.setLocationLost(ValidationUtil.isBlank(locationLost) ? null : locationLost);
        item.setContactDetails(contactDetails);
        item.setStatus(isEdit && !ValidationUtil.isBlank(status) ? status : "Lost");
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
