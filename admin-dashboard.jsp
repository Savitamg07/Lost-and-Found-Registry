<%@ include file="includes/header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lostfound.model.Claim" %>
<%@ page import="com.lostfound.model.LostItem" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    List<Claim> claims = (List<Claim>) request.getAttribute("claims");
    List<LostItem> lostItems = (List<LostItem>) request.getAttribute("lostItems");
    List<FoundItem> foundItems = (List<FoundItem>) request.getAttribute("foundItems");
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>

<div class="section-header">
    <div>
        <h1>Administrator Dashboard</h1>
        <p style="color:var(--text-muted);">Verify ownership claims and moderate lost &amp; found reports.</p>
    </div>
</div>

<% if (error != null) { %>
    <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
<% } %>
<% if (message != null) { %>
    <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
<% } %>

<h2 style="font-size:1.25rem; margin-bottom:12px;">Submitted Claims</h2>
<div class="table-wrap">
    <table>
        <thead>
            <tr>
                <th>Claim ID</th>
                <th>Found Item</th>
                <th>Claimant</th>
                <th>Ownership Details</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <% if (claims == null || claims.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No claims submitted yet.</td></tr>
            <% } else {
                   for (Claim c : claims) {
                       String statusClass = "badge-pending";
                       if ("Approved".equalsIgnoreCase(c.getClaimStatus())) statusClass = "badge-approved";
                       else if ("Rejected".equalsIgnoreCase(c.getClaimStatus())) statusClass = "badge-rejected";
                       else if ("Returned".equalsIgnoreCase(c.getClaimStatus())) statusClass = "badge-returned";
            %>
                <tr>
                    <td>#<%= c.getClaimId() %></td>
                    <td><a href="<%= ctx %>/found-items/view?id=<%= c.getFoundId() %>"><%= ValidationUtil.escapeHtml(c.getItemName()) %> (#<%= c.getFoundId() %>)</a></td>
                    <td>
                        <strong><%= ValidationUtil.escapeHtml(c.getClaimantName()) %></strong><br>
                        <small style="color:var(--text-muted);">ID: <%= ValidationUtil.escapeHtml(c.getClaimantStudentId()) %> | <%= ValidationUtil.escapeHtml(c.getClaimantPhone()) %></small>
                    </td>
                    <td>
                        <%= ValidationUtil.escapeHtml(c.getOwnershipDescription()) %>
                        <% if (c.getAdditionalInformation() != null && !c.getAdditionalInformation().isEmpty()) { %>
                            <br><small style="color:var(--text-muted);">Extra: <%= ValidationUtil.escapeHtml(c.getAdditionalInformation()) %></small>
                        <% } %>
                    </td>
                    <td><span class="badge <%= statusClass %>"><%= ValidationUtil.escapeHtml(c.getClaimStatus()) %></span></td>
                    <td>
                        <div style="display:flex; gap:6px; flex-wrap:wrap;">
                            <% if ("Pending".equalsIgnoreCase(c.getClaimStatus())) { %>
                                <form action="<%= ctx %>/admin/claim-action" method="post">
                                    <input type="hidden" name="claimId" value="<%= c.getClaimId() %>">
                                    <input type="hidden" name="action" value="approve">
                                    <button type="submit" class="btn btn-success btn-sm">Approve</button>
                                </form>
                                <form action="<%= ctx %>/admin/claim-action" method="post">
                                    <input type="hidden" name="claimId" value="<%= c.getClaimId() %>">
                                    <input type="hidden" name="action" value="reject">
                                    <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                </form>
                            <% } else if ("Approved".equalsIgnoreCase(c.getClaimStatus())) { %>
                                <form action="<%= ctx %>/admin/claim-action" method="post">
                                    <input type="hidden" name="claimId" value="<%= c.getClaimId() %>">
                                    <input type="hidden" name="action" value="return">
                                    <button type="submit" class="btn btn-primary btn-sm">Mark Returned</button>
                                </form>
                            <% } else { %>
                                <span style="color:var(--text-muted); font-size:0.85rem;">Completed</span>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <% } } %>
        </tbody>
    </table>
</div>

<h2 style="font-size:1.25rem; margin-bottom:12px;">All Lost Item Reports</h2>
<div class="table-wrap">
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Item Name</th>
                <th>Category</th>
                <th>Location</th>
                <th>Reporter</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <% if (lostItems == null || lostItems.isEmpty()) { %>
                <tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No lost item reports.</td></tr>
            <% } else {
                   for (LostItem item : lostItems) { %>
                <tr>
                    <td>#<%= item.getLostId() %></td>
                    <td><a href="<%= ctx %>/lost-items/view?id=<%= item.getLostId() %>"><%= ValidationUtil.escapeHtml(item.getItemName()) %></a></td>
                    <td><%= ValidationUtil.escapeHtml(item.getCategory()) %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getLocationLost()) %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getReporterName()) %></td>
                    <td><span class="badge badge-lost"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span></td>
                    <td>
                        <form action="<%= ctx %>/admin/delete-lost" method="post" onsubmit="return confirm('Delete this lost item report?');">
                            <input type="hidden" name="id" value="<%= item.getLostId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                    </td>
                </tr>
            <% } } %>
        </tbody>
    </table>
</div>

<h2 style="font-size:1.25rem; margin-bottom:12px;">All Found Item Reports</h2>
<div class="table-wrap">
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Item Name</th>
                <th>Category</th>
                <th>Location</th>
                <th>Reporter</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <% if (foundItems == null || foundItems.isEmpty()) { %>
                <tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No found item reports.</td></tr>
            <% } else {
                   for (FoundItem item : foundItems) { %>
                <tr>
                    <td>#<%= item.getFoundId() %></td>
                    <td><a href="<%= ctx %>/found-items/view?id=<%= item.getFoundId() %>"><%= ValidationUtil.escapeHtml(item.getItemName()) %></a></td>
                    <td><%= ValidationUtil.escapeHtml(item.getCategory()) %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getLocationFound()) %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getReporterName()) %></td>
                    <td><span class="badge badge-found"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span></td>
                    <td>
                        <form action="<%= ctx %>/admin/delete-found" method="post" onsubmit="return confirm('Delete this found item report?');">
                            <input type="hidden" name="id" value="<%= item.getFoundId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                    </td>
                </tr>
            <% } } %>
        </tbody>
    </table>
</div>

<%@ include file="includes/footer.jsp" %>
