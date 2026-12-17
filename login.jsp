<%@ include file="includes/header.jsp" %>
<%
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>
<div class="form-card">
    <h1>Student Login</h1>
    <p class="form-subtitle">Sign in to manage your lost &amp; found reports or claim items.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>
    <% if (message != null) { %>
        <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
    <% } %>

    <form action="<%= ctx %>/login" method="post">
        <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("email")) %>">
        </div>
        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" required>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%;">Sign In</button>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:0.9rem;">
        New student? <a href="<%= ctx %>/register">Create an account</a> &middot;
        <a href="<%= ctx %>/admin/login">Admin Login</a>
    </p>
</div>
<%@ include file="includes/footer.jsp" %>
