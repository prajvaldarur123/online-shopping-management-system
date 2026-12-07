let allProducts = [];
let cart = [];
let selectedCategory = "All";
let adminLoggedIn = false;

window.onload = function () {
    loadProducts();
    updatePaymentFields();
};

function showToast(message, type) {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.className = "toast " + (type || "success");
    setTimeout(function () {
        toast.className = "toast hidden";
    }, 3000);
}

function switchPortal(portal) {
    const custSection = document.getElementById("customer-section");
    const adminSection = document.getElementById("admin-section");
    const custTab = document.getElementById("tab-customer");
    const adminTab = document.getElementById("tab-admin");

    if (portal === "customer") {
        custSection.classList.remove("hidden");
        adminSection.classList.add("hidden");
        custTab.classList.add("active");
        adminTab.classList.remove("active");
        loadProducts();
    } else {
        custSection.classList.add("hidden");
        adminSection.classList.remove("hidden");
        custTab.classList.remove("active");
        adminTab.classList.add("active");
        if (adminLoggedIn) {
            loadAdminDashboard();
        }
    }
}

async function loadProducts() {
    const res = await fetch("/api/products");
    allProducts = await res.json();
    renderProducts();
    if (adminLoggedIn) {
        renderAdminInventory();
    }
}

function setCategoryFilter(category, btn) {
    selectedCategory = category;
    const pills = document.querySelectorAll(".pill");
    pills.forEach(function (p) {
        p.classList.remove("active");
    });
    btn.classList.add("active");
    renderProducts();
}

function renderProducts() {
    const grid = document.getElementById("product-grid");
    const keyword = document.getElementById("search-keyword").value.trim().toLowerCase();
    const maxPriceInput = document.getElementById("search-max-price").value.trim();
    const maxPrice = maxPriceInput === "" ? Infinity : parseFloat(maxPriceInput);

    const filtered = allProducts.filter(function (p) {
        const matchCategory = selectedCategory === "All" || p.category === selectedCategory;
        const matchKeyword = p.name.toLowerCase().includes(keyword) || p.category.toLowerCase().includes(keyword);
        const matchPrice = p.finalPrice <= maxPrice;
        return matchCategory && matchKeyword && matchPrice;
    });

    if (filtered.length === 0) {
        grid.innerHTML = "<p class='empty-msg'>No products match your search.</p>";
        return;
    }

    grid.innerHTML = filtered.map(function (p) {
        const outOfStock = p.stock <= 0;
        return "<div class='product-card'>"
            + "<div class='product-top'>"
            + "<span class='badge badge-cat'>" + p.category + "</span>"
            + "<span class='badge badge-off'>" + p.discountPercent + "% OFF</span>"
            + "</div>"
            + "<div>"
            + "<h3>" + p.name + "</h3>"
            + "<p class='product-meta'>" + p.id + " &bull; " + p.extraInfo + "</p>"
            + "</div>"
            + "<div class='price-row'>"
            + "<span class='offer-price'>Rs. " + p.finalPrice.toFixed(2) + "</span>"
            + "<span class='old-price'>Rs. " + p.price.toFixed(2) + "</span>"
            + "</div>"
            + "<p class='" + (outOfStock ? "stock-out" : "stock-ok") + "'>"
            + (outOfStock ? "Out of Stock" : "In Stock: " + p.stock)
            + "</p>"
            + "<div class='buy-row'>"
            + "<input id='qty-" + p.id + "' type='number' min='1' max='" + p.stock + "' value='1' " + (outOfStock ? "disabled" : "") + ">"
            + "<button class='btn btn-primary' onclick=\"addToCart('" + p.id + "')\" " + (outOfStock ? "disabled" : "") + ">Add to Cart</button>"
            + "</div>"
            + "</div>";
    }).join("");
}

function addToCart(productId) {
    const product = allProducts.find(function (p) {
        return p.id === productId;
    });
    if (!product) {
        return;
    }
    const qtyInput = document.getElementById("qty-" + productId);
    const qty = parseInt(qtyInput.value, 10);
    if (isNaN(qty) || qty <= 0) {
        showToast("Enter a valid quantity.", "error");
        return;
    }

    const existing = cart.find(function (item) {
        return item.id === productId;
    });
    const newTotal = (existing ? existing.qty : 0) + qty;
    if (newTotal > product.stock) {
        showToast("Only " + product.stock + " unit(s) available in stock.", "error");
        return;
    }

    if (existing) {
        existing.qty = newTotal;
    } else {
        cart.push({
            id: product.id,
            name: product.name,
            price: product.finalPrice,
            qty: qty
        });
    }
    renderCart();
    showToast("Added " + product.name + " to cart.", "success");
}

function removeFromCart(productId) {
    cart = cart.filter(function (item) {
        return item.id !== productId;
    });
    renderCart();
}

function clearCart() {
    cart = [];
    renderCart();
}

