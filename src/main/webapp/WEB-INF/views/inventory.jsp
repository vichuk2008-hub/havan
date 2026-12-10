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
            <div><div class="eyebrow"><span></span> THE THINGS YOU OWN</div><h1>Your inventory</h1><p>A thoughtful list of everything that makes your place yours.</p></div>
            <button class="btn-primary" type="button" data-bs-toggle="modal" data-bs-target="#itemModal" onclick="prepareNewItem()">＋ Add an item</button>
        </section>
        <section class="panel inventory-panel">
            <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/inventory">
                <div class="search-input"><span>⌕</span><input type="search" name="search" placeholder="Find something at home..." value="<c:out value='${search}'/>"></div>
                <select name="category" aria-label="Filter by category">
                    <option value="">All categories</option>
                    <c:forEach var="category" items="${categories}"><option value="${category.id}" ${selectedCategory eq category.id ? 'selected' : ''}><c:out value="${category.name}"/></option></c:forEach>
                </select>
                <select name="sort" aria-label="Sort inventory">
                    <option value="">Recently added</option>
                    <option value="price_asc" ${selectedSort eq 'price_asc' ? 'selected' : ''}>Price: low to high</option>
                    <option value="price_desc" ${selectedSort eq 'price_desc' ? 'selected' : ''}>Price: high to low</option>
                    <option value="quantity_asc" ${selectedSort eq 'quantity_asc' ? 'selected' : ''}>Quantity: low to high</option>
                    <option value="quantity_desc" ${selectedSort eq 'quantity_desc' ? 'selected' : ''}>Quantity: high to low</option>
                    <option value="date_desc" ${selectedSort eq 'date_desc' ? 'selected' : ''}>Purchase date: newest</option>
                    <option value="date_asc" ${selectedSort eq 'date_asc' ? 'selected' : ''}>Purchase date: oldest</option>
                </select>
                <button class="btn-outline" type="submit">Apply filters</button>
            </form>
            <c:choose><c:when test="${not empty items}">
                <div class="table-responsive"><table class="data-table inventory-table">
                    <thead><tr><th>ITEM</th><th>CATEGORY</th><th>LOCATION</th><th>QUANTITY</th><th>PRICE</th><th>EXPIRY</th><th></th></tr></thead>
                    <tbody><c:forEach var="item" items="${items}">
                        <tr>
                            <td><div class="table-item"><c:choose><c:when test="${not empty item.imageUrl}"><img src="<c:out value='${item.imageUrl}'/>" alt="" loading="lazy" referrerpolicy="no-referrer"></c:when><c:otherwise><span class="item-thumb">⌂</span></c:otherwise></c:choose>
                                <span><strong class="item-title"><c:out value="${item.name}"/></strong><small><c:out value="${item.brand}"/></small></span></div></td>
                            <td><span class="category-pill"><c:out value="${item.categoryName}"/></span></td>
                            <td class="muted-cell"><c:out value="${empty item.location ? '—' : item.location}"/></td>
                            <td><form method="post" action="${pageContext.request.contextPath}/inventory" class="stock-form">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden" name="action" value="stock"><input type="hidden" name="id" value="${item.id}">
                                <input class="quantity-input ${item.quantity le 2 ? 'quantity-low' : ''}" type="number" name="quantity" min="0" max="1000000" value="${item.quantity}" aria-label="Quantity for <c:out value='${item.name}'/>">
                                <button class="stock-save" type="submit" title="Save stock quantity" aria-label="Save quantity">↵</button>
                            </form></td>
                            <td class="price-cell">₹<fmt:formatNumber value="${item.purchasePrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="muted-cell"><c:out value="${empty item.expiryDate ? '—' : item.expiryDate}"/></td>
                            <td><div class="row-actions">
                                <button class="icon-button" type="button" title="Edit item" aria-label="Edit <c:out value='${item.name}'/>"
                                    data-bs-toggle="modal" data-bs-target="#itemModal" data-id="${item.id}" data-name="<c:out value='${item.name}'/>"
                                    data-category="${item.categoryId}" data-quantity="${item.quantity}" data-price="${item.purchasePrice}"
                                    data-purchase-date="${item.purchaseDate}" data-expiry-date="${item.expiryDate}" data-warranty-expiry="${item.warrantyExpiry}"
                                    data-brand="<c:out value='${item.brand}'/>" data-location="<c:out value='${item.location}'/>"
                                    data-description="<c:out value='${item.description}'/>" data-image-url="<c:out value='${item.imageUrl}'/>"
                                    onclick="prepareEditItem(this)">✎</button>
                                <form method="post" action="${pageContext.request.contextPath}/inventory" onsubmit="return confirm('Remove this item from your inventory?')">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${item.id}">
                                    <button class="icon-button danger-hover" type="submit" title="Delete item" aria-label="Delete <c:out value='${item.name}'/>">×</button>
                                </form>
                            </div></td>
                        </tr>
                    </c:forEach></tbody>
                </table></div>
                <div class="table-foot"><span>Showing <c:out value="${fn:length(items)}"/> <c:choose><c:when test="${fn:length(items) eq 1}">item</c:when><c:otherwise>items</c:otherwise></c:choose></span><a class="text-link" href="${pageContext.request.contextPath}/reports?export=csv">Download CSV <span>↓</span></a></div>
            </c:when><c:otherwise>
                <div class="empty-state"><div class="empty-illustration">⌂</div><strong><c:choose><c:when test="${not empty search or selectedCategory gt 0}">Nothing found just yet.</c:when><c:otherwise>Every home has a story.</c:otherwise></c:choose></strong>
                    <p><c:choose><c:when test="${not empty search or selectedCategory gt 0}">Try another search or clear your filters.</c:when><c:otherwise>Start yours by adding the things you love and use.</c:otherwise></c:choose></p>
                    <c:choose><c:when test="${not empty search or selectedCategory gt 0}"><a class="btn-outline" href="${pageContext.request.contextPath}/inventory">Clear filters</a></c:when><c:otherwise><button class="btn-primary" type="button" data-bs-toggle="modal" data-bs-target="#itemModal" onclick="prepareNewItem()">＋ Add your first item</button></c:otherwise></c:choose>
                </div>
            </c:otherwise></c:choose>
        </section>
    </main>
