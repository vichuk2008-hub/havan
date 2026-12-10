(function () {
    "use strict";
    if (!window.Chart) return;

    var palette = ["#6c8271", "#d0a878", "#8d9bb4", "#d98f7e", "#b2a1c8", "#86aaa4", "#dfc480", "#7d8794"];
    var money = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 });

    function readRows(id) {
        var source = document.getElementById(id);
        if (!source) return [];
        return Array.prototype.map.call(source.querySelectorAll("span"), function (node) {
            return { label: node.dataset.label || "", value: Number(node.dataset.value) || 0 };
        });
    }

    function makeCategoryChart() {
        var canvas = document.getElementById("categoryChart");
        if (!canvas) return;
        var rows = readRows("categoryChartData");
        if (!rows.length) return;
        var colors = rows.map(function (_, index) { return palette[index % palette.length]; });
        new window.Chart(canvas, {
            type: "doughnut",
            data: { labels: rows.map(function (row) { return row.label; }),
                datasets: [{ data: rows.map(function (row) { return row.value; }), backgroundColor: colors, borderWidth: 0, hoverOffset: 5 }] },
            options: {
                responsive: true, maintainAspectRatio: false, cutout: "76%",
                plugins: { legend: { display: false }, tooltip: { callbacks: { label: function (context) {
                    return " " + context.label + ": " + money.format(context.raw);
                } } } }
            }
        });
        var legend = document.getElementById("categoryLegend");
        if (legend) {
            legend.replaceChildren();
            rows.forEach(function (row, index) {
                var line = document.createElement("div");
                line.className = "legend-line";
                var dot = document.createElement("span");
                dot.className = "legend-dot";
                dot.style.backgroundColor = colors[index];
                var label = document.createElement("span");
                label.className = "legend-label";
                label.textContent = row.label;
                var value = document.createElement("strong");
                value.textContent = money.format(row.value);
                line.append(dot, label, value);
                legend.appendChild(line);
            });
        }
    }

    function makeMonthlyChart() {
        var canvas = document.getElementById("monthlyChart");
        if (!canvas) return;
        var rows = readRows("monthlyChartData");
        if (!rows.length) return;
        new window.Chart(canvas, {
            type: "bar",
            data: { labels: rows.map(function (row) { return row.label; }),
                datasets: [{ data: rows.map(function (row) { return row.value; }), backgroundColor: "#829486",
                    hoverBackgroundColor: "#5c7564", borderRadius: 6, maxBarThickness: 36 }] },
            options: {
                responsive: true, maintainAspectRatio: false,
                plugins: { legend: { display: false }, tooltip: { callbacks: { label: function (context) {
                    return " " + money.format(context.raw);
                } } } },
                scales: {
                    x: { grid: { display: false }, border: { display: false }, ticks: { color: "#90958f", font: { family: "DM Sans", size: 11 } } },
                    y: { beginAtZero: true, grid: { color: "#f0f0eb", drawTicks: false }, border: { display: false },
                        ticks: { color: "#a1a39d", padding: 10, font: { family: "DM Sans", size: 10 },
                            callback: function (value) { return money.format(value); } } }
                }
            }
        });
    }

    makeCategoryChart();
    makeMonthlyChart();
}());