function renderCart() {
    const container = document.getElementById("cart-items");
    const countEl = document.getElementById("cart-count");
    const totalEl = document.getElementById("cart-total");

    let count = 0;
    let total = 0;
    cart.forEach(function (item) {
        count += item.qty;
        total += item.price * item.qty;
    });

    countEl.textContent = count;
    totalEl.textContent = "Rs. " + total.toFixed(2);

    if (cart.length === 0) {
        container.innerHTML = "<p class='empty-msg'>Your cart is empty.</p>";
        return;
    }

    container.innerHTML = cart.map(function (item) {
        return "<div class='cart-item'>"
            + "<div class='cart-item-info'>"
            + "<strong>" + item.name + "</strong>"
            + "<span>Qty: " + item.qty + " x Rs. " + item.price.toFixed(2) + " = Rs. " + (item.qty * item.price).toFixed(2) + "</span>"
            + "</div>"
            + "<button class='btn btn-small btn-danger-outline' onclick=\"removeFromCart('" + item.id + "')\">Remove</button>"
            + "</div>";
    }).join("");
}

function updatePaymentFields() {
    const mode = document.getElementById("payment-type").value;
    const label1 = document.getElementById("pay-label-1");
    const input1 = document.getElementById("pay-input-1");
    const field2 = document.getElementById("pay-field-2");

    if (mode === "CARD") {
        label1.textContent = "Card Holder Name";
        input1.placeholder = "Enter card holder name";
        field2.classList.remove("hidden");
    } else if (mode === "UPI") {
        label1.textContent = "UPI ID";
        input1.placeholder = "e.g., name@upi";
        field2.classList.add("hidden");
    } else {
        label1.textContent = "Delivery Address";
        input1.placeholder = "Enter full delivery address";
        field2.classList.add("hidden");
    }
    input1.value = "";
    document.getElementById("pay-input-2").value = "";
}

async function checkout() {
    if (cart.length === 0) {
        showToast("Your cart is empty.", "error");
        return;
    }
    const name = document.getElementById("cust-name").value.trim() || "Guest Customer";
    const email = document.getElementById("cust-email").value.trim() || "guest@shop.com";
    const paymentType = document.getElementById("payment-type").value;
    const detail1 = document.getElementById("pay-input-1").value.trim();
    const detail2 = document.getElementById("pay-input-2").value.trim();

    if (!detail1) {
        showToast("Please fill in the payment details.", "error");
        return;
    }

    const itemsStr = cart.map(function (item) {
        return item.id + ":" + item.qty;
    }).join(",");

    const params = new URLSearchParams();
    params.append("name", name);
    params.append("email", email);
    params.append("paymentType", paymentType);
    params.append("detail1", detail1);
    params.append("detail2", detail2);
    params.append("items", itemsStr);

    const res = await fetch("/api/checkout", {
        method: "POST",
        body: params
    });
    const data = await res.json();

    if (!res.ok || data.error) {
        showToast(data.error || "Checkout failed.", "error");
        return;
    }

    const purchasedItemsHtml = cart.map(function (i) {
        return "<div>" + i.name + " (x" + i.qty + ") - Rs. " + (i.price * i.qty).toFixed(2) + "</div>";
    }).join("");

    document.getElementById("receipt-details").innerHTML =
        "<div><strong>Order ID:</strong> " + data.orderId + "</div>"
        + "<div><strong>Customer:</strong> " + data.customerName + " (" + data.customerEmail + ")</div>"
        + "<div><strong>Payment:</strong> " + data.paymentMode + "</div>"
        + "<hr style='margin:10px 0;border:none;border-top:1px solid #cbd5e1;'>"
        + purchasedItemsHtml
        + "<hr style='margin:10px 0;border:none;border-top:1px solid #cbd5e1;'>"
        + "<div style='font-size:16px;'><strong>Grand Total: Rs. " + data.totalAmount.toFixed(2) + "</strong></div>";

    document.getElementById("receipt-modal").classList.remove("hidden");
    clearCart();
    loadProducts();
    showToast("Order " + data.orderId + " placed successfully!", "success");
}

function closeReceipt() {
    document.getElementById("receipt-modal").classList.add("hidden");
}

async function loadCustomerOrders() {
    const email = document.getElementById("cust-email").value.trim();
    if (!email) {
        showToast("Enter your email to view orders.", "error");
        return;
    }
    const res = await fetch("/api/orders?email=" + encodeURIComponent(email));
    const data = await res.json();
    const tbody = document.getElementById("customer-orders-body");

    if (data.orders.length === 0) {
        tbody.innerHTML = "<tr><td colspan='4' class='empty-msg'>No orders found for " + email + "</td></tr>";
    } else {
        tbody.innerHTML = data.orders.map(function (o) {
            return "<tr>"
                + "<td><strong>" + o.orderId + "</strong></td>"
                + "<td>" + o.customerName + "</td>"
                + "<td>" + o.paymentMode + "</td>"
                + "<td><strong>Rs. " + o.totalAmount.toFixed(2) + "</strong></td>"
                + "</tr>";
        }).join("");
    }
    document.getElementById("customer-orders-card").classList.remove("hidden");
}

function hideCustomerOrders() {
    document.getElementById("customer-orders-card").classList.add("hidden");
}

