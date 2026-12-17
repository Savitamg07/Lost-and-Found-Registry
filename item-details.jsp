<%@ include file="includes/header.jsp" %>
<%@ page import="com.lostfound.model.LostItem" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    String itemType = (String) request.getAttribute("itemType");
    LostItem lostItem = (LostItem) request.getAttribute("lostItem");
    FoundItem foundItem = (FoundItem) request.getAttribute("foundItem");
    Boolean alreadyClaimed = (Boolean) request.getAttribute("alreadyClaimed");
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>

<% if (error != null) { %>
    <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
<% } %>
<% if (message != null) { %>
    <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
<% } %>

<% if ("lost".equals(itemType) && lostItem != null) {
       boolean isOwner = currentUser != null && currentUser.getUserId() == lostItem.getUserId();
%>
<div class="card" style="max-width:860px; margin:0 auto;">
    <% if (lostItem.getImagePath() != null && !lostItem.getImagePath().isEmpty()) { %>
        <img src="<%= ctx %>/<%= ValidationUtil.escapeHtml(lostItem.getImagePath()) %>" alt="<%= ValidationUtil.escapeHtml(lostItem.getItemName()) %>" style="width:100%; max-height:360px; object-fit:contain; background:#f1f5f9;">
    <% } %>
    <div class="card-body" style="padding:28px;">
        <div style="margin-bottom:10px;">
            <span class="badge badge-lost">LOST &middot; <%= ValidationUtil.escapeHtml(lostItem.getStatus()) %></span>
            <span class="badge" style="background:#f1f5f9; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(lostItem.getCategory()) %></span>
        </div>
        <h1 style="font-size:1.75rem; margin-bottom:10px;"><%= ValidationUtil.escapeHtml(lostItem.getItemName()) %></h1>
        <p style="margin-bottom:18px; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(lostItem.getDescription()) %></p>

        <div class="table-wrap" style="margin-bottom:20px;">
            <table>
                <tr><th>Date Lost</th><td><%= lostItem.getDateLost() %></td></tr>
                <tr><th>Location Lost</th><td><%= (lostItem.getLocationLost() != null && !lostItem.getLocationLost().isEmpty()) ? ValidationUtil.escapeHtml(lostItem.getLocationLost()) : "Not specified" %></td></tr>
                <tr><th>Reported By</th><td><%= ValidationUtil.escapeHtml(lostItem.getReporterName()) %></td></tr>
                <tr><th>Contact Details</th><td><%= ValidationUtil.escapeHtml(lostItem.getContactDetails()) %></td></tr>
            </table>
        </div>

        <div style="display:flex; gap:10px; flex-wrap:wrap;">
            <a href="<%= ctx %>/lost-items" class="btn btn-outline">Back to Lost Items</a>
            <% if (isOwner) { %>
                <a href="<%= ctx %>/lost-items/edit?id=<%= lostItem.getLostId() %>" class="btn btn-primary">Edit Report</a>
                <form action="<%= ctx %>/lost-items/delete" method="post" style="display:inline;" onsubmit="return confirm('Delete this lost item report?');">
                    <input type="hidden" name="id" value="<%= lostItem.getLostId() %>">
                    <button type="submit" class="btn btn-danger">Delete Report</button>
                </form>
            <% } %>
        </div>
    </div>
</div>
<% } else if ("found".equals(itemType) && foundItem != null) {
       boolean isOwner = currentUser != null && currentUser.getUserId() == foundItem.getUserId();
       boolean canClaim = "Available".equalsIgnoreCase(foundItem.getStatus());
%>
<div class="card" style="max-width:860px; margin:0 auto;">
    <% if (foundItem.getImagePath() != null && !foundItem.getImagePath().isEmpty()) { %>
        <img src="<%= ctx %>/<%= ValidationUtil.escapeHtml(foundItem.getImagePath()) %>" alt="<%= ValidationUtil.escapeHtml(foundItem.getItemName()) %>" style="width:100%; max-height:360px; object-fit:contain; background:#f1f5f9;">
    <% } %>
    <div class="card-body" style="padding:28px;">
        <div style="margin-bottom:10px;">
            <span class="badge badge-found">FOUND &middot; <%= ValidationUtil.escapeHtml(foundItem.getStatus()) %></span>
            <span class="badge" style="background:#f1f5f9; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(foundItem.getCategory()) %></span>
        </div>
        <h1 style="font-size:1.75rem; margin-bottom:10px;"><%= ValidationUtil.escapeHtml(foundItem.getItemName()) %></h1>
        <p style="margin-bottom:18px; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(foundItem.getDescription()) %></p>

        <div class="table-wrap" style="margin-bottom:20px;">
            <table>
                <tr><th>Found Item ID</th><td>#<%= foundItem.getFoundId() %></td></tr>
                <tr><th>Date Found</th><td><%= foundItem.getDateFound() %></td></tr>
                <tr><th>Location Found</th><td><%= ValidationUtil.escapeHtml(foundItem.getLocationFound()) %></td></tr>
                <tr><th>Reported By</th><td><%= ValidationUtil.escapeHtml(foundItem.getReporterName()) %></td></tr>
                <tr><th>Contact Details</th><td><%= ValidationUtil.escapeHtml(foundItem.getContactDetails()) %></td></tr>
            </table>
        </div>

        <div style="display:flex; gap:10px; flex-wrap:wrap; margin-bottom:24px;">
            <a href="<%= ctx %>/found-items" class="btn btn-outline">Back to Found Items</a>
            <% if (isOwner) { %>
                <a href="<%= ctx %>/found-items/edit?id=<%= foundItem.getFoundId() %>" class="btn btn-primary">Edit Report</a>
                <form action="<%= ctx %>/found-items/delete" method="post" style="display:inline;" onsubmit="return confirm('Delete this found item report?');">
                    <input type="hidden" name="id" value="<%= foundItem.getFoundId() %>">
                    <button type="submit" class="btn btn-danger">Delete Report</button>
                </form>
            <% } %>
        </div>

        <% if (canClaim && !isOwner) { %>
            <hr style="border:none; border-top:1px solid var(--border); margin:16px 0 22px;">
            <h2 style="font-size:1.25rem; margin-bottom:6px;">Claim This Item</h2>
            <p style="color:var(--text-muted); font-size:0.9rem; margin-bottom:16px;">
                An administrator will verify your ownership details before approving the claim.
            </p>
            <% if (currentUser == null) { %>
                <a href="<%= ctx %>/login" class="btn btn-primary">Login to Submit a Claim</a>
            <% } else if (Boolean.TRUE.equals(alreadyClaimed)) { %>
                <div class="alert alert-success">You have already submitted a claim for this item. An administrator will review it shortly.</div>
            <% } else if (!currentUser.isAdmin()) { %>
                <form action="<%= ctx %>/claim" method="post">
                    <input type="hidden" name="foundId" value="<%= foundItem.getFoundId() %>">
                    <div class="form-row">
                        <div class="form-group">
                            <label>Claimant Name</label>
                            <input type="text" value="<%= ValidationUtil.escapeHtml(currentUser.getFullName()) %>" readonly>
                        </div>
                        <div class="form-group">
                            <label>Contact Number</label>
                            <input type="text" value="<%= ValidationUtil.escapeHtml(currentUser.getPhone()) %>" readonly>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Student ID</label>
                        <input type="text" value="<%= ValidationUtil.escapeHtml(currentUser.getStudentId()) %>" readonly>
                    </div>
                    <div class="form-group">
                        <label for="ownershipDescription">Ownership Description (Required)</label>
                        <textarea id="ownershipDescription" name="ownershipDescription" rows="3" required
                                  placeholder="Describe unique marks, contents, serial number, or proof of ownership..."></textarea>
                    </div>
                    <div class="form-group">
                        <label for="additionalInfo">Additional Identifying Information (Optional)</label>
                        <textarea id="additionalInfo" name="additionalInfo" rows="2"
                                  placeholder="Any extra details to help the admin verify your claim..."></textarea>
                    </div>
                    <button type="submit" class="btn btn-success">Submit Ownership Claim</button>
                </form>
            <% } %>
        <% } %>
    </div>
</div>
<% } %>

<%@ include file="includes/footer.jsp" %>
