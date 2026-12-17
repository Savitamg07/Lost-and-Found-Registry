<%@ include file="includes/header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lostfound.model.LostItem" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    List<LostItem> myLost = (List<LostItem>) request.getAttribute("myLostItems");
    List<FoundItem> myFound = (List<FoundItem>) request.getAttribute("myFoundItems");
%>

<div class="section-header">
    <div>
        <h1>My Reports</h1>
        <p style="color:var(--text-muted);">Manage the lost and found items you have reported.</p>
    </div>
    <div style="display:flex; gap:8px;">
        <a href="<%= ctx %>/report-lost" class="btn btn-outline">+ Report Lost</a>
        <a href="<%= ctx %>/report-found" class="btn btn-primary">+ Report Found</a>
    </div>
</div>

<h2 style="font-size:1.2rem; margin-bottom:12px;">My Lost Item Reports</h2>
<div class="table-wrap">
    <table>
        <thead>
            <tr>
                <th>Item Name</th>
                <th>Category</th>
                <th>Date Lost</th>
                <th>Location</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <% if (myLost == null || myLost.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No lost item reports yet.</td></tr>
            <% } else {
                   for (LostItem item : myLost) { %>
                <tr>
                    <td><a href="<%= ctx %>/lost-items/view?id=<%= item.getLostId() %>"><%= ValidationUtil.escapeHtml(item.getItemName()) %></a></td>
                    <td><%= ValidationUtil.escapeHtml(item.getCategory()) %></td>
                    <td><%= item.getDateLost() %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getLocationLost()) %></td>
                    <td><span class="badge badge-lost"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span></td>
                    <td style="display:flex; gap:6px;">
                        <a href="<%= ctx %>/lost-items/edit?id=<%= item.getLostId() %>" class="btn btn-outline btn-sm">Edit</a>
                        <form action="<%= ctx %>/lost-items/delete" method="post" onsubmit="return confirm('Delete this report?');">
                            <input type="hidden" name="id" value="<%= item.getLostId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                    </td>
                </tr>
            <% } } %>
        </tbody>
    </table>
</div>

<h2 style="font-size:1.2rem; margin-bottom:12px;">My Found Item Reports</h2>
<div class="table-wrap">
    <table>
        <thead>
            <tr>
                <th>Item Name</th>
                <th>Category</th>
                <th>Date Found</th>
                <th>Location</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <% if (myFound == null || myFound.isEmpty()) { %>
                <tr><td colspan="6" style="text-align:center; color:var(--text-muted);">No found item reports yet.</td></tr>
            <% } else {
                   for (FoundItem item : myFound) { %>
                <tr>
                    <td><a href="<%= ctx %>/found-items/view?id=<%= item.getFoundId() %>"><%= ValidationUtil.escapeHtml(item.getItemName()) %></a></td>
                    <td><%= ValidationUtil.escapeHtml(item.getCategory()) %></td>
                    <td><%= item.getDateFound() %></td>
                    <td><%= ValidationUtil.escapeHtml(item.getLocationFound()) %></td>
                    <td><span class="badge badge-found"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span></td>
                    <td style="display:flex; gap:6px;">
                        <a href="<%= ctx %>/found-items/edit?id=<%= item.getFoundId() %>" class="btn btn-outline btn-sm">Edit</a>
                        <form action="<%= ctx %>/found-items/delete" method="post" onsubmit="return confirm('Delete this report?');">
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
