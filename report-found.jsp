<%@ include file="includes/header.jsp" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    FoundItem editItem = (FoundItem) request.getAttribute("editItem");
    boolean isEdit = (editItem != null);
    String error = (String) request.getAttribute("error");

    String itemName = isEdit ? editItem.getItemName() : ValidationUtil.trim(request.getParameter("itemName"));
    String category = isEdit ? editItem.getCategory() : ValidationUtil.trim(request.getParameter("category"));
    String description = isEdit ? editItem.getDescription() : ValidationUtil.trim(request.getParameter("description"));
    String dateFound = isEdit ? String.valueOf(editItem.getDateFound()) : ValidationUtil.trim(request.getParameter("dateFound"));
    String locationFound = isEdit ? editItem.getLocationFound() : ValidationUtil.trim(request.getParameter("locationFound"));
    String contactDetails = isEdit ? editItem.getContactDetails() : ValidationUtil.trim(request.getParameter("contactDetails"));
%>

<div class="form-card wide">
    <h1><%= isEdit ? "Edit Found Item Report" : "Report a Found Item" %></h1>
    <p class="form-subtitle">Help return a found belonging to its rightful owner on campus.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>

    <form action="<%= ctx %><%= isEdit ? "/found-items/edit" : "/report-found" %>" method="post" enctype="multipart/form-data">
        <% if (isEdit) { %>
            <input type="hidden" name="foundId" value="<%= editItem.getFoundId() %>">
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
            <textarea id="description" name="description" rows="4" required placeholder="General appearance and where it can be collected..."><%= ValidationUtil.escapeHtml(description) %></textarea>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="dateFound">Date Found</label>
                <input type="date" id="dateFound" name="dateFound" required value="<%= ValidationUtil.escapeHtml(dateFound) %>">
            </div>
            <div class="form-group">
                <label for="locationFound">Location Found</label>
                <input type="text" id="locationFound" name="locationFound" required placeholder="e.g., Science Block Room 204" value="<%= ValidationUtil.escapeHtml(locationFound) %>">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="contactDetails">Contact Details</label>
                <input type="text" id="contactDetails" name="contactDetails" required placeholder="Phone, Email, or Desk Location" value="<%= ValidationUtil.escapeHtml(contactDetails) %>">
            </div>
            <div class="form-group">
                <label for="image">Item Image (Optional, Max 5 MB: JPG/PNG/GIF/WEBP)</label>
                <input type="file" id="image" name="image" accept="image/jpeg,image/png,image/gif,image/webp">
            </div>
        </div>

        <div style="display:flex; gap:10px; margin-top:8px;">
            <button type="submit" class="btn btn-primary"><%= isEdit ? "Save Changes" : "Submit Found Report" %></button>
            <a href="<%= ctx %>/found-items" class="btn btn-outline">Cancel</a>
        </div>
    </form>
</div>
<%@ include file="includes/footer.jsp" %>
