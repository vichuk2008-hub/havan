<%@ include file="partials/head.jsp" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<body class="app-page">
<%@ include file="partials/sidebar.jsp" %>
<div class="app-main">
    <%@ include file="partials/topbar.jsp" %>
    <main class="page-content">
        <%@ include file="partials/flash.jsp" %>
        <section class="page-heading-row">
            <div><div class="eyebrow"><span></span> A CLEARER PICTURE</div><h1>Your home, in numbers.</h1><p>Understand what you own, what it is worth, and what needs attention.</p></div>
            <a class="btn-outline" href="${pageContext.request.contextPath}/reports?export=csv">↓ &nbsp; Export inventory</a>
        </section>
        <section class="stats-grid report-stats">
            <article class="stat-card"><div class="stat-top"><span class="stat-label">Total inventory value</span><span class="stat-icon icon-sand">₹</span></div><div class="stat-number"><span class="currency-symbol">₹</span><fmt:formatNumber value="${overview.totalValue}" minFractionDigits="2" maxFractionDigits="2"/></div><div class="stat-foot">Quantity multiplied by purchase price</div></article>
            <article class="stat-card"><div class="stat-top"><span class="stat-label">Items tracked</span><span class="stat-icon icon-lilac">▤</span></div><div class="stat-number"><c:out value="${overview.totalItems}"/></div><div class="stat-foot">Across <c:out value="${overview.totalCategories}"/> categories</div></article>
            <article class="stat-card"><div class="stat-top"><span class="stat-label">Running low</span><span class="stat-icon icon-coral">⌁</span></div><div class="stat-number"><c:out value="${overview.lowStock}"/></div><div class="stat-foot">Items with 2 or fewer remaining</div></article>
        </section>
        <section class="dashboard-grid report-chart-grid">
            <article class="panel chart-panel">
                <div class="panel-heading"><div><h2>Value by category</h2><p>How your inventory value is distributed.</p></div></div>
                <div class="chart-wrap report-doughnut"><canvas id="categoryChart" aria-label="Value by category"></canvas>
                    <div id="categoryChartData" class="chart-data" aria-hidden="true"><c:forEach var="row" items="${categories}"><span data-label="<c:out value='${row.name}'/>" data-value="<c:out value='${row.value}'/>"></span></c:forEach></div>
                </div><div class="chart-legend" id="categoryLegend"></div>
                <c:if test="${empty categories or overview.totalItems eq 0}"><div class="chart-empty">Add inventory to see category totals.</div></c:if>
            </article>
            <article class="panel chart-panel">
                <div class="panel-heading"><div><h2>Purchases by month</h2><p>Purchase totals from your inventory history.</p></div></div>
                <div class="chart-wrap report-bar-chart"><canvas id="monthlyChart" aria-label="Purchases by month"></canvas>
                    <div id="monthlyChartData" class="chart-data" aria-hidden="true"><c:forEach var="row" items="${monthly}"><span data-label="<c:out value='${row.month}'/>" data-value="<c:out value='${row.value}'/>"></span></c:forEach></div>
                </div><c:if test="${empty monthly}"><div class="chart-empty">Record purchase dates to see monthly trends.</div></c:if>
            </article>
        </section>
        <section class="dashboard-grid report-lower-grid">
            <article class="panel">
                <div class="panel-heading"><div><h2>Category breakdown</h2><p>Count and purchase value by category.</p></div></div>
                <div class="table-responsive"><table class="data-table"><thead><tr><th>CATEGORY</th><th>ITEMS</th><th>INVENTORY VALUE</th></tr></thead><tbody>
                    <c:forEach var="category" items="${categories}"><tr><td><span class="category-pill"><c:out value="${category.name}"/></span></td><td><c:out value="${category.count}"/></td><td class="price-cell">₹<fmt:formatNumber value="${category.value}" minFractionDigits="2" maxFractionDigits="2"/></td></tr></c:forEach>
                    <c:if test="${empty categories}"><tr><td colspan="3" class="muted-cell">No categories to report yet.</td></tr></c:if>
                </tbody></table></div>
            </article>
            <article class="panel">
                <div class="panel-heading"><div><h2>Needs a restock</h2><p>Items with two or fewer remaining.</p></div><a class="text-link" href="${pageContext.request.contextPath}/inventory">Inventory <span>→</span></a></div>
                <c:choose><c:when test="${not empty lowStock}"><div class="restock-list"><c:forEach var="item" items="${lowStock}">
                    <div class="restock-row"><span class="restock-icon">⌁</span><div class="restock-name"><strong><c:out value="${item.name}"/></strong><small><c:out value="${item.category}"/> · <c:out value="${empty item.location ? 'Location not set' : item.location}"/></small></div><span class="stock-badge"><c:out value="${item.quantity}"/> left</span></div>
                </c:forEach></div></c:when><c:otherwise><div class="all-good"><span>✦</span><strong>Nothing to restock.</strong><p>Your shelves are looking good.</p></div></c:otherwise></c:choose>
            </article>
        </section>
        <section class="panel monthly-table-panel">
            <div class="panel-heading"><div><h2>Monthly purchase report</h2><p>Recorded purchases grouped by month.</p></div></div>
            <div class="table-responsive"><table class="data-table"><thead><tr><th>MONTH</th><th>ITEMS ADDED</th><th>ESTIMATED VALUE</th></tr></thead><tbody>
                <c:forEach var="row" items="${monthly}"><tr><td><strong class="item-title"><c:out value="${row.month}"/></strong></td><td><c:out value="${row.count}"/></td><td class="price-cell">₹<fmt:formatNumber value="${row.value}" minFractionDigits="2" maxFractionDigits="2"/></td></tr></c:forEach>
                <c:if test="${empty monthly}"><tr><td colspan="3" class="muted-cell">No dated purchases to report yet.</td></tr></c:if>
            </tbody></table></div>
        </section>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/charts.js"></script>
</body>
</html>