</div>

<div class="modal fade" id="itemModal" tabindex="-1" aria-labelledby="itemModalTitle" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable"><div class="modal-content">
        <div class="modal-header"><div><div class="eyebrow"><span></span> KEEP IT TOGETHER</div><h2 class="modal-title" id="itemModalTitle">Add something to your home</h2></div><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button></div>
        <form method="post" action="${pageContext.request.contextPath}/inventory" id="itemForm">
            <div class="modal-body">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden" name="action" id="itemAction" value="add"><input type="hidden" name="id" id="itemId">
                <div class="form-grid">
                    <div class="form-field span-two"><label for="itemName">Item name <span>*</span></label><input id="itemName" name="name" required maxlength="160" placeholder="e.g. Coffee maker"></div>
                    <div class="form-field"><label for="itemCategory">Category <span>*</span></label><select id="itemCategory" name="categoryId" required><option value="">Choose a category</option><c:forEach var="category" items="${categories}"><option value="${category.id}"><c:out value="${category.name}"/></option></c:forEach></select></div>
                    <div class="form-field"><label for="itemQuantity">Quantity <span>*</span></label><input id="itemQuantity" name="quantity" type="number" min="0" max="1000000" value="1" required></div>
                    <div class="form-field"><label for="itemPrice">Purchase price <span>*</span></label><div class="currency-input"><span>₹</span><input id="itemPrice" name="purchasePrice" type="number" min="0" max="9999999999.99" step="0.01" value="0.00" required></div></div>
                    <div class="form-field"><label for="itemBrand">Brand</label><input id="itemBrand" name="brand" maxlength="100" placeholder="Optional"></div>
                    <div class="form-field"><label for="itemLocation">Location</label><input id="itemLocation" name="location" maxlength="100" placeholder="e.g. Kitchen pantry"></div>
                    <div class="form-field"><label for="purchaseDate">Purchase date</label><input id="purchaseDate" name="purchaseDate" type="date"></div>
                    <div class="form-field"><label for="expiryDate">Expiry date</label><input id="expiryDate" name="expiryDate" type="date"></div>
                    <div class="form-field"><label for="warrantyExpiry">Warranty expiry</label><input id="warrantyExpiry" name="warrantyExpiry" type="date"></div>
                    <div class="form-field"><label for="imageUrl">Image URL</label><input id="imageUrl" name="imageUrl" type="url" maxlength="1000" placeholder="https://..."></div>
                    <div class="form-field span-two"><label for="itemDescription">A few details</label><textarea id="itemDescription" name="description" rows="3" maxlength="2000" placeholder="Anything you'd like to remember about this item..."></textarea></div>
                </div>
            </div>
            <div class="modal-footer"><button type="button" class="btn-outline" data-bs-dismiss="modal">Cancel</button><button type="submit" class="btn-primary" id="saveItemButton">Save item <span>→</span></button></div>
        </form>
    </div></div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
