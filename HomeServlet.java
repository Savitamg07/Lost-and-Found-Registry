package com.lostfound.controller;

import com.lostfound.dao.FoundItemDAO;
import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Loads recently reported lost and found items for the homepage.
 */
@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {

    private final LostItemDAO lostItemDAO = new LostItemDAO();
    private final FoundItemDAO foundItemDAO = new FoundItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            List<LostItem> recentLost = lostItemDAO.findAll(null, null, null, 4);
            List<FoundItem> recentFound = foundItemDAO.findAll(null, null, null, 4);
            req.setAttribute("recentLost", recentLost);
            req.setAttribute("recentFound", recentFound);
        } catch (SQLException e) {
            req.setAttribute("error", "Unable to load recent items: " + e.getMessage());
        }
        req.getRequestDispatcher("/index.jsp").forward(req, res);
    }
}
