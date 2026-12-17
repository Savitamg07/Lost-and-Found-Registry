<%@ include file="includes/header.jsp" %>
<%@ page import="com.lostfound.model.LostItem" %>
<%
    LostItem editItem = (LostItem) request.getAttribute("editItem");
    boolean isEdit = (editItem != null);
    String error = (String) request.getAttribute("error");

    String itemName = isEdit ? editItem.getItemName() : ValidationUtil.trim(request.getParameter("itemName"));
    String category = isEdit ? editItem.getCategory() : ValidationUtil.trim(request.getParameter("category"));
    String description = isEdit ? editItem.getDescription() : ValidationUtil.trim(request.getParameter("description"));
    String dateLost = isEdit ? String.valueOf(editItem.getDateLost()) : ValidationUtil.trim(request.getParameter("dateLost"));
    String locationLost = isEdit ? editItem.getLocationLost() : ValidationUtil.trim(request.getParameter("locationLost"));
    String contactDetails = isEdit ? editItem.getContactDetails() : ValidationUtil.trim(request.getParameter("contactDetails"));
    String status = isEdit ? editItem.getStatus() : "Lost";
%>

<div class="form-card wide">
    <h1><%= isEdit ? "Edit Lost Item Report" : "Report a Lost Item" %></h1>
    <p class="form-subtitle">Provide accurate details so anyone who finds your belonging can reach you.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>

    <form action="<%= ctx %><%= isEdit ? "/lost-items/edit" : "/report-lost" %>" method="post" enctype="multipart/form-data">
        <% if (isEdit) { %>
            <input type="hidden" name="lostId" value="<%= editItem.getLostId() %>">
        <% } %>

        <div class="form-row">
            <div class="form-group">
                <label for="itemName">Item Name</label>
                <input type="text" id="itemName" name="itemName" required value="<%= ValidationUtil.escapeHtml(itemName) %>">
            </div>
            <div class="form-group">
                <label for="category">Category</label>
                <select id="category" name="category" required>
                    <option value="">Select Category</option>
                    <option value="Electronics" <%= "Electronics".equals(category) ? "selected" : "" %>>Electronics</option>
                    <option value="Documents & IDs" <%= "Documents & IDs".equals(category) ? "selected" : "" %>>Documents &amp; IDs</option>
                    <option value="Bags & Wallets" <%= "Bags & Wallets".equals(category) ? "selected" : "" %>>Bags &amp; Wallets</option>
                    <option value="Keys" <%= "Keys".equals(category) ? "selected" : "" %>>Keys</option>
                    <option value="Books & Notes" <%= "Books & Notes".equals(category) ? "selected" : "" %>>Books &amp; Notes</option>
                    <option value="Clothing & Accessories" <%= "Clothing & Accessories".equals(category) ? "selected" : "" %>>Clothing &amp; Accessories</option>
                    <option value="Other" <%= "Other".equals(category) ? "selected" : "" %>>Other</option>
                </select>
            </div>
        </div>

        <div class="form-group">
            <label for="description">Description</label>
            <textarea id="description" name="description" rows="4" required placeholder="Color, brand, distinguishing marks..."><%= ValidationUtil.escapeHtml(description) %></textarea>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="dateLost">Date Lost</label>
                <input type="date" id="dateLost" name="dateLost" required value="<%= ValidationUtil.escapeHtml(dateLost) %>">
            </div>
            <div class="form-group">
                <label for="locationLost">Location Lost (Optional)</label>
                <input type="text" id="locationLost" name="locationLost" placeholder="e.g., Main Library 2nd Floor" value="<%= ValidationUtil.escapeHtml(locationLost) %>">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="contactDetails">Contact Details</label>
                <input type="text" id="contactDetails" name="contactDetails" required placeholder="Phone or Campus Email" value="<%= ValidationUtil.escapeHtml(contactDetails) %>">
            </div>
            <div class="form-group">
                <label for="image">Item Image (Optional, Max 5 MB: JPG/PNG/GIF/WEBP)</label>
                <input type="file" id="image" name="image" accept="image/jpeg,image/png,image/gif,image/webp">
            </div>
        </div>

        <% if (isEdit) { %>
        <div class="form-group">
            <label for="status">Status</label>
            <select id="status" name="status">
                <option value="Lost" <%= "Lost".equals(status) ? "selected" : "" %>>Lost</option>
                <option value="Found" <%= "Found".equals(status) ? "selected" : "" %>>Found</option>
                <option value="Closed" <%= "Closed".equals(status) ? "selected" : "" %>>Closed</option>
            </select>
        </div>
        <% } %>

        <div style="display:flex; gap:10px; margin-top:8px;">
            <button type="submit" class="btn btn-primary"><%= isEdit ? "Save Changes" : "Submit Lost Report" %></button>
            <a href="<%= ctx %>/lost-items" class="btn btn-outline">Cancel</a>
        </div>
    </form>
</div>
<%@ include file="includes/footer.jsp" %>
