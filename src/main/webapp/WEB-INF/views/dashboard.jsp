<%@ include file="partials/head.jsp" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<body class="app-page">
<%@ include file="partials/sidebar.jsp" %>
<div class="app-main">
    <%@ include file="partials/topbar.jsp" %>
    <main class="page-content">
        <%@ include file="partials/flash.jsp" %>
        <section class="welcome-row">
            <div>
                <div class="eyebrow"><span></span> YOUR HOME AT A GLANCE</div>
                <h1>Good to see you, <c:out value="${currentUser.fullName}"/>.</h1>
                <p>Here's what's happening around your home today.</p>
            </div>
            <a class="btn-primary" href="${pageContext.request.contextPath}/inventory#add-item">＋ Add an item</a>
        </section>

        <section class="stats-grid">
            <article class="stat-card">
                <div class="stat-top"><span class="stat-label">Total items</span><span class="stat-icon icon-lilac">▤</span></div>
                <div class="stat-number"><c:out value="${overview.totalItems}"/></div>
                <div class="stat-foot"><span class="status-dot green-dot"></span> Across <c:out value="${overview.totalCategories}"/> categories</div>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span class="stat-label">Inventory value</span><span class="stat-icon icon-sand">₹</span></div>
                <div class="stat-number"><span class="currency-symbol">₹</span><fmt:formatNumber value="${overview.totalValue}" minFractionDigits="2" maxFractionDigits="2"/></div>
                <div class="stat-foot">Based on your purchase prices</div>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span class="stat-label">Running low</span><span class="stat-icon icon-coral">⌁</span></div>
                <div class="stat-number"><c:out value="${overview.lowStock}"/></div>
                <div class="stat-foot"><c:choose><c:when test="${overview.lowStock gt 0}"><span class="attention-text">A little restock may be due</span></c:when><c:otherwise>Everything is well stocked</c:otherwise></c:choose></div>
            </article>
            <article class="stat-card">
                <div class="stat-top"><span class="stat-label">Past expiry</span><span class="stat-icon icon-sage">◷</span></div>
                <div class="stat-number"><c:out value="${overview.expiredItems}"/></div>
                <div class="stat-foot"><c:choose><c:when test="${overview.expiredItems gt 0}"><span class="attention-text">Items need your attention</span></c:when><c:otherwise>Nothing past its date</c:otherwise></c:choose></div>
            </article>
        </section>

        <section class="dashboard-grid">
            <article class="panel chart-panel">
                <div class="panel-heading">
                    <div><h2>Your inventory value</h2><p>A category-by-category look at what you own.</p></div>
                    <a class="text-link" href="${pageContext.request.contextPath}/reports">Full report <span>→</span></a>
                </div>
                <div class="chart-wrap doughnut-wrap"><canvas id="categoryChart" aria-label="Inventory value by category"></canvas>
                    <div id="categoryChartData" class="chart-data" aria-hidden="true">
                        <c:forEach var="row" items="${categories}"><span data-label="<c:out value='${row.name}'/>" data-value="<c:out value='${row.value}'/>"></span></c:forEach>
                    </div>
                </div>
                <div class="chart-legend" id="categoryLegend"></div>
                <c:if test="${empty categories or overview.totalItems eq 0}"><div class="chart-empty">Add your first item to see a category breakdown.</div></c:if>
            </article>
            <article class="panel chart-panel">
                <div class="panel-heading">
                    <div><h2>Monthly purchases</h2><p>Purchase value over the last six months.</p></div>
                    <span class="period-pill">6 months</span>
                </div>
                <div class="chart-wrap bar-chart-wrap"><canvas id="monthlyChart" aria-label="Monthly inventory purchases"></canvas>
                    <div id="monthlyChartData" class="chart-data" aria-hidden="true">
                        <c:forEach var="row" items="${monthly}"><span data-label="<c:out value='${row.month}'/>" data-value="<c:out value='${row.value}'/>"></span></c:forEach>
                    </div>
                </div>
                <c:if test="${empty monthly}"><div class="chart-empty">Add purchase dates to see your monthly activity.</div></c:if>
            </article>
        </section>

        <section class="dashboard-grid lower-grid">
            <article class="panel">
                <div class="panel-heading">
                    <div><h2>Recently added</h2><p>The latest additions to your home.</p></div>
                    <a class="text-link" href="${pageContext.request.contextPath}/inventory">View inventory <span>→</span></a>
                </div>
                <c:choose><c:when test="${not empty recentItems}">
                    <div class="table-responsive"><table class="data-table">
                        <thead><tr><th>ITEM</th><th>CATEGORY</th><th>QTY</th><th>PRICE</th></tr></thead>
                        <tbody><c:forEach var="item" items="${recentItems}">
                            <tr><td><strong class="item-title"><c:out value="${item.name}"/></strong><small><c:out value="${item.date}"/></small></td>
                                <td><span class="category-pill"><c:out value="${item.category}"/></span></td><td><c:out value="${item.quantity}"/></td>
                                <td class="price-cell">₹<fmt:formatNumber value="${item.price}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
                        </c:forEach></tbody>
                    </table></div>
                </c:when><c:otherwise><div class="empty-state compact-empty"><div class="empty-illustration">⌂</div><strong>Your inventory starts here.</strong><p>Add the things that make your house a home.</p><a class="text-link" href="${pageContext.request.contextPath}/inventory#add-item">Add your first item →</a></div></c:otherwise></c:choose>
            </article>
            <article class="panel alerts-panel">
                <div class="panel-heading">
                    <div><h2>A little heads-up <c:if test="${unreadCount gt 0}"><span class="count-pill"><c:out value="${unreadCount}"/></span></c:if></h2><p>Helpful reminders for your home.</p></div>
                    <c:if test="${unreadCount gt 0}"><form method="post" action="${pageContext.request.contextPath}/dashboard"><input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"><button class="quiet-button" type="submit">Mark all read</button></form></c:if>
                </div>
                <c:choose><c:when test="${not empty notifications}">
                    <div class="alert-list"><c:forEach var="notice" items="${notifications}">
                        <div class="alert-row ${notice.read ? 'is-read' : ''}">
                            <span class="alert-indicator ${notice.type eq 'LOW_STOCK' ? 'indicator-coral' : notice.type eq 'EXPIRY' ? 'indicator-amber' : 'indicator-sage'}"></span>
                            <div>                            <strong><c:out value="${notice.type eq 'LOW_STOCK' ? 'Running low' : notice.type eq 'EXPIRY' ? 'Expiry reminder' : notice.type eq 'DUPLICATE' ? 'Possible duplicate' : 'Warranty reminder'}"/></strong>
                                <p><c:out value="${notice.message}"/></p></div>
                        </div>
                    </c:forEach></div>
                </c:when><c:otherwise><div class="all-good"><span>✦</span><strong>All is well.</strong><p>We'll let you know when something needs a little attention.</p></div></c:otherwise></c:choose>
            </article>
        </section>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/charts.js"></script>
</body>
</html>
