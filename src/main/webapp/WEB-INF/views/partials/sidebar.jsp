<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<aside class="sidebar">
    <a class="brand" href="${pageContext.request.contextPath}/dashboard">
        <span class="brand-mark">H</span><span>haven<span class="brand-light">.</span></span>
    </a>
    <div class="workspace-label">WORKSPACE</div>
    <nav class="side-nav">
        <a class="nav-link ${activePage == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/dashboard"><span class="nav-icon">⌂</span> Overview</a>
        <a class="nav-link ${activePage == 'inventory' ? 'active' : ''}" href="${pageContext.request.contextPath}/inventory"><span class="nav-icon">▤</span> Inventory</a>
        <a class="nav-link ${activePage == 'categories' ? 'active' : ''}" href="${pageContext.request.contextPath}/categories"><span class="nav-icon">▦</span> Categories</a>
        <a class="nav-link ${activePage == 'reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/reports"><span class="nav-icon">◷</span> Reports</a>
    </nav>
    <div class="sidebar-bottom">
        <div class="sidebar-note">
            <div class="note-icon">✦</div>
            <strong>A little more in order.</strong>
            <span>Your home, thoughtfully organized.</span>
        </div>
        <div class="profile-row">
            <div class="avatar"><c:out value="${fn:substring(currentUser.fullName, 0, 1)}"/></div>
            <div class="profile-info"><strong><c:out value="${currentUser.fullName}"/></strong><span>Personal home</span></div>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="logout-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="icon-button" title="Sign out" aria-label="Sign out" type="submit">↗</button>
            </form>
        </div>
    </div>
</aside>
