(function () {
    "use strict";

    var today = document.getElementById("todayLabel");
    if (today) {
        var dateText = new Intl.DateTimeFormat("en-IN", {
            weekday: "short", day: "2-digit", month: "2-digit", year: "numeric", timeZone: "Asia/Kolkata"
        }).format(new Date());
        var timeText = new Intl.DateTimeFormat("en-IN", {
            hour: "2-digit", minute: "2-digit", hourCycle: "h23", timeZone: "Asia/Kolkata"
        }).format(new Date());
        today.textContent = dateText + " · " + timeText + " IST";
    }

    document.querySelectorAll(".toast-message").forEach(function (toast) {
        window.setTimeout(function () {
            toast.classList.add("toast-hide");
            window.setTimeout(function () { toast.remove(); }, 350);
        }, 5000);
    });

    document.querySelectorAll("form").forEach(function (form) {
        form.addEventListener("submit", function () {
            var button = form.querySelector('button[type="submit"]');
            if (button && !form.hasAttribute("onsubmit")) {
                button.dataset.originalText = button.textContent;
                button.disabled = true;
                button.classList.add("is-loading");
            }
        });
    });

    var modal = document.getElementById("itemModal");
    if (modal) {
        modal.addEventListener("hidden.bs.modal", function () {
            document.getElementById("itemForm").reset();
        });
        if (window.location.hash === "#add-item" && window.bootstrap) {
            window.bootstrap.Modal.getOrCreateInstance(modal).show();
        }
    }
}());

function prepareNewItem() {
    var form = document.getElementById("itemForm");
    if (!form) return;
    form.reset();
    document.getElementById("itemAction").value = "add";
    document.getElementById("itemId").value = "";
    document.getElementById("itemModalTitle").textContent = "Add something to your home";
    document.getElementById("saveItemButton").innerHTML = "Save item <span>→</span>";
    document.getElementById("itemQuantity").value = "1";
    document.getElementById("itemPrice").value = "0.00";
}

function prepareEditItem(button) {
    var form = document.getElementById("itemForm");
    if (!form) return;
    form.reset();
    document.getElementById("itemAction").value = "update";
    document.getElementById("itemId").value = button.dataset.id;
    document.getElementById("itemName").value = button.dataset.name || "";
    document.getElementById("itemCategory").value = button.dataset.category || "";
    document.getElementById("itemQuantity").value = button.dataset.quantity || "0";
    document.getElementById("itemPrice").value = button.dataset.price || "0.00";
    document.getElementById("purchaseDate").value = button.dataset.purchaseDate || "";
    document.getElementById("expiryDate").value = button.dataset.expiryDate || "";
    document.getElementById("warrantyExpiry").value = button.dataset.warrantyExpiry || "";
    document.getElementById("itemBrand").value = button.dataset.brand || "";
    document.getElementById("itemLocation").value = button.dataset.location || "";
    document.getElementById("itemDescription").value = button.dataset.description || "";
    document.getElementById("imageUrl").value = button.dataset.imageUrl || "";
    document.getElementById("itemModalTitle").textContent = "A few details to update";
    document.getElementById("saveItemButton").innerHTML = "Save changes <span>→</span>";
}