async function adminLogin() {
    const username = document.getElementById("admin-user").value.trim();
    const password = document.getElementById("admin-pass").value.trim();

    const params = new URLSearchParams();
    params.append("username", username);
    params.append("password", password);

    const res = await fetch("/api/admin/login", {
        method: "POST",
        body: params
    });
    const data = await res.json();

    if (data.success) {
        adminLoggedIn = true;
        document.getElementById("admin-login-box").classList.add("hidden");
        document.getElementById("admin-dashboard").classList.remove("hidden");
        showToast("Admin login successful!", "success");
        loadAdminDashboard();
    } else {
        showToast(data.error || "Invalid credentials.", "error");
    }
}

function adminLogout() {
    adminLoggedIn = false;
    document.getElementById("admin-login-box").classList.remove("hidden");
    document.getElementById("admin-dashboard").classList.add("hidden");
    document.getElementById("admin-user").value = "";
    document.getElementById("admin-pass").value = "";
    showToast("Logged out of Admin Portal.", "success");
}

async function loadAdminDashboard() {
    await loadProducts();
    const res = await fetch("/api/orders");
    const data = await res.json();

    let totalStock = 0;
    allProducts.forEach(function (p) {
        totalStock += p.stock;
    });

    document.getElementById("kpi-products").textContent = allProducts.length;
    document.getElementById("kpi-stock").textContent = totalStock;
    document.getElementById("kpi-orders").textContent = data.orders.length;
    document.getElementById("kpi-revenue").textContent = "Rs. " + data.totalRevenue.toFixed(2);

    const ordersBody = document.getElementById("admin-orders-body");
    if (data.orders.length === 0) {
        ordersBody.innerHTML = "<tr><td colspan='5' class='empty-msg'>No orders placed yet.</td></tr>";
    } else {
        ordersBody.innerHTML = data.orders.map(function (o) {
            return "<tr>"
                + "<td><strong>" + o.orderId + "</strong></td>"
                + "<td>" + o.customerName + "</td>"
                + "<td>" + o.customerEmail + "</td>"
                + "<td>" + o.paymentMode + "</td>"
                + "<td><strong>Rs. " + o.totalAmount.toFixed(2) + "</strong></td>"
                + "</tr>";
        }).join("");
    }
}

function renderAdminInventory() {
    const tbody = document.getElementById("admin-inventory-body");
    tbody.innerHTML = allProducts.map(function (p) {
        return "<tr>"
            + "<td><strong>" + p.id + "</strong></td>"
            + "<td>" + p.name + "<br><small style='color:#64748b;'>" + p.extraInfo + "</small></td>"
            + "<td>" + p.category + "</td>"
            + "<td>Rs. " + p.finalPrice.toFixed(2) + "</td>"
            + "<td><strong>" + p.stock + "</strong></td>"
            + "<td class='restock-cell'>"
            + "<input id='restock-" + p.id + "' type='number' min='1' value='5'>"
            + "<button class='btn btn-small btn-primary' onclick=\"restockProduct('" + p.id + "')\">+ Add</button>"
            + "</td>"
            + "</tr>";
    }).join("");
}

function updateExtraLabel() {
    const cat = document.getElementById("new-category").value;
    const label = document.getElementById("new-extra-label");
    const input = document.getElementById("new-extra");

    if (cat === "Electronics") {
        label.textContent = "Warranty (Months)";
        input.placeholder = "12";
    } else if (cat === "Clothing") {
        label.textContent = "Size (S / M / L / XL)";
        input.placeholder = "L";
    } else {
        label.textContent = "Expiry Date (YYYY-MM-DD)";
        input.placeholder = "2027-12-31";
    }
}

async function addProduct() {
    const category = document.getElementById("new-category").value;
    const name = document.getElementById("new-name").value.trim();
    const price = document.getElementById("new-price").value.trim();
    const stock = document.getElementById("new-stock").value.trim();
    const extra = document.getElementById("new-extra").value.trim();

    const params = new URLSearchParams();
    params.append("category", category);
    params.append("name", name);
    params.append("price", price);
    params.append("stock", stock);
    params.append("extra", extra);

    const res = await fetch("/api/admin/add-product", {
        method: "POST",
        body: params
    });
    const data = await res.json();

    if (data.success) {
        showToast("Product added with ID: " + data.id, "success");
        document.getElementById("new-name").value = "";
        document.getElementById("new-price").value = "";
        document.getElementById("new-stock").value = "";
        document.getElementById("new-extra").value = "";
        loadAdminDashboard();
    } else {
        showToast(data.error || "Failed to add product.", "error");
    }
}

async function restockProduct(id) {
    const qty = document.getElementById("restock-" + id).value;
    const params = new URLSearchParams();
    params.append("id", id);
    params.append("qty", qty);

    const res = await fetch("/api/admin/restock", {
        method: "POST",
        body: params
    });
    const data = await res.json();

    if (data.success) {
        showToast("Restocked " + id + " by " + qty + " unit(s).", "success");
        loadAdminDashboard();
    } else {
        showToast(data.error || "Restock failed.", "error");
    }
}