(function () {
    "use strict";

    var STORAGE_KEY = "haven-home-inventory-en-in-v2";
    var LEGACY_STORAGE_KEY = "haven-home-inventory-v1";
    var LOCALE = "en-IN";
    var TIME_ZONE = "Asia/Kolkata";
    var CATEGORIES = [
        { name: "Electronics", icon: "i-chart", tone: 2 },
        { name: "Furniture", icon: "i-sofa", tone: 0 },
        { name: "Kitchen", icon: "i-pot", tone: 1 },
        { name: "Appliances", icon: "i-fridge", tone: 3 },
        { name: "Clothing", icon: "i-shirt", tone: 4 },
        { name: "Other household items", icon: "i-other", tone: 0 }
    ];
    var COLORS = ["#6e9477", "#d0a76e", "#8e91b0", "#ca7e6d", "#75a69a", "#a9b981"];
    var currency = new Intl.NumberFormat(LOCALE, { style: "currency", currency: "INR", minimumFractionDigits: 2, maximumFractionDigits: 2 });
    var shortCurrency = new Intl.NumberFormat(LOCALE, { style: "currency", currency: "INR", maximumFractionDigits: 0 });
    var now = new Date();
    var state;
    var pageContent = document.getElementById("page-content");
    var editDialog = document.getElementById("edit-dialog");
    var redrawCharts = [];

    function dateOffset(days) {
        var parts = new Intl.DateTimeFormat(LOCALE, {
            timeZone: TIME_ZONE, year: "numeric", month: "2-digit", day: "2-digit"
        }).formatToParts(new Date()).reduce(function (result, part) {
            result[part.type] = part.value;
            return result;
        }, {});
        var date = new Date(Date.UTC(Number(parts.year), Number(parts.month) - 1, Number(parts.day) + days, 12));
        return date.toISOString().slice(0, 10);
    }

    function makeSeed() {
        return {
            version: 2,
            items: [
                { id: "seed-1", name: "Mixer Grinder", category: "Appliances", quantity: 1, price: 4999, date: dateOffset(-2), location: "Kitchen · Chennai, Tamil Nadu", description: "750 W mixer grinder with three stainless-steel jars", image: "" },
                { id: "seed-2", name: "Pressure Cooker", category: "Kitchen", quantity: 2, price: 2499, date: dateOffset(-4), location: "Kitchen · Bengaluru, Karnataka", description: "5-litre hard-anodised pressure cooker", image: "" },
                { id: "seed-3", name: "Refrigerator", category: "Appliances", quantity: 1, price: 32990, date: dateOffset(-8), location: "Kitchen · Coimbatore, Tamil Nadu", description: "Double-door frost-free refrigerator", image: "" },
                { id: "seed-4", name: "Washing Machine", category: "Appliances", quantity: 1, price: 24990, date: dateOffset(-13), location: "Utility area · Bengaluru, Karnataka", description: "Front-load washing machine", image: "" },
                { id: "seed-5", name: "Television", category: "Electronics", quantity: 3, price: 28990, date: dateOffset(-18), location: "Living room · Chennai, Tamil Nadu", description: "55-inch 4K smart television", image: "" },
                { id: "seed-6", name: "Ceiling Fan", category: "Appliances", quantity: 4, price: 3499, date: dateOffset(-22), location: "Bedroom · Coimbatore, Tamil Nadu", description: "Energy-efficient 1200 mm ceiling fan", image: "" },
                { id: "seed-7", name: "Dining Table", category: "Furniture", quantity: 1, price: 18500, date: dateOffset(-31), location: "Dining room · Hyderabad, Telangana", description: "Six-seater solid wood dining table", image: "" },
                { id: "seed-8", name: "Water Purifier", category: "Appliances", quantity: 1, price: 14990, date: dateOffset(-38), location: "Kitchen · Mumbai, Maharashtra", description: "RO and UV water purifier", image: "" },
                { id: "seed-9", name: "Laptop", category: "Electronics", quantity: 1, price: 67990, date: dateOffset(-47), location: "Study · Bengaluru, Karnataka", description: "14-inch laptop for work and home", image: "" },
                { id: "seed-10", name: "Induction Stove", category: "Kitchen", quantity: 3, price: 3299, date: dateOffset(-54), location: "Kitchen · Mumbai, Maharashtra", description: "Portable induction cooktop", image: "" },
                { id: "seed-11", name: "Cotton Bedsheet Set", category: "Other household items", quantity: 3, price: 1899, date: dateOffset(-68), location: "Bedroom · Chennai, Tamil Nadu", description: "King-size cotton bedsheet with pillow covers", image: "" },
                { id: "seed-12", name: "Smartphone", category: "Electronics", quantity: 1, price: 19990, date: dateOffset(-79), location: "Study · Hyderabad, Telangana", description: "Android smartphone with 128 GB storage", image: "" },
                { id: "seed-13", name: "Air Conditioner", category: "Appliances", quantity: 3, price: 38500, date: dateOffset(-97), location: "Bedroom · Mumbai, Maharashtra", description: "1.5-ton inverter split air conditioner", image: "" },
                { id: "seed-14", name: "Dining Chairs", category: "Furniture", quantity: 4, price: 3999, date: dateOffset(-116), location: "Dining room · Coimbatore, Tamil Nadu", description: "Solid wood dining chairs", image: "" },
                { id: "seed-15", name: "Stainless Steel Cookware Set", category: "Kitchen", quantity: 4, price: 5499, date: dateOffset(-139), location: "Kitchen · Hyderabad, Telangana", description: "Multi-piece stainless-steel cookware set", image: "" },
                { id: "seed-16", name: "Cotton Saree", category: "Clothing", quantity: 3, price: 4500, date: dateOffset(-162), location: "Wardrobe · Chennai, Tamil Nadu", description: "Handloom cotton saree", image: "" }
            ],
            settings: { name: "Vichu", email: "", theme: "light", lowStockThreshold: 2 }
        };
    }

    function loadState() {
        try {
            var raw = localStorage.getItem(STORAGE_KEY);
            if (!raw) {
                var legacyRaw = localStorage.getItem(LEGACY_STORAGE_KEY);
                if (!legacyRaw) return makeSeed();
                var legacy = JSON.parse(legacyRaw);
                if (!legacy || !Array.isArray(legacy.items) || !legacy.settings) {
                    throw new Error("Saved inventory has an unexpected format.");
                }
                var legacySeedPattern = /^seed-\d+$/;
                var containsSampleItems = legacy.items.some(function (item) {
                    return item && legacySeedPattern.test(String(item.id));
                });
                var customItems = legacy.items.filter(function (item) {
                    return item && typeof item.name === "string" && item.id && !legacySeedPattern.test(String(item.id));
                }).map(function (item) {
                    return Object.assign({}, item, {
                        category: item.category === "Other" ? "Other household items" : item.category
                    });
                });
                var defaults = makeSeed();
                var migrated = {
                    version: 2,
                    items: (containsSampleItems ? defaults.items : []).concat(customItems),
                    settings: Object.assign(defaults.settings, legacy.settings, {
                        name: "Vichu",
                        email: ""
                    })
                };
                try {
                    localStorage.setItem(STORAGE_KEY, JSON.stringify(migrated));
                } catch (saveError) {
                    console.error("Could not save the localized Haven inventory migration.", saveError);
                    toast("Your saved items were loaded, but the updated copy could not be saved on this device.", true);
                }
                if (customItems.length) {
                    toast("Your custom items were kept. Review their saved prices in INR.");
                }
                return migrated;
            }
            var saved = JSON.parse(raw);
            if (!saved || !Array.isArray(saved.items) || !saved.settings) throw new Error("Saved inventory has an unexpected format.");
            return {
                version: 2,
                items: saved.items.filter(function (item) { return item && typeof item.name === "string" && item.id; }),
                settings: Object.assign(makeSeed().settings, saved.settings)
            };
        } catch (error) {
            console.error("Could not load the saved Haven inventory.", error);
            toast("Saved inventory could not be read. Your sample inventory is shown instead.", true);
            return makeSeed();
        }
    }

    function saveState() {
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
            return true;
        } catch (error) {
            console.error("Could not save the Haven inventory.", error);
            toast("Changes could not be saved on this device. Try removing a large image.", true);
            return false;
        }
    }

    function escapeHtml(value) {
        return String(value == null ? "" : value).replace(/[&<>"']/g, function (char) {
            return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[char];
        });
    }

    function icon(name, extraClass) {
        return '<svg' + (extraClass ? ' class="' + extraClass + '"' : '') + ' aria-hidden="true"><use href="#' + name + '"></use></svg>';
    }

    function formatMoney(value) {
        return currency.format(Number(value) || 0);
    }

    function formatShortMoney(value) {
        return shortCurrency.format(Number(value) || 0);
    }

    function formatDate(value) {
        if (!value) return "No date";
        var parsed = new Date(value + "T12:00:00Z");
        if (Number.isNaN(parsed.getTime())) return "No date";
        return new Intl.DateTimeFormat(LOCALE, {
            day: "2-digit", month: "2-digit", year: "numeric", timeZone: TIME_ZONE
        }).format(parsed);
    }

    function itemTotal(item) {
        return (Number(item.price) || 0) * (Number(item.quantity) || 0);
    }

    function totalValue(items) {
        return items.reduce(function (total, item) { return total + itemTotal(item); }, 0);
    }

    function itemThumb(item, extraClass) {
        var category = CATEGORIES.find(function (entry) { return entry.name === item.category; }) || CATEGORIES[5];
        return '<span class="product-thumb ' + (extraClass || "") + '">' +
            (item.image ? '<img src="' + escapeHtml(item.image) + '" alt="">' : icon(category.icon)) + '</span>';
    }

    function statCard(label, value, note, iconName, tone) {
        return '<article class="stat-card"><div class="stat-top"><span class="stat-label">' + label +
            '</span><span class="stat-icon ' + (tone || "") + '">' + icon(iconName) + '</span></div>' +
            '<div class="stat-value">' + value + '</div><div class="stat-foot">' + note + '</div></article>';
    }

    function heading(eyebrow, title, description, action) {
        return '<section class="page-heading-row"><div><div class="eyebrow">' + eyebrow + '</div><h1>' + title +
            '</h1><p>' + description + '</p></div>' + (action || "") + '</section>';
    }

    function recentRows(items, limit) {
        return items.slice().sort(function (a, b) { return b.date.localeCompare(a.date); }).slice(0, limit).map(function (item) {
            return '<tr><td><div class="item-cell">' + itemThumb(item) + '<span class="item-cell-copy"><strong>' + escapeHtml(item.name) +
                '</strong><small>' + formatDate(item.date) + '</small></span></div></td><td><span class="category-tag">' +
                escapeHtml(item.category) + '</span></td><td>' + Number(item.quantity) + '</td><td class="price-cell">' +
                formatMoney(item.price) + '</td></tr>';
        }).join("");
    }

    function drawDonut(canvas, entries, centerLabel, centerSubtext) {
        if (!canvas) return;
        var ctx = canvas.getContext("2d");
        if (!ctx) return;
        var rect = canvas.getBoundingClientRect();
        var ratio = window.devicePixelRatio || 1;
        var width = Math.max(100, rect.width);
        var height = Math.max(100, rect.height);
        canvas.width = width * ratio;
        canvas.height = height * ratio;
        ctx.scale(ratio, ratio);
        var total = entries.reduce(function (sum, entry) { return sum + entry.value; }, 0);
        var radius = Math.min(width, height) * .39;
        var line = Math.max(15, radius * .25);
        var x = width / 2;
        var y = height / 2;
        ctx.lineWidth = line;
        ctx.lineCap = "butt";
        if (!total) {
            ctx.beginPath();
            ctx.strokeStyle = "#edf1ed";
            ctx.arc(x, y, radius, 0, Math.PI * 2);
            ctx.stroke();
            return;
        }
        var start = -Math.PI / 2;
        entries.forEach(function (entry, index) {
            if (entry.value <= 0) return;
            var angle = (entry.value / total) * Math.PI * 2;
            ctx.beginPath();
            ctx.strokeStyle = COLORS[index % COLORS.length];
            ctx.arc(x, y, radius, start + .025, start + angle - .025);
            ctx.stroke();
            start += angle;
        });
        var center = canvas.parentElement.querySelector(".chart-center");
        if (center) center.innerHTML = "<strong>" + escapeHtml(centerLabel || formatShortMoney(total)) + "</strong><span>" + escapeHtml(centerSubtext || "total value") + "</span>";
    }

    function drawBars(canvas, values, mode) {
        if (!canvas) return;
        var ctx = canvas.getContext("2d");
        if (!ctx) return;
        var rect = canvas.getBoundingClientRect();
        var ratio = window.devicePixelRatio || 1;
        var width = Math.max(180, rect.width);
        var height = Math.max(120, rect.height);
        canvas.width = width * ratio;
        canvas.height = height * ratio;
        ctx.scale(ratio, ratio);
        ctx.clearRect(0, 0, width, height);
        var pad = { top: 13, right: 8, bottom: 28, left: 37 };
        var plotW = width - pad.left - pad.right;
        var plotH = height - pad.top - pad.bottom;
        var max = Math.max(1, Math.ceil(Math.max.apply(null, values.map(function (entry) { return entry.value; }).concat([1])) * 1.16));
        ctx.font = "10px Segoe UI, sans-serif";
        ctx.textBaseline = "middle";
        for (var tick = 0; tick <= 3; tick += 1) {
            var value = max * tick / 3;
            var y = pad.top + plotH - (tick / 3) * plotH;
            ctx.strokeStyle = "#edf1ed";
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(pad.left, y);
            ctx.lineTo(width - pad.right, y);
            ctx.stroke();
            ctx.fillStyle = "#9aa49c";
            ctx.textAlign = "right";
            ctx.fillText(mode === "money" ? formatShortMoney(value) : Math.round(value).toString(), pad.left - 7, y);
        }
        var slot = plotW / Math.max(values.length, 1);
        var barW = Math.min(34, slot * .48);
        values.forEach(function (entry, index) {
            var barH = (entry.value / max) * plotH;
            var x = pad.left + slot * index + (slot - barW) / 2;
            var y = pad.top + plotH - barH;
            ctx.fillStyle = COLORS[index % COLORS.length];
            ctx.beginPath();
            if (ctx.roundRect) ctx.roundRect(x, y, barW, Math.max(2, barH), [5, 5, 2, 2]);
            else ctx.rect(x, y, barW, Math.max(2, barH));
            ctx.fill();
            ctx.fillStyle = "#8c978e";
            ctx.textAlign = "center";
            ctx.fillText(entry.label, x + barW / 2, height - 11);
        });
    }

    function categoryTotals(items) {
        return CATEGORIES.map(function (category, index) {
            return {
                name: category.name,
                count: items.filter(function (item) { return item.category === category.name; }).length,
                value: items.filter(function (item) { return item.category === category.name; }).reduce(function (sum, item) { return sum + itemTotal(item); }, 0),
                color: COLORS[index]
            };
        });
    }

    function monthlyTotals(items, mode) {
        var entries = [];
        var current = new Intl.DateTimeFormat(LOCALE, {
            timeZone: TIME_ZONE, year: "numeric", month: "2-digit"
        }).formatToParts(now).reduce(function (result, part) {
            result[part.type] = part.value;
            return result;
        }, {});
        for (var offset = 5; offset >= 0; offset -= 1) {
            var date = new Date(Date.UTC(Number(current.year), Number(current.month) - 1 - offset, 15, 12));
            var year = date.getUTCFullYear();
            var month = date.getUTCMonth();
            var rows = items.filter(function (item) {
                var purchased = new Date(item.date + "T12:00:00Z");
                return purchased.getUTCFullYear() === year && purchased.getUTCMonth() === month;
            });
            entries.push({
                label: new Intl.DateTimeFormat(LOCALE, { month: "short", timeZone: TIME_ZONE }).format(date),
                value: rows.reduce(function (sum, item) { return sum + (mode === "money" ? itemTotal(item) : 1); }, 0)
            });
        }
        return entries;
    }

    function chartLegend(entries, byValue) {
        var rows = entries.filter(function (entry) { return entry.count > 0 || entry.value > 0; });
        if (!rows.length) return '<div class="chart-empty">Add items to see category details.</div>';
        rows.sort(function (a, b) { return b.value - a.value; });
        return '<div class="chart-legend">' + rows.slice(0, 6).map(function (entry) {
            var originalIndex = CATEGORIES.findIndex(function (category) { return category.name === entry.name; });
            return '<div class="legend-row"><span class="legend-swatch" style="background:' + COLORS[originalIndex % COLORS.length] +
                '"></span><span class="legend-name">' + escapeHtml(entry.name) + '</span><strong class="legend-value">' +
                (byValue ? formatShortMoney(entry.value) : entry.count + (entry.count === 1 ? " item" : " items")) + '</strong></div>';
        }).join("") + '</div>';
    }

    function renderDashboard() {
        var items = state.items;
        var categories = categoryTotals(items);
        var low = items.filter(function (item) { return Number(item.quantity) <= Number(state.settings.lowStockThreshold); });
        var recent = items.slice().sort(function (a, b) { return b.date.localeCompare(a.date); }).slice(0, 5);
        var headingHtml = '<section class="welcome-heading"><div><div class="eyebrow">YOUR HOME AT A GLANCE</div><h1>Good to see you, ' +
            escapeHtml((state.settings.name || "there").split(" ")[0]) + '.</h1><p class="welcome-copy">Here’s what’s happening around your home today.</p></div>' +
            '<span class="welcome-date">' + new Intl.DateTimeFormat(LOCALE, {
                weekday: "long", day: "2-digit", month: "2-digit", year: "numeric", timeZone: TIME_ZONE
            }).format(now) + '</span></section>';
        pageContent.innerHTML = headingHtml +
            '<section class="stats-grid">' +
            statCard("Total items", items.length, '<span class="status-dot"></span> Across ' + CATEGORIES.length + ' categories', "i-box", "lilac") +
            statCard("Inventory value", formatMoney(totalValue(items)), "Based on your purchase prices", "i-spark", "sand") +
            statCard("Total categories", CATEGORIES.length, "Household categories available", "i-layers", "") +
            statCard("Running low", low.length, low.length ? '<span class="status-dot warn"></span> Restock may be due' : "Everything is well stocked", "i-bell", "coral") +
            '</section>' +
            '<section class="dashboard-grid">' +
            '<article class="panel chart-panel"><div class="panel-heading"><div><h2>Inventory by category</h2><p>A view of your home’s value distribution.</p></div><a class="text-button" href="#analytics">Details ' + icon("i-arrow") + '</a></div>' +
            '<div class="donut-content"><div class="chart-area"><canvas id="dash-donut" aria-label="Inventory value by category"></canvas><div class="chart-center"><strong></strong><span></span></div></div>' +
            chartLegend(categories, true) + '</div></article>' +
            '<article class="panel chart-panel"><div class="panel-heading"><div><h2>Monthly additions</h2><p>Items added to your home over six months.</p></div><span class="period-pill">Last 6 months</span></div>' +
            '<div class="chart-area monthly-chart-area"><canvas id="dash-monthly" aria-label="Items added each month"></canvas></div></article>' +
            '</section><section class="dashboard-grid lower-grid">' +
            '<article class="panel recent-panel"><div class="panel-heading"><div><h2>Recently added</h2><p>The latest additions to your home.</p></div><a class="text-button" href="#inventory">View inventory ' + icon("i-arrow") + '</a></div>' +
            (recent.length ? '<div class="table-wrap"><table class="data-table"><thead><tr><th>ITEM</th><th>CATEGORY</th><th>QTY</th><th>PRICE</th></tr></thead><tbody>' + recentRows(recent, 5) + '</tbody></table></div>' : emptyState("Your inventory starts here.", "Add the things that make your house a home.", true)) +
            '</article>' +
            '<article class="panel alerts-panel"><div class="panel-heading"><div><h2>Low-stock reminders</h2><p>Items that could use a restock.</p></div><span class="period-pill">' + low.length + ' alerts</span></div>' +
            (low.length ? '<div class="alert-list">' + low.slice(0, 5).map(function (item) {
                return '<div class="alert-row"><span class="alert-icon">' + icon("i-box") + '</span><span class="alert-copy"><strong>' + escapeHtml(item.name) +
                    '</strong><p>' + escapeHtml(item.category) + ' · ' + escapeHtml(item.location || "Location not set") + '</p></span><span class="alert-quantity">' +
                    Number(item.quantity) + ' left</span></div>';
            }).join("") + '</div>' : '<div class="all-good"><span class="note-spark">' + icon("i-spark") + '</span><strong>Nothing to restock.</strong><p>Your shelves are looking good.</p></div>') +
            '</article></section>';
        var donutData = categories.map(function (c) { return { name: c.name, value: c.value }; });
        var monthData = monthlyTotals(items, "count");
        redrawCharts = [function () { drawDonut(document.getElementById("dash-donut"), donutData); }, function () { drawBars(document.getElementById("dash-monthly"), monthData, "count"); }];
        drawCharts();
    }

    function emptyState(title, message, showAdd) {
        return '<div class="empty-state"><span class="empty-graphic">' + icon("i-box") + '</span><h3>' + title + '</h3><p>' + message +
            '</p>' + (showAdd ? '<a class="primary-button" href="#add">' + icon("i-plus") + ' Add your first item</a>' : "") + '</div>';
    }

    function renderInventory() {
        var search = (document.getElementById("inventory-search") || {}).value || "";
        var hashQuery = window.location.hash.split("?")[1] || "";
        var requestedCategory = new URLSearchParams(hashQuery).get("category") || "";
        var categoryFilter = (document.getElementById("category-filter") || {}).value || requestedCategory;
        var sort = (document.getElementById("sort-filter") || {}).value || "date_desc";
        pageContent.innerHTML = heading("THE THINGS YOU OWN", "Your inventory", "A thoughtful list of everything that makes your place yours.",
            '<a class="primary-button" href="#add">' + icon("i-plus") + ' Add an item</a>') +
            '<section class="panel inventory-panel"><div class="filter-bar">' +
            '<label class="search-box">' + icon("i-search") + '<input id="inventory-search" type="search" placeholder="Find something at home..." value="' + escapeHtml(search) + '" aria-label="Search inventory"></label>' +
            '<select class="control" id="category-filter" aria-label="Filter by category"><option value="">All categories</option>' +
            CATEGORIES.map(function (category) { return '<option value="' + category.name + '"' + (category.name === categoryFilter ? " selected" : "") + '>' + category.name + '</option>'; }).join("") +
            '</select><select class="control" id="sort-filter" aria-label="Sort inventory">' +
            '<option value="date_desc">Recently added</option><option value="date_asc"' + (sort === "date_asc" ? " selected" : "") + '>Oldest added</option>' +
            '<option value="name_asc"' + (sort === "name_asc" ? " selected" : "") + '>Name: A to Z</option>' +
            '<option value="price_asc"' + (sort === "price_asc" ? " selected" : "") + '>Price: low to high</option>' +
            '<option value="price_desc"' + (sort === "price_desc" ? " selected" : "") + '>Price: high to low</option>' +
            '<option value="quantity_asc"' + (sort === "quantity_asc" ? " selected" : "") + '>Quantity: low to high</option>' +
            '<option value="quantity_desc"' + (sort === "quantity_desc" ? " selected" : "") + '>Quantity: high to low</option></select>' +
            '<a class="outline-button" href="#add">' + icon("i-plus") + ' Add item</a></div><div id="inventory-results"></div></section>';
        var categorySelect = document.getElementById("category-filter");
        if (categorySelect && categoryFilter) categorySelect.value = categoryFilter;
        renderInventoryResults();
    }

    function renderInventoryResults() {
        var results = document.getElementById("inventory-results");
        if (!results) return;
        var search = (document.getElementById("inventory-search") || {}).value || "";
        var categoryFilter = (document.getElementById("category-filter") || {}).value || "";
        var sort = (document.getElementById("sort-filter") || {}).value || "date_desc";
        var query = search.trim().toLowerCase();
        var items = state.items.filter(function (item) {
            return (!categoryFilter || item.category === categoryFilter) &&
                (!query || [item.name, item.category, item.location, item.description].join(" ").toLowerCase().indexOf(query) !== -1);
        });
        items.sort(function (a, b) {
            if (sort === "price_asc") return Number(a.price) - Number(b.price);
            if (sort === "price_desc") return Number(b.price) - Number(a.price);
            if (sort === "quantity_asc") return Number(a.quantity) - Number(b.quantity);
            if (sort === "quantity_desc") return Number(b.quantity) - Number(a.quantity);
            if (sort === "name_asc") return a.name.localeCompare(b.name);
            if (sort === "date_asc") return a.date.localeCompare(b.date);
            return b.date.localeCompare(a.date);
        });
        results.innerHTML = items.length ? '<div class="table-wrap"><table class="data-table inventory-table"><thead><tr><th>ITEM</th><th>CATEGORY</th><th>LOCATION</th><th>QUANTITY</th><th>PRICE</th><th>PURCHASE DATE</th><th></th></tr></thead><tbody>' +
                items.map(function (item) {
                    var isLow = Number(item.quantity) <= Number(state.settings.lowStockThreshold);
                    return '<tr><td><div class="item-cell">' + itemThumb(item) + '<span class="item-cell-copy"><strong>' + escapeHtml(item.name) +
                        '</strong><small>' + escapeHtml(item.description || "Household item") + '</small></span></div></td><td><span class="category-tag">' +
                        escapeHtml(item.category) + '</span></td><td>' + escapeHtml(item.location || "—") + '</td><td><span class="stock-badge ' + (isLow ? "low" : "") +
                        '"><span class="status-dot ' + (isLow ? "warn" : "") + '"></span>' + Number(item.quantity) + '</span></td><td class="price-cell">' +
                        formatMoney(item.price) + '</td><td>' + formatDate(item.date) + '</td><td><div class="row-actions">' +
                        '<button class="icon-button" type="button" data-edit-item="' + escapeHtml(item.id) + '" aria-label="Edit ' + escapeHtml(item.name) + '" title="Edit">' + icon("i-edit") + '</button>' +
                        '<button class="icon-button delete-button" type="button" data-delete-item="' + escapeHtml(item.id) + '" aria-label="Delete ' + escapeHtml(item.name) + '" title="Delete">' + icon("i-trash") + '</button></div></td></tr>';
                }).join("") + '</tbody></table></div><div class="table-footer"><span>Showing <strong>' + items.length + '</strong> of <strong>' + state.items.length + '</strong> items</span>' +
                '<a class="text-button" href="#analytics">View analytics ' + icon("i-arrow") + '</a></div>' :
                emptyState(query || categoryFilter ? "No items found" : "Your inventory starts here.", query || categoryFilter ? "Try another search or clear the category filter." : "Add the things that make your house a home.", !query && !categoryFilter);
    }

    function renderCategories() {
        var totals = categoryTotals(state.items);
        var used = totals.filter(function (item) { return item.count > 0; }).length;
        pageContent.innerHTML = heading("MAKE IT YOURS", "Your categories", "A place for everything, just the way you like it.") +
            '<section class="category-summary">' +
            statCard("Categories", CATEGORIES.length, "Ready for your household", "i-layers", "lilac") +
            statCard("In use", used, "With at least one item", "i-box", "") +
            statCard("Items organized", state.items.length, "Across all your categories", "i-grid", "sand") +
            '</section><h2 class="section-title">All categories</h2><section class="category-grid">' +
            totals.map(function (category, index) {
                return '<a class="category-card" href="#inventory?category=' + encodeURIComponent(category.name) + '"><span class="category-icon tone-' + CATEGORIES[index].tone +
                    '">' + icon(CATEGORIES[index].icon) + '</span><span class="category-copy"><strong>' + category.name + '</strong><span>' +
                    category.count + (category.count === 1 ? " item" : " items") + ' · ' + formatShortMoney(category.value) + '</span></span><span class="category-arrow">' + icon("i-arrow") + '</span></a>';
            }).join("") + '</section>';
    }

    function renderAnalytics() {
        var totals = categoryTotals(state.items);
        var months = monthlyTotals(state.items, "money");
        var additions = monthlyTotals(state.items, "count");
        var low = state.items.filter(function (item) { return Number(item.quantity) <= Number(state.settings.lowStockThreshold); }).length;
        var healthy = state.items.length - low;
        pageContent.innerHTML = heading("A CLEARER PICTURE", "Your home, in numbers.", "Understand what you own, what it is worth, and what needs attention.",
            '<button class="outline-button" type="button" id="export-csv">' + icon("i-arrow") + ' Export inventory</button>') +
            '<section class="stats-grid analytics-stats">' +
            statCard("Inventory value", formatMoney(totalValue(state.items)), "Quantity multiplied by purchase price", "i-spark", "sand") +
            statCard("Items tracked", state.items.length, "Across " + CATEGORIES.length + " categories", "i-box", "lilac") +
            statCard("Running low", low, "At or below " + state.settings.lowStockThreshold + " items in stock", "i-bell", "coral") +
            '</section><section class="analytics-grid">' +
            '<article class="panel"><div class="panel-heading"><div><h2>Value by category</h2><p>How your inventory value is distributed.</p></div></div>' +
            '<div class="donut-content"><div class="chart-area"><canvas id="analytics-donut" aria-label="Inventory value by category"></canvas><div class="chart-center"><strong></strong><span></span></div></div>' +
            chartLegend(totals, true) + '</div></article>' +
            '<article class="panel"><div class="panel-heading"><div><h2>Monthly purchase value</h2><p>Value of items added in the last six months.</p></div><span class="period-pill">6 months</span></div>' +
            '<div class="chart-area analytics-chart"><canvas id="analytics-value" aria-label="Purchase value by month"></canvas></div></article>' +
            '</section><section class="analytics-grid">' +
            '<article class="panel"><div class="panel-heading"><div><h2>Monthly additions</h2><p>How your collection has grown.</p></div><span class="period-pill">6 months</span></div>' +
            '<div class="chart-area analytics-chart"><canvas id="analytics-additions" aria-label="Items added by month"></canvas></div></article>' +
            '<article class="panel"><div class="panel-heading"><div><h2>Stock overview</h2><p>Items that are comfortable versus low in stock.</p></div></div>' +
            '<div class="stock-overview"><div class="stock-row"><span>Well stocked</span><span class="stock-track"><span style="width:' + (state.items.length ? (healthy / state.items.length) * 100 : 0) + '%"></span></span><strong>' + healthy +
            '</strong></div><div class="stock-row"><span>Running low</span><span class="stock-track"><span style="width:' + (state.items.length ? (low / state.items.length) * 100 : 0) + '%;background:#d18b70"></span></span><strong>' + low +
            '</strong></div></div><div class="trend-insight">' + icon("i-spark") + '<span>Low stock is set at ' + state.settings.lowStockThreshold + ' or fewer. You can adjust this in Settings.</span></div></article>' +
            '</section><section class="panel analytics-wide"><div class="panel-heading"><div><h2>Category breakdown</h2><p>Item count and purchase value by household category.</p></div></div>' +
            '<div class="table-wrap"><table class="data-table"><thead><tr><th>CATEGORY</th><th>ITEMS</th><th>QUANTITY</th><th>INVENTORY VALUE</th></tr></thead><tbody>' +
            totals.map(function (category) {
                var quantity = state.items.filter(function (item) { return item.category === category.name; }).reduce(function (sum, item) { return sum + Number(item.quantity); }, 0);
                return '<tr><td><span class="category-tag">' + category.name + '</span></td><td>' + category.count + '</td><td>' + quantity +
                    '</td><td class="price-cell">' + formatMoney(category.value) + '</td></tr>';
            }).join("") + '</tbody></table></div></section>';
        redrawCharts = [
            function () { drawDonut(document.getElementById("analytics-donut"), totals.map(function (item) { return { name: item.name, value: item.value }; })); },
            function () { drawBars(document.getElementById("analytics-value"), months, "money"); },
            function () { drawBars(document.getElementById("analytics-additions"), additions, "count"); }
        ];
        drawCharts();
    }

    function formFields(item) {
        var source = item || {};
        var selectedCategory = source.category || "";
        return '<div class="form-grid">' +
            '<div class="form-field span-two"><label for="field-name">Item name <span class="required">*</span></label><input class="form-control" id="field-name" name="name" required maxlength="100" placeholder="e.g. Coffee maker" value="' + escapeHtml(source.name || "") + '"></div>' +
            '<div class="form-field"><label for="field-category">Category <span class="required">*</span></label><select class="form-select" id="field-category" name="category" required><option value="">Choose a category</option>' +
            CATEGORIES.map(function (category) { return '<option value="' + category.name + '"' + (selectedCategory === category.name ? " selected" : "") + '>' + category.name + '</option>'; }).join("") + '</select></div>' +
            '<div class="form-field"><label for="field-quantity">Quantity <span class="required">*</span></label><input class="form-control" id="field-quantity" name="quantity" type="number" min="0" max="1000000" step="1" required value="' +
            escapeHtml(source.quantity == null ? 1 : source.quantity) + '"></div>' +
            '<div class="form-field"><label for="field-price">Purchase price <span class="required">*</span></label><input class="form-control" id="field-price" name="price" type="number" min="0" max="9999999999.99" step="0.01" required value="' +
            escapeHtml(source.price == null ? "" : source.price) + '" placeholder="0.00"></div>' +
            '<div class="form-field"><label for="field-date">Purchase date <span class="required">*</span></label><input class="form-control" id="field-date" name="date" type="date" required value="' +
            escapeHtml(source.date || dateOffset(0)) + '"></div>' +
            '<div class="form-field span-two"><label for="field-location">Location</label><input class="form-control" id="field-location" name="location" maxlength="100" placeholder="e.g. Kitchen pantry" value="' +
            escapeHtml(source.location || "") + '"></div>' +
            '<div class="form-field span-two"><label for="field-description">Description</label><textarea class="form-control" id="field-description" name="description" maxlength="500" placeholder="Brand, details, or anything you’d like to remember...">' +
            escapeHtml(source.description || "") + '</textarea></div>' +
            '<div class="form-field span-two"><label>Item photo</label><div class="image-upload"><span class="image-preview">' +
            (source.image ? '<img src="' + escapeHtml(source.image) + '" alt="Selected item preview">' : icon("i-image")) +
            '</span><span class="image-upload-copy"><strong>Choose a photo from this device</strong><span>Stored privately in this browser. Images are resized for local storage.</span><input type="file" name="imageFile" accept="image/*" aria-label="Upload an item photo"></span></div>' +
            '<input type="hidden" name="image" value="' + escapeHtml(source.image || "") + '"></div></div>';
    }

    function renderAdd() {
        pageContent.innerHTML = heading("A NEW ADDITION", "Add an item", "Keep the details that make your inventory useful.") +
            '<section class="panel settings-panel"><div class="panel-heading"><div><h2>Item details</h2><p>Fields marked with * are required.</p></div></div>' +
            '<form class="item-form" data-item-form="add" id="add-form">' + formFields(null) +
            '<div class="form-actions"><a class="outline-button" href="#inventory">Cancel</a><button class="primary-button" type="submit">' + icon("i-plus") + ' Save item</button></div></form></section>';
    }

    function renderSettings() {
        var settings = state.settings;
        pageContent.innerHTML = heading("YOUR PREFERENCES", "Settings", "Make your dashboard feel a little more like home.") +
            '<section class="settings-layout"><div><article class="panel settings-panel"><div class="panel-heading"><div><h2>Profile information</h2><p>Shown in your personal dashboard only.</p></div></div>' +
            '<form id="profile-form"><div class="form-grid"><div class="form-field"><label for="setting-name">Your name</label><input class="form-control" id="setting-name" name="name" maxlength="80" required value="' +
            escapeHtml(settings.name) + '"></div><div class="form-field"><label for="setting-email">Email address</label><input class="form-control" id="setting-email" name="email" type="email" maxlength="160" value="' +
            escapeHtml(settings.email) + '"><span class="help-text">This is a local profile label. No account or email service is connected.</span></div></div>' +
            '<div class="settings-footer"><button class="primary-button" type="submit">Save profile</button></div></form></article>' +
            '<article class="panel settings-panel"><div class="panel-heading"><div><h2>Dashboard preferences</h2><p>Adjust how Haven looks and keeps an eye on stock.</p></div></div>' +
            '<form id="preferences-form"><div class="preference-row"><span class="preference-copy"><strong>Appearance</strong><span>Choose a light or dark dashboard.</span></span><select class="form-select" name="theme" aria-label="Theme"><option value="light"' +
            (settings.theme === "light" ? " selected" : "") + '>Light</option><option value="dark"' + (settings.theme === "dark" ? " selected" : "") + '>Dark</option></select></div>' +
            '<div class="preference-row"><span class="preference-copy"><strong>Low-stock threshold</strong><span>Remind me when quantity is at or below this number.</span></span><select class="form-select" name="lowStockThreshold" aria-label="Low stock threshold">' +
            [1, 2, 3, 5].map(function (value) { return '<option value="' + value + '"' + (Number(settings.lowStockThreshold) === value ? " selected" : "") + '>' + value + (value === 1 ? " item" : " items") + '</option>'; }).join("") +
            '</select></div><div class="settings-footer"><button class="primary-button" type="submit">Save preferences</button></div></form></article></div>' +
            '<aside><div class="local-card"><span class="note-spark">' + icon("i-spark") + '</span><strong>Your inventory stays on this device.</strong><p>Haven uses this browser’s local storage. There are no accounts, servers, or external data connections.</p></div>' +
            '<div class="danger-zone"><strong>Reset sample inventory</strong><p>Replace your current items and profile with the original sample home. This cannot be undone.</p><button class="danger-button" type="button" id="reset-data">Restore sample data</button></div></aside></section>';
    }

    function drawCharts() {
        window.requestAnimationFrame(function () {
            redrawCharts.forEach(function (draw) { draw(); });
        });
    }

    function getPageFromHash() {
        var route = window.location.hash.replace(/^#/, "") || "dashboard";
        return route.split("?")[0] || "dashboard";
    }

    function render() {
        var page = getPageFromHash();
        var names = { dashboard: "Overview", inventory: "Inventory", categories: "Categories", analytics: "Analytics", settings: "Settings", add: "Add item" };
        if (!names[page]) {
            window.location.hash = "dashboard";
            return;
        }
        document.querySelectorAll(".nav-link[data-page]").forEach(function (link) {
            link.classList.toggle("active", link.dataset.page === page || (page === "add" && link.dataset.page === "inventory"));
        });
        document.getElementById("breadcrumb-current").textContent = names[page];
        document.getElementById("nav-item-count").textContent = state.items.length;
        document.getElementById("notification-dot").hidden = !state.items.some(function (item) { return Number(item.quantity) <= Number(state.settings.lowStockThreshold); });
        document.getElementById("profile-name").textContent = state.settings.name || "Your profile";
        document.getElementById("profile-avatar").textContent = (state.settings.name || "H").trim().charAt(0).toUpperCase();
        document.getElementById("profile-shortcut").textContent = (state.settings.name || "H").trim().charAt(0).toUpperCase();
        document.body.classList.toggle("dark-theme", state.settings.theme === "dark");
        redrawCharts = [];
        if (page === "dashboard") renderDashboard();
        if (page === "inventory") renderInventory();
        if (page === "categories") renderCategories();
        if (page === "analytics") renderAnalytics();
        if (page === "settings") renderSettings();
        if (page === "add") renderAdd();
        closeSidebar();
    }

    function toast(message, error) {
        var region = document.getElementById("toast-region");
        if (!region) return;
        var node = document.createElement("div");
        node.className = "toast" + (error ? " error" : "");
        node.innerHTML = icon(error ? "i-bell" : "i-spark") + "<span>" + escapeHtml(message) + "</span>";
        region.appendChild(node);
        window.setTimeout(function () {
            node.style.opacity = "0";
            node.style.transform = "translateY(5px)";
            window.setTimeout(function () { node.remove(); }, 220);
        }, 3300);
    }

    function closeSidebar() {
        document.getElementById("sidebar").classList.remove("is-open");
        document.getElementById("sidebar-scrim").classList.remove("is-visible");
    }

    function openEdit(id) {
        var item = state.items.find(function (entry) { return entry.id === id; });
        if (!item) return;
        document.getElementById("dialog-title").textContent = "Edit item";
        var form = document.getElementById("edit-form");
        form.innerHTML = '<input type="hidden" name="id" value="' + escapeHtml(item.id) + '">' + formFields(item) +
            '<div class="form-actions"><button class="outline-button" type="button" data-close-dialog>Cancel</button><button class="primary-button" type="submit">Save changes</button></div>';
        editDialog.showModal();
    }

    function convertImage(file) {
        return new Promise(function (resolve, reject) {
            if (!file) {
                resolve("");
                return;
            }
            if (!file.type || file.type.indexOf("image/") !== 0) {
                reject(new Error("Choose an image file."));
                return;
            }
            var reader = new FileReader();
            reader.onerror = function () { reject(new Error("The selected image could not be read.")); };
            reader.onload = function () {
                var image = new Image();
                image.onerror = function () { reject(new Error("The selected image could not be opened.")); };
                image.onload = function () {
                    var maxSide = 700;
                    var scale = Math.min(1, maxSide / Math.max(image.naturalWidth, image.naturalHeight));
                    var canvas = document.createElement("canvas");
                    canvas.width = Math.max(1, Math.round(image.naturalWidth * scale));
                    canvas.height = Math.max(1, Math.round(image.naturalHeight * scale));
                    var context = canvas.getContext("2d");
                    if (!context) {
                        reject(new Error("Image preview is unavailable in this browser."));
                        return;
                    }
                    context.drawImage(image, 0, 0, canvas.width, canvas.height);
                    resolve(canvas.toDataURL("image/jpeg", .78));
                };
                image.src = String(reader.result);
            };
            reader.readAsDataURL(file);
        });
    }

    function showFilePreview(input) {
        var file = input.files && input.files[0];
        if (!file) return;
        convertImage(file).then(function (data) {
            var form = input.closest("form");
            form.querySelector('input[name="image"]').value = data;
            form.querySelector(".image-preview").innerHTML = '<img src="' + data + '" alt="Selected item preview">';
        }).catch(function (error) {
            console.error("Could not preview selected item image.", error);
            toast(error.message, true);
            input.value = "";
        });
    }

    function submitItem(form) {
        if (!form.reportValidity()) return;
        var formData = new FormData(form);
        var item = {
            name: String(formData.get("name") || "").trim(),
            category: String(formData.get("category") || ""),
            quantity: Number(formData.get("quantity")),
            price: Number(formData.get("price")),
            date: String(formData.get("date") || ""),
            location: String(formData.get("location") || "").trim(),
            description: String(formData.get("description") || "").trim(),
            image: String(formData.get("image") || "")
        };
        if (!item.name || !CATEGORIES.some(function (category) { return category.name === item.category; }) ||
            !Number.isInteger(item.quantity) || item.quantity < 0 || !Number.isFinite(item.price) || item.price < 0 ||
            !/^\d{4}-\d{2}-\d{2}$/.test(item.date)) {
            toast("Check the required item details and try again.", true);
            return;
        }
        var type = form.dataset.itemForm;
        if (type === "edit") {
            var id = String(formData.get("id") || "");
            var index = state.items.findIndex(function (entry) { return entry.id === id; });
            if (index < 0) {
                toast("That item is no longer in your inventory.", true);
                editDialog.close();
                return;
            }
            item.id = id;
            state.items[index] = item;
        } else {
            item.id = (window.crypto && window.crypto.randomUUID) ? window.crypto.randomUUID() : "item-" + Date.now() + "-" + Math.random().toString(16).slice(2);
            state.items.unshift(item);
        }
        if (saveState()) {
            if (type === "edit") {
                editDialog.close();
                toast("Item details updated.");
                if (getPageFromHash() === "inventory") renderInventory();
            } else {
                toast("Item added to your home.");
                window.location.hash = "inventory";
            }
            render();
        }
    }

    function exportCsv() {
        var rows = [["Item", "Category", "Quantity", "Purchase price (INR)", "Purchase date (DD/MM/YYYY)", "Location", "Description"]];
        state.items.forEach(function (item) {
            rows.push([item.name, item.category, item.quantity, Number(item.price).toFixed(2), item.date, item.location, item.description]);
        });
        var csv = rows.map(function (row) {
            return row.map(function (value) {
                var safe = String(value == null ? "" : value);
                if (/^[=+\-@\t\r]/.test(safe)) safe = "'" + safe;
                return '"' + safe.replace(/"/g, '""') + '"';
            }).join(",");
        }).join("\r\n");
        var url = URL.createObjectURL(new Blob(["\ufeff" + csv], { type: "text/csv;charset=utf-8" }));
        var link = document.createElement("a");
        link.href = url;
        link.download = "haven-inventory.csv";
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
        toast("Your inventory export is ready.");
    }

    pageContent.addEventListener("input", function (event) {
        if (event.target.id === "inventory-search") renderInventoryResults();
    });
    pageContent.addEventListener("change", function (event) {
        if (event.target.id === "category-filter" || event.target.id === "sort-filter") renderInventoryResults();
        if (event.target.type === "file") showFilePreview(event.target);
    });
    editDialog.addEventListener("change", function (event) {
        if (event.target.type === "file") showFilePreview(event.target);
    });

    document.addEventListener("submit", function (event) {
        var form = event.target;
        if (form.matches("[data-item-form]")) {
            event.preventDefault();
            submitItem(form);
        } else if (form.id === "profile-form") {
            event.preventDefault();
            if (!form.reportValidity()) return;
            state.settings.name = form.elements.name.value.trim();
            state.settings.email = form.elements.email.value.trim();
            if (saveState()) {
                render();
                toast("Profile saved on this device.");
            }
        } else if (form.id === "preferences-form") {
            event.preventDefault();
            state.settings.theme = form.elements.theme.value;
            state.settings.lowStockThreshold = Number(form.elements.lowStockThreshold.value);
            if (saveState()) {
                render();
                toast("Dashboard preferences saved.");
            }
        }
    });

    document.addEventListener("click", function (event) {
        var edit = event.target.closest("[data-edit-item]");
        if (edit) openEdit(edit.dataset.editItem);
        var remove = event.target.closest("[data-delete-item]");
        if (remove) {
            var item = state.items.find(function (entry) { return entry.id === remove.dataset.deleteItem; });
            if (item && window.confirm('Delete "' + item.name + '" from your inventory? This cannot be undone.')) {
                state.items = state.items.filter(function (entry) { return entry.id !== item.id; });
                if (saveState()) {
                    render();
                    toast("Item removed from your inventory.");
                }
            }
        }
        if (event.target.closest("[data-close-dialog]")) editDialog.close();
        if (event.target.closest("#menu-toggle")) {
            document.getElementById("sidebar").classList.toggle("is-open");
            document.getElementById("sidebar-scrim").classList.toggle("is-visible");
        }
        if (event.target.id === "sidebar-scrim") closeSidebar();
        if (event.target.closest("#profile-shortcut")) window.location.hash = "settings";
        if (event.target.closest("#alerts-button")) window.location.hash = "analytics";
        if (event.target.closest("#export-csv")) exportCsv();
        if (event.target.closest("#reset-data") && window.confirm("Restore the original sample inventory? Your saved items and profile will be replaced.")) {
            state = makeSeed();
            if (saveState()) {
                render();
                toast("Sample inventory restored.");
            }
        }
        var categoryLink = event.target.closest('a[href^="#inventory?category="]');
        if (categoryLink) {
            var category = decodeURIComponent(categoryLink.getAttribute("href").split("=").slice(1).join("="));
            window.setTimeout(function () {
                var filter = document.getElementById("category-filter");
                if (filter) {
                    filter.value = category;
                    renderInventoryWithFilter(category);
                }
            }, 0);
        }
    });

    function renderInventoryWithFilter(category) {
        renderInventory();
        var filter = document.getElementById("category-filter");
        if (filter) {
            filter.value = category;
            filter.dispatchEvent(new Event("change", { bubbles: true }));
        }
    }

    window.addEventListener("hashchange", function () {
        var route = window.location.hash.split("?")[0];
        render();
        if (route === "#inventory" && window.location.hash.indexOf("?category=") !== -1) {
            var category = decodeURIComponent(window.location.hash.split("?category=")[1] || "");
            window.setTimeout(function () { renderInventoryWithFilter(category); }, 0);
        }
    });
    window.addEventListener("resize", function () { drawCharts(); });
    window.addEventListener("storage", function (event) {
        if (event.key === STORAGE_KEY && event.newValue) {
            state = loadState();
            render();
            toast("Inventory refreshed from another tab.");
        }
    });
    function updateClock() {
        var current = new Date();
        var dateText = new Intl.DateTimeFormat(LOCALE, {
            weekday: "short", day: "2-digit", month: "2-digit", year: "numeric", timeZone: TIME_ZONE
        }).format(current);
        var timeText = new Intl.DateTimeFormat(LOCALE, {
            hour: "2-digit", minute: "2-digit", hourCycle: "h23", timeZone: TIME_ZONE
        }).format(current);
        document.getElementById("today-label").textContent = dateText + " · " + timeText + " IST";
    }

    updateClock();
    window.setInterval(updateClock, 60000);
    state = loadState();
    document.getElementById("sidebar").addEventListener("click", function (event) {
        if (event.target.closest("a")) closeSidebar();
    });
    render();
}());
