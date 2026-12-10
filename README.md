# Haven — Home Inventory Dashboard

A responsive, frontend-only home inventory dashboard. The dashboard starts with realistic sample data and stores items and preferences in the current browser using `localStorage`. It does not need an account, backend, database, API, or internet connection.

The sample profile is Vichu. The interface uses Indian household examples, INR pricing (`en-IN`), DD/MM/YYYY dates, and Asia/Kolkata time.

## Run the dashboard

Open `src/main/webapp/index.html` directly in a modern browser, or serve the contents of `src/main/webapp` with any static file server and open its root URL. For example, from the project root in PowerShell:

```powershell
python -m http.server 8000 --directory src\main\webapp
```

Then visit `http://localhost:8000`. The page, CSS, JavaScript, icons, and charts are all local. No CDN assets or external requests are used.

## Features

- Overview cards, recent items, low-stock reminders, category value chart, and monthly additions chart.
- Inventory search, category filtering, sorting, item image previews, and add/edit/delete.
- Six household categories with item counts and values.
- Analytics for inventory value, category distribution, monthly additions, and stock levels.
- Local profile and dashboard preferences, including light/dark theme and low-stock threshold.
- CSV export and sample-data reset.
- Responsive navigation and layouts for desktop, tablet, and mobile.

Items, profile details, theme, and stock threshold are saved in this browser only. Clearing this browser's site data removes those changes. When upgrading from the earlier dashboard, custom items are retained; review their saved prices in INR. Uploaded images are resized and stored with the corresponding item; very large inventories may reach browser storage limits.

## Existing project files

The original JSP screens and Java source remain in the project for reference and have not been removed. The welcome page now opens the static dashboard. The dashboard does not use or configure those legacy server-side components.
