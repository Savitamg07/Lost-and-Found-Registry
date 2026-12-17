<%@ include file="includes/header.jsp" %>
<%
    String error = (String) request.getAttribute("error");
%>
<div class="form-card">
    <h1>Admin Registration</h1>
    <p class="form-subtitle">Authorized staff only. A valid Admin Registration Code is required.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>

    <form action="<%= ctx %>/admin/register" method="post" data-validate-password="true">
        <div class="form-group">
            <label for="fullName">Full Name</label>
            <input type="text" id="fullName" name="fullName" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("fullName")) %>">
        </div>
        <div class="form-group">
            <label for="email">Admin Email</label>
            <input type="email" id="email" name="email" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("email")) %>">
        </div>
        <div class="form-row">
            <div class="form-group">
                <label for="password">Password (min 6 chars)</label>
                <input type="password" id="password" name="password" minlength="6" required>
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" required>
            </div>
        </div>
        <div class="form-group">
            <label for="adminCode">Admin Registration Code</label>
            <input type="password" id="adminCode" name="adminCode" required placeholder="Enter predefined admin code">
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">Register Administrator</button>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:0.9rem;">
        Already registered as admin? <a href="<%= ctx %>/admin/login">Admin Login</a>
    </p>
</div>
<%@ include file="includes/footer.jsp" %>
