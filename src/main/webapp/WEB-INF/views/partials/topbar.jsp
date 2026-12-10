<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<header class="topbar">
    <button class="mobile-menu" type="button" aria-label="Open menu" onclick="document.body.classList.toggle('sidebar-open')">☰</button>
    <div class="breadcrumb-label">Your home <span>/</span> <c:out value="${pageTitle}"/></div>
    <div class="topbar-right">
        <span class="today-label" id="todayLabel"></span>
        <div class="topbar-avatar"><c:out value="${fn:substring(currentUser.fullName, 0, 1)}"/></div>
    </div>
</header>
