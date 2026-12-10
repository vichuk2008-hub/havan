<%@ include file="partials/head.jsp" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<body class="app-page">
<%@ include file="partials/sidebar.jsp" %>
<div class="app-main">
    <%@ include file="partials/topbar.jsp" %>
    <main class="page-content">
        <%@ include file="partials/flash.jsp" %>
        <section class="page-heading-row">
            <div><div class="eyebrow"><span></span> MAKE IT YOURS</div><h1>Your categories</h1><p>A place for everything, just the way you like it.</p></div>
        </section>
        <section class="category-layout">
            <article class="panel category-list-panel">
                <div class="panel-heading"><div><h2>All categories</h2><p>Each category is just for your home.</p></div><span class="period-pill"><c:out value="${fn:length(categories)}"/> categories</span></div>
                <div class="category-grid"><c:forEach var="category" items="${categories}" varStatus="loop">
                    <div class="category-card">
                        <div class="category-card-icon category-tone-${loop.index mod 5}"><c:choose><c:when test="${loop.index mod 5 eq 0}">⌂</c:when><c:when test="${loop.index mod 5 eq 1}">✦</c:when><c:when test="${loop.index mod 5 eq 2}">▤</c:when><c:when test="${loop.index mod 5 eq 3}">◷</c:when><c:otherwise>♡</c:otherwise></c:choose></div>
                        <div class="category-card-text"><strong><c:out value="${category.name}"/></strong><span><c:out value="${category.itemCount}"/> <c:choose><c:when test="${category.itemCount eq 1}">item</c:when><c:otherwise>items</c:otherwise></c:choose></span></div>
                        <a class="category-arrow" href="${pageContext.request.contextPath}/inventory?category=${category.id}" aria-label="View <c:out value='${category.name}'/> items">→</a>
                    </div>
                </c:forEach></div>
            </article>
            <aside class="panel create-category-panel">
                <div class="eyebrow"><span></span> A NEW LITTLE CORNER</div>
                <h2>Add a category</h2>
                <p>Make a space for something you have around the house.</p>
                <form method="post" action="${pageContext.request.contextPath}/categories" class="auth-form">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <label for="categoryName">Category name</label>
                    <input id="categoryName" name="name" maxlength="80" placeholder="e.g. Gardening" required>
                    <button class="btn-primary full-width" type="submit">Create category <span>→</span></button>
                </form>
                <div class="category-tip"><span>✦</span><p>Your categories are private to your account. Start with a few and add more whenever you need.</p></div>
            </aside>
        </section>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
