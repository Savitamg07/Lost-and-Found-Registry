<%@ include file="includes/header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    List<FoundItem> items = (List<FoundItem>) request.getAttribute("foundItems");
    String q = ValidationUtil.trim(request.getParameter("q"));
    String cat = ValidationUtil.trim(request.getParameter("category"));
    String loc = ValidationUtil.trim(request.getParameter("location"));
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>

<div class="section-header">
    <div>
        <h1>Found Items</h1>
        <p style="color:var(--text-muted);">Browse items found on campus and submit a claim if one belongs to you.</p>
    </div>
    <a href="<%= ctx %>/report-found" class="btn btn-primary">+ Report Found Item</a>
</div>

<% if (error != null) { %>
    <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
<% } %>
<% if (message != null) { %>
    <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
<% } %>

<form action="<%= ctx %>/found-items" method="get" class="filter-bar">
    <div class="form-group" style="margin-bottom:0;">
        <label for="q">Search by Item Name</label>
        <input type="text" id="q" name="q" placeholder="e.g., Water Bottle, Keys, Laptop Charger" value="<%= ValidationUtil.escapeHtml(q) %>">
    </div>
    <div class="form-group" style="margin-bottom:0;">
        <label for="category">Category</label>
        <select id="category" name="category">
            <option value="">All Categories</option>
            <option value="Electronics" <%= "Electronics".equals(cat) ? "selected" : "" %>>Electronics</option>
            <option value="Documents & IDs" <%= "Documents & IDs".equals(cat) ? "selected" : "" %>>Documents &amp; IDs</option>
            <option value="Bags & Wallets" <%= "Bags & Wallets".equals(cat) ? "selected" : "" %>>Bags &amp; Wallets</option>
            <option value="Keys" <%= "Keys".equals(cat) ? "selected" : "" %>>Keys</option>
            <option value="Books & Notes" <%= "Books & Notes".equals(cat) ? "selected" : "" %>>Books &amp; Notes</option>
            <option value="Clothing & Accessories" <%= "Clothing & Accessories".equals(cat) ? "selected" : "" %>>Clothing &amp; Accessories</option>
            <option value="Other" <%= "Other".equals(cat) ? "selected" : "" %>>Other</option>
        </select>
    </div>
    <div class="form-group" style="margin-bottom:0;">
        <label for="location">Location</label>
        <input type="text" id="location" name="location" placeholder="e.g., Cafeteria" value="<%= ValidationUtil.escapeHtml(loc) %>">
    </div>
    <div style="display:flex; gap:8px;">
        <button type="submit" class="btn btn-primary">Filter</button>
        <a href="<%= ctx %>/found-items" class="btn btn-outline">Reset</a>
    </div>
</form>

<% if (items == null || items.isEmpty()) { %>
    <div class="card" style="padding:32px; text-align:center;">
        <p style="color:var(--text-muted);">No found items matched your search criteria.</p>
    </div>
<% } else { %>
    <div class="grid">
        <% for (FoundItem item : items) {
               boolean isOwner = currentUser != null && currentUser.getUserId() == item.getUserId();
        %>
        <div class="card">
            <% if (item.getImagePath() != null && !item.getImagePath().isEmpty()) { %>
                <img src="<%= ctx %>/<%= ValidationUtil.escapeHtml(item.getImagePath()) %>" alt="<%= ValidationUtil.escapeHtml(item.getItemName()) %>" class="card-img">
            <% } else { %>
                <div class="card-img-placeholder">No Image Provided</div>
            <% } %>
            <div class="card-body">
                <div>
                    <span class="badge badge-found"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span>
                    <span class="badge" style="background:#f1f5f9; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(item.getCategory()) %></span>
                </div>
                <div class="card-title"><%= ValidationUtil.escapeHtml(item.getItemName()) %></div>
                <div class="card-meta">
                    <strong>Location:</strong> <%= ValidationUtil.escapeHtml(item.getLocationFound()) %><br>
                    <strong>Date Found:</strong> <%= item.getDateFound() %>
                </div>
                <div class="card-actions">
                    <a href="<%= ctx %>/found-items/view?id=<%= item.getFoundId() %>" class="btn btn-outline btn-sm">
                        <%= "Available".equalsIgnoreCase(item.getStatus()) && !isOwner ? "View &amp; Claim" : "View Details" %>
                    </a>
                    <% if (isOwner) { %>
                        <a href="<%= ctx %>/found-items/edit?id=<%= item.getFoundId() %>" class="btn btn-outline btn-sm">Edit</a>
                        <form action="<%= ctx %>/found-items/delete" method="post" style="display:inline;" onsubmit="return confirm('Delete this found item report?');">
                            <input type="hidden" name="id" value="<%= item.getFoundId() %>">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                    <% } %>
                </div>
            </div>
        </div>
        <% } %>
    </div>
<% } %>

<%@ include file="includes/footer.jsp" %>
