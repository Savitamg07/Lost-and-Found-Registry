<%@ include file="includes/header.jsp" %>
<%
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>
<div class="form-card">
    <h1>Administrator Login</h1>
    <p class="form-subtitle">Sign in to verify ownership claims and manage campus reports.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>
    <% if (message != null) { %>
        <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
    <% } %>

    <form action="<%= ctx %>/admin/login" method="post">
        <div class="form-group">
            <label for="email">Administrator Email</label>
            <input type="email" id="email" name="email" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("email")) %>">
        </div>
        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" required>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">Admin Sign In</button>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:0.9rem;">
        Need an admin account? <a href="<%= ctx %>/admin/register">Register with Code</a> &middot;
        <a href="<%= ctx %>/login">Student Login</a>
    </p>
</div>
<%@ include file="includes/footer.jsp" %>
