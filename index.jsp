<%@ include file="includes/header.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="com.lostfound.model.LostItem" %>
<%@ page import="com.lostfound.model.FoundItem" %>
<%
    List<LostItem> recentLost = (List<LostItem>) request.getAttribute("recentLost");
    List<FoundItem> recentFound = (List<FoundItem>) request.getAttribute("recentFound");
    String error = request.getAttribute("error") != null ? (String) request.getAttribute("error") : request.getParameter("error");
    String message = request.getParameter("message");
%>

<% if (error != null) { %>
    <div class="alert alert-error"><%= ValidationUtil.escapeHtml(error) %></div>
<% } %>
<% if (message != null) { %>
    <div class="alert alert-success"><%= ValidationUtil.escapeHtml(message) %></div>
<% } %>

<section class="hero">
    <h1>Campus Lost and Found Registry</h1>
    <p>
        Misplaced something on campus or found a fellow student's belonging?
        Report lost or found items, search recent listings, and verify ownership claims securely.
    </p>
    <div class="hero-actions">
        <a href="<%= ctx %>/report-lost" class="btn btn-white">Report Lost Item</a>
        <a href="<%= ctx %>/report-found" class="btn btn-white">Report Found Item</a>
        <a href="<%= ctx %>/lost-items" class="btn btn-outline-white">Browse Lost Items</a>
        <a href="<%= ctx %>/found-items" class="btn btn-outline-white">Browse Found Items</a>
    </div>
    <form class="hero-search" onsubmit="window.location.href='<%= ctx %>/' + document.getElementById('searchTarget').value + '?q=' + encodeURIComponent(document.getElementById('heroQuery').value); return false;">
        <select id="searchTarget" style="padding:12px; border:none; border-radius:8px; font-size:0.95rem;">
            <option value="found-items">Found Items</option>
            <option value="lost-items">Lost Items</option>
        </select>
        <input type="text" id="heroQuery" placeholder="Search by item name (e.g., Calculator, ID Card, Bottle)...">
        <button type="submit" class="btn btn-white">Search</button>
    </form>
</section>

<section>
    <div class="section-header">
        <h2>Recently Reported Lost Items</h2>
        <a href="<%= ctx %>/lost-items" class="btn btn-outline btn-sm">View All Lost Items</a>
    </div>
    <% if (recentLost == null || recentLost.isEmpty()) { %>
        <div class="card" style="padding:24px; text-align:center; margin-bottom:32px;">
            <p style="color:var(--text-muted);">No lost items reported yet.</p>
        </div>
    <% } else { %>
        <div class="grid">
            <% for (LostItem item : recentLost) { %>
            <div class="card">
                <% if (item.getImagePath() != null && !item.getImagePath().isEmpty()) { %>
                    <img src="<%= ctx %>/<%= ValidationUtil.escapeHtml(item.getImagePath()) %>" alt="<%= ValidationUtil.escapeHtml(item.getItemName()) %>" class="card-img">
                <% } else { %>
                    <div class="card-img-placeholder">No Image Provided</div>
                <% } %>
                <div class="card-body">
                    <div>
                        <span class="badge badge-lost"><%= ValidationUtil.escapeHtml(item.getStatus()) %></span>
                        <span class="badge" style="background:#f1f5f9; color:var(--text-muted);"><%= ValidationUtil.escapeHtml(item.getCategory()) %></span>
                    </div>
                    <div class="card-title"><%= ValidationUtil.escapeHtml(item.getItemName()) %></div>
                    <div class="card-meta">
                        <strong>Location:</strong> <%= (item.getLocationLost() != null && !item.getLocationLost().isEmpty()) ? ValidationUtil.escapeHtml(item.getLocationLost()) : "Not specified" %><br>
                        <strong>Date:</strong> <%= item.getDateLost() %>
                    </div>
                    <div class="card-actions">
                        <a href="<%= ctx %>/lost-items/view?id=<%= item.getLostId() %>" class="btn btn-outline btn-sm">View Details</a>
                    </div>
                </div>
            </div>
            <% } %>
        </div>
    <% } %>
</section>

<section>
    <div class="section-header">
        <h2>Recently Reported Found Items</h2>
        <a href="<%= ctx %>/found-items" class="btn btn-outline btn-sm">View All Found Items</a>
    </div>
    <% if (recentFound == null || recentFound.isEmpty()) { %>
        <div class="card" style="padding:24px; text-align:center; margin-bottom:32px;">
            <p style="color:var(--text-muted);">No found items reported yet.</p>
        </div>
    <% } else { %>
        <div class="grid">
            <% for (FoundItem item : recentFound) { %>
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
                        <strong>Date:</strong> <%= item.getDateFound() %>
                    </div>
                    <div class="card-actions">
                        <a href="<%= ctx %>/found-items/view?id=<%= item.getFoundId() %>" class="btn btn-outline btn-sm">View &amp; Claim</a>
                    </div>
                </div>
            </div>
            <% } %>
        </div>
    <% } %>
</section>

<section>
    <div class="section-header">
        <h2>How It Works</h2>
    </div>
    <div class="steps-grid">
        <div class="step-card">
            <div class="step-num">1</div>
            <h3 style="margin-bottom:6px;">Report an Item</h3>
            <p style="color:var(--text-muted); font-size:0.92rem;">Sign in with your student account and post details and a photo of any lost or found belonging.</p>
        </div>
        <div class="step-card">
            <div class="step-num">2</div>
            <h3 style="margin-bottom:6px;">Search &amp; Submit Claim</h3>
            <p style="color:var(--text-muted); font-size:0.92rem;">Filter listings by name, category, or campus location and submit an ownership claim on matching found items.</p>
        </div>
        <div class="step-card">
            <div class="step-num">3</div>
            <h3 style="margin-bottom:6px;">Verify &amp; Return</h3>
            <p style="color:var(--text-muted); font-size:0.92rem;">Campus administrators verify ownership details before approving claims and marking items as returned.</p>
        </div>
    </div>
</section>

<%@ include file="includes/footer.jsp" %>
