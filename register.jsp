<%@ include file="includes/header.jsp" %>
<%
    String error = (String) request.getAttribute("error");
%>
<div class="form-card">
    <h1>Student Registration</h1>
    <p class="form-subtitle">Create an account to report lost/found belongings and submit claims.</p>

    <% if (error != null) { %>
        <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
    <% } %>

    <form action="<%= ctx %>/register" method="post" data-validate-password="true">
        <div class="form-group">
            <label for="fullName">Full Name</label>
            <input type="text" id="fullName" name="fullName" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("fullName")) %>">
        </div>
        <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email" required
                   value="<%= ValidationUtil.escapeHtml(request.getParameter("email")) %>">
        </div>
        <div class="form-row">
            <div class="form-group">
                <label for="phone">Phone Number</label>
                <input type="tel" id="phone" name="phone" required
                       placeholder="e.g., 9876543210"
                       value="<%= ValidationUtil.escapeHtml(request.getParameter("phone")) %>">
            </div>
            <div class="form-group">
                <label for="studentId">Student ID</label>
                <input type="text" id="studentId" name="studentId" required
                       value="<%= ValidationUtil.escapeHtml(request.getParameter("studentId")) %>">
            </div>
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
        <button type="submit" class="btn btn-primary" style="width:100%;">Create Account</button>
    </form>

    <p style="margin-top:16px; text-align:center; font-size:0.9rem;">
        Already have an account? <a href="<%= ctx %>/login">Sign in here</a>
    </p>
</div>
<%@ include file="includes/footer.jsp" %>
