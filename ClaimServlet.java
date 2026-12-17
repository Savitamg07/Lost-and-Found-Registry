package com.lostfound.controller;

import com.lostfound.dao.ClaimDAO;
import com.lostfound.dao.FoundItemDAO;
import com.lostfound.model.Claim;
import com.lostfound.model.FoundItem;
import com.lostfound.model.User;
import com.lostfound.util.ValidationUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Handles submitting ownership claims and viewing user claim statuses.
 */
@WebServlet(urlPatterns = {"/claim"})
public class ClaimServlet extends HttpServlet {

    private final ClaimDAO claimDAO = new ClaimDAO();
    private final FoundItemDAO foundItemDAO = new FoundItemDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = (User) req.getSession().getAttribute("user");

        if (user.isAdmin()) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Administrators+cannot+submit+claims.");
            return;
        }

        int foundId;
        try {
            foundId = Integer.parseInt(req.getParameter("foundId"));
        } catch (NumberFormatException e) {
            res.sendRedirect(req.getContextPath() + "/found-items?error=Invalid+found+item+ID.");
            return;
        }

        String ownershipDescription = ValidationUtil.trim(req.getParameter("ownershipDescription"));
        String additionalInfo = ValidationUtil.trim(req.getParameter("additionalInfo"));

        if (ValidationUtil.isBlank(ownershipDescription)) {
            res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=Ownership+description+is+required.");
            return;
        }

        try {
            FoundItem item = foundItemDAO.findById(foundId);
            if (item == null) {
                res.sendRedirect(req.getContextPath() + "/found-items?error=Found+item+not+found.");
                return;
            }
            if (!"Available".equalsIgnoreCase(item.getStatus())) {
                res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=This+item+is+no+longer+available+for+claiming.");
                return;
            }
            if (item.getUserId() == user.getUserId()) {
                res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=You+cannot+claim+an+item+you+reported+found.");
                return;
            }
            if (claimDAO.hasUserClaimed(foundId, user.getUserId())) {
                res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=You+have+already+submitted+a+claim+for+this+item.");
                return;
            }

            Claim claim = new Claim();
            claim.setFoundId(foundId);
            claim.setClaimantId(user.getUserId());
            claim.setOwnershipDescription(ownershipDescription);
            claim.setAdditionalInformation(additionalInfo);

            if (claimDAO.create(claim)) {
                res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&message=Claim+submitted+successfully.+An+admin+will+verify+your+ownership.");
            } else {
                res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=Unable+to+submit+claim.");
            }
        } catch (SQLException e) {
            res.sendRedirect(req.getContextPath() + "/found-items/view?id=" + foundId + "&error=Database+error.");
        }
    }
}
