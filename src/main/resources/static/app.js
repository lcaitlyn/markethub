const state = {
    user: null,
    page: 0,
    totalPages: 0,
    checkoutKey: null,
};

const $ = (sel) => document.querySelector(sel);

// ---------- API ----------

function csrfToken() {
    const match = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : null;
}

async function api(path, { method = "GET", body, headers = {} } = {}) {
    const opts = { method, headers: { ...headers } };
    if (body !== undefined) {
        opts.headers["Content-Type"] = "application/json";
        opts.body = JSON.stringify(body);
    }
    if (method !== "GET") {
        const token = csrfToken();
        if (token) opts.headers["X-XSRF-TOKEN"] = token;
    }
    const response = await fetch(path, opts);
    if (!response.ok) {
        const text = await response.text();
        const error = new Error(text || `HTTP ${response.status}`);
        error.status = response.status;
        throw error;
    }
    if (response.status === 204) return null;
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

function esc(value) {
    return String(value ?? "").replace(/[&<>"']/g, (c) =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function money(value) {
    return Number(value).toFixed(2) + " ₽";
}

let toastTimer;
function toast(message, isError = false) {
    const el = $("#toast");
    el.textContent = message;
    el.classList.toggle("error", isError);
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 5000);
}

// ---------- Auth ----------

async function init() {
    await api("/api/auth/csrf").catch(() => {});
    try {
        state.user = await api("/api/auth/me");
        showApp();
    } catch {
        showAuth();
    }
}

function showAuth() {
    $("#auth-screen").classList.remove("hidden");
    $("#nav").classList.add("hidden");
    $("#user-block").classList.add("hidden");
    ["tab-catalog", "tab-cart", "tab-orders"].forEach((id) => $("#" + id).classList.add("hidden"));
}

function showApp() {
    $("#auth-screen").classList.add("hidden");
    $("#nav").classList.remove("hidden");
    $("#user-block").classList.remove("hidden");
    $("#user-name").textContent = state.user.name || state.user.email;
    switchTab("catalog");
}

function showRegister() {
    $("#register-card").classList.remove("hidden");
}

async function login() {
    try {
        await api("/api/auth/login", {
            method: "POST",
            body: { email: $("#login-email").value, password: $("#login-password").value },
        });
        state.user = await api("/api/auth/me");
        showApp();
    } catch (e) {
        toast("Не удалось войти: " + e.message, true);
    }
}

async function register() {
    try {
        await api("/api/auth/register", {
            method: "POST",
            body: {
                name: $("#reg-name").value,
                email: $("#reg-email").value,
                password: $("#reg-password").value,
            },
        });
        toast("Регистрация успешна, теперь войди");
    } catch (e) {
        toast("Ошибка регистрации: " + e.message, true);
    }
}

async function logout() {
    await api("/api/auth/logout", { method: "POST" }).catch(() => {});
    state.user = null;
    sessionStorage.removeItem("checkoutKey");
    showAuth();
}

// ---------- Tabs ----------

function switchTab(name) {
    ["catalog", "cart", "orders", "seller"].forEach((tab) => {
        $("#tab-" + tab).classList.toggle("hidden", tab !== name);
        document.querySelectorAll(`.nav-btn[data-tab="${tab}"]`)
            .forEach((b) => b.classList.toggle("active", tab === name));
    });
    if (name === "catalog") loadCatalog(state.page);
    if (name === "cart") loadCart();
    if (name === "orders") loadCheckouts();
    if (name === "seller") loadSeller();
}

// ---------- Catalog ----------

async function loadCatalog(page) {
    try {
        const data = await api(`/api/products?page=${Math.max(0, page)}&size=9`);
        state.page = data.number;
        state.totalPages = data.totalPages;
        $("#page-info").textContent = `Страница ${data.number + 1} из ${Math.max(1, data.totalPages)}`;
        $("#catalog-grid").innerHTML = data.content.map((p) => {
            const available = p.availableQuantity ?? 0;
            const stockLabel = available > 0
                ? `<span class="stock">В наличии: ${available}</span>`
                : `<span class="stock out">Нет в наличии</span>`;
            return `
            <div class="card product-card">
                <h3>${esc(p.name)}</h3>
                <div class="shop">${esc(p.shopName)} · ${esc(p.categoryName)}</div>
                <div class="price">${money(p.price)}</div>
                ${stockLabel}
                <p class="muted">${esc(p.description ?? "")}</p>
                <button class="btn btn-primary" onclick="addToCart(${p.id})" ${available === 0 ? "disabled" : ""}>
                    В корзину
                </button>
            </div>`;
        }).join("") || "<p class='muted'>Товаров пока нет.</p>";
    } catch (e) {
        toast("Ошибка каталога: " + e.message, true);
    }
}

async function addToCart(productId) {
    try {
        await api("/api/cart/items", { method: "POST", body: { productId, quantity: 1 } });
        toast("Добавлено в корзину");
        refreshCartBadge();
    } catch (e) {
        toast("Не добавилось: " + e.message, true);
    }
}

// ---------- Cart ----------

async function loadCart() {
    try {
        const cart = await api("/api/cart");
        renderCart(cart);
    } catch (e) {
        toast("Ошибка корзины: " + e.message, true);
    }
}

function renderCart(cart) {
    const items = cart?.items ?? [];
    updateCartBadge(items.reduce((sum, i) => sum + i.quantity, 0));

    if (items.length === 0) {
        $("#cart-content").innerHTML = "<p class='muted'>Корзина пуста. Иди в каталог.</p>";
        $("#checkout-panel").classList.add("hidden");
        return;
    }

    $("#cart-content").innerHTML = items.map((i) => {
        const atLimit = i.availableQuantity != null && i.quantity >= i.availableQuantity;
        return `
        <div class="cart-row">
            <span class="name">${esc(i.productName)}</span>
            <span>${money(i.price)}</span>
            <span class="qty">
                <button class="btn" onclick="changeQty(${i.id}, ${i.quantity - 1})">−</button>
                <b>${i.quantity}</b>
                <button class="btn" onclick="changeQty(${i.id}, ${i.quantity + 1})" ${atLimit ? "disabled" : ""}>+</button>
            </span>
            <span class="muted">из ${i.availableQuantity ?? "?"}</span>
            <span>${money(i.totalPrice)}</span>
            <button class="btn btn-danger btn-small" onclick="removeItem(${i.id})">✕</button>
        </div>`;
    }).join("") + `
        <div class="cart-total">Итого: ${money(cart.totalPrice)}</div>
        <button class="btn btn-primary" onclick="openCheckout()">Оформить заказ</button>
    `;
}

async function changeQty(itemId, quantity) {
    if (quantity <= 0) return removeItem(itemId);
    try {
        await api(`/api/cart/items/${itemId}`, { method: "PATCH", body: { quantity } });
        loadCart();
    } catch (e) {
        toast("Не получилось: " + e.message, true);
    }
}

async function removeItem(itemId) {
    try {
        await api(`/api/cart/items/${itemId}`, { method: "DELETE" });
        loadCart();
    } catch (e) {
        toast("Не удалилось: " + e.message, true);
    }
}

async function refreshCartBadge() {
    try {
        const cart = await api("/api/cart");
        updateCartBadge((cart?.items ?? []).reduce((sum, i) => sum + i.quantity, 0));
    } catch { /* не критично */ }
}

function updateCartBadge(count) {
    const badge = $("#cart-badge");
    badge.textContent = count;
    badge.classList.toggle("hidden", count === 0);
}

// ---------- Checkout ----------

async function openCheckout() {
    // Ключ живёт в sessionStorage: F5 на странице оформления -> тот же ключ -> replay
    state.checkoutKey = sessionStorage.getItem("checkoutKey");
    if (!state.checkoutKey) {
        state.checkoutKey = crypto.randomUUID();
        sessionStorage.setItem("checkoutKey", state.checkoutKey);
    }
    $("#idem-key").textContent = state.checkoutKey;
    $("#checkout-panel").classList.remove("hidden");
    await loadAddresses();
}

async function loadAddresses() {
    try {
        const page = await api("/api/address?size=50");
        const select = $("#address-select");
        select.innerHTML = page.content.map((a) =>
            `<option value="${a.id}">${esc(a.country)}, ${esc(a.city)}, ${esc(a.street)}, ${esc(a.zipCode)}</option>`
        ).join("");
        if (page.content.length === 0) {
            select.innerHTML = "<option value=''>— сначала добавь адрес —</option>";
        }
    } catch (e) {
        toast("Ошибка адресов: " + e.message, true);
    }
}

async function createAddress() {
    try {
        await api("/api/address", {
            method: "POST",
            body: {
                country: $("#addr-country").value,
                city: $("#addr-city").value,
                street: $("#addr-street").value,
                zipCode: $("#addr-zip").value,
                isDefault: false,
            },
        });
        toast("Адрес добавлен");
        loadAddresses();
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}

async function confirmCheckout() {
    const addressId = Number($("#address-select").value);
    if (!addressId) return toast("Выбери адрес", true);

    const button = $("#confirm-checkout-btn");
    button.disabled = true;
    try {
        const checkout = await api("/api/checkout", {
            method: "POST",
            headers: { "Idempotency-Key": state.checkoutKey },
            body: { addressId },
        });
        sessionStorage.removeItem("checkoutKey");
        state.checkoutKey = null;
        $("#checkout-panel").classList.add("hidden");
        toast(`Checkout #${checkout.id} создан, заказов: ${checkout.orders.length}. Живёт 15 минут.`);
        refreshCartBadge();
        switchTab("orders");
    } catch (e) {
        toast("Ошибка оформления: " + e.message, true);
    } finally {
        button.disabled = false;
    }
}

// ---------- Orders (checkouts) ----------

async function loadCheckouts() {
    try {
        const checkouts = await api("/api/checkout");
        renderCheckouts(checkouts);
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}

function renderCheckouts(checkouts) {
    if (!checkouts || checkouts.length === 0) {
        $("#orders-list").innerHTML = "<p class='muted'>Заказов пока нет.</p>";
        return;
    }
    $("#orders-list").innerHTML = checkouts.map((c) => {
        const pending = c.status === "PENDING_PAYMENT";
        const address = c.addressResponse
            ? `${esc(c.addressResponse.city)}, ${esc(c.addressResponse.street)}`
            : "";
        const ordersHtml = (c.orders ?? []).map((o) => `
            <div class="order-items">
                Заказ #${o.id} (продавец ${o.sellerId}) — ${money(o.totalAmount)}
                <ul>
                    ${(o.orderItems ?? []).map((i) =>
                        `<li>${esc(i.productName)} × ${i.quantity} = ${money(i.lineTotal)}</li>`).join("")}
                </ul>
            </div>
        `).join("");
        return `
            <div class="card order-card">
                <div class="order-head">
                    <b>Checkout #${c.id}</b>
                    <span class="status status-${c.status}">${c.status}</span>
                    <span class="muted">${address}</span>
                    <span class="muted">до ${new Date(c.expiresAt).toLocaleTimeString()}</span>
                    <span class="total">${money(c.totalAmount)}</span>
                </div>
                ${ordersHtml}
                ${pending ? `
                    <div class="order-actions">
                        <button class="btn btn-primary" onclick="payCheckout(${c.id})">Оплатить</button>
                        <button class="btn btn-danger" onclick="cancelCheckout(${c.id})">Отменить</button>
                    </div>` : ""}
            </div>
        `;
    }).join("");
}

async function payCheckout(id) {
    try {
        const payment = await api(`/api/checkout/${id}/pay`, { method: "POST" });
        toast(`Оплата #${payment.id}: ${payment.paymentStatus}, ${money(payment.amount)}`);
        loadCheckouts();
    } catch (e) {
        toast("Оплата не прошла: " + e.message, true);
        loadCheckouts();
    }
}

async function cancelCheckout(id) {
    try {
        await api(`/api/checkout/${id}/cancel`, { method: "POST" });
        toast(`Checkout #${id} отменён, сток возвращён`);
        loadCheckouts();
    } catch (e) {
        toast("Отмена не прошла: " + e.message, true);
        loadCheckouts();
    }
}

init();

// ---------- Seller ----------

const sellerState = { editingProductId: null, products: [] };

async function loadSeller() {
    try {
        const profile = await api("/api/seller/profile");
        $("#seller-register").classList.add("hidden");
        $("#seller-cabinet").classList.remove("hidden");
        $("#seller-shop-name").textContent = profile.name ?? profile.shopName ?? "";
        $("#seller-shop-description").textContent = profile.description ?? "";
        await loadCategories();
        loadSellerProducts();
        loadSellerOrders();
    } catch (e) {
        if (e.status === 404) {
            $("#seller-cabinet").classList.add("hidden");
            $("#seller-register").classList.remove("hidden");
        } else {
            toast("Ошибка: " + e.message, true);
        }
    }
}

async function becomeSeller() {
    try {
        await api("/api/seller/create", {
            method: "POST",
            body: { shopName: $("#shop-name").value, description: $("#shop-description").value },
        });
        toast("Магазин создан");
        loadSeller();
    } catch (e) {
        toast("Не получилось: " + e.message, true);
    }
}

function toggleProfileEdit() {
    $("#edit-shop-name").value = $("#seller-shop-name").textContent;
    $("#edit-shop-description").value = $("#seller-shop-description").textContent;
    $("#profile-edit").classList.toggle("hidden");
}

async function saveProfile() {
    try {
        await api("/api/seller/profile", {
            method: "PATCH",
            body: { shopName: $("#edit-shop-name").value, description: $("#edit-shop-description").value },
        });
        toast("Профиль обновлён");
        $("#profile-edit").classList.add("hidden");
        loadSeller();
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}

async function loadCategories() {
    try {
        const categories = await api("/api/categories");
        $("#prod-category").innerHTML = categories.map((c) =>
            `<option value="${c.id}">${esc(c.name)}</option>`).join("");
    } catch (e) {
        toast("Не загрузились категории: " + e.message, true);
    }
}

async function loadSellerProducts() {
    try {
        sellerState.products = await api("/api/seller/products") ?? [];
        $("#seller-products").innerHTML = sellerState.products.map((p) => `
            <div class="cart-row">
                <span class="name">${esc(p.name)} <span class="muted">(${esc(p.sku)})</span></span>
                <span>${money(p.price)}</span>
                <span class="muted">доступно: ${p.availableQuantity}</span>
                <span class="status status-${p.status === "ACTIVE" ? "PAID" : "EXPIRED"}">${p.status}</span>
                <button class="btn btn-small" onclick="editProduct(${p.id})">✎</button>
                <button class="btn btn-danger btn-small" onclick="deleteProduct(${p.id})">✕</button>
            </div>
        `).join("") || "<p class='muted'>Товаров пока нет — добавь первый.</p>";
    } catch (e) {
        toast("Ошибка товаров: " + e.message, true);
    }
}

function editProduct(id) {
    const p = sellerState.products.find((x) => x.id === id);
    if (!p) return;
    sellerState.editingProductId = id;
    $("#product-form-title").textContent = `Редактирование: ${p.name}`;
    $("#prod-name").value = p.name;
    $("#prod-sku").value = p.sku;
    $("#prod-description").value = p.description ?? "";
    $("#prod-price").value = p.price;
    $("#prod-stock").value = "";
    $("#prod-status").value = p.status;
    $("#prod-cancel-edit").classList.remove("hidden");
    $("#product-form-card").scrollIntoView({ behavior: "smooth" });
}

function resetProductForm() {
    sellerState.editingProductId = null;
    $("#product-form-title").textContent = "Новый товар";
    ["prod-name", "prod-sku", "prod-description", "prod-price", "prod-stock"].forEach((id) => $("#" + id).value = "");
    $("#prod-cancel-edit").classList.add("hidden");
}

async function saveProduct() {
    const body = {
        categoryId: Number($("#prod-category").value),
        name: $("#prod-name").value,
        sku: $("#prod-sku").value,
        description: $("#prod-description").value,
        stockQuantity: Number($("#prod-stock").value),
        price: Number($("#prod-price").value),
        status: $("#prod-status").value,
    };
    if (!body.stockQuantity && body.stockQuantity !== 0) return toast("Укажи остаток на складе", true);
    try {
        if (sellerState.editingProductId) {
            await api(`/api/seller/products/${sellerState.editingProductId}`, { method: "PATCH", body });
            toast("Товар обновлён");
        } else {
            await api("/api/seller/products/create", { method: "POST", body });
            toast("Товар создан");
        }
        resetProductForm();
        loadSellerProducts();
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}

async function deleteProduct(id) {
    try {
        await api(`/api/seller/products/${id}`, { method: "DELETE" });
        toast("Товар удалён");
        loadSellerProducts();
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}

async function loadSellerOrders() {
    try {
        const page = await api("/api/sellers/orders?size=20");
        const statuses = ["PENDING_PAYMENT", "PAID", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"];
        $("#seller-orders").innerHTML = (page.content ?? []).map((o) => `
            <div class="card order-card">
                <div class="order-head">
                    <b>Заказ #${o.id}</b>
                    <span class="status status-${o.orderStatus}">${o.orderStatus}</span>
                    <span class="muted">${new Date(o.createdAt).toLocaleString()}</span>
                    <span class="total">${money(o.totalAmount)}</span>
                </div>
                <div class="order-items">
                    <ul>${(o.orderItems ?? []).map((i) =>
                        `<li>${esc(i.productName)} × ${i.quantity} = ${money(i.lineTotal)}</li>`).join("")}</ul>
                </div>
                <div class="order-actions">
                    <select id="order-status-${o.id}" style="width:auto">
                        ${statuses.map((s) =>
                            `<option value="${s}" ${s === o.orderStatus ? "selected" : ""}>${s}</option>`).join("")}
                    </select>
                    <button class="btn btn-small" onclick="updateOrderStatus(${o.id})">Применить</button>
                </div>
            </div>
        `).join("") || "<p class='muted'>Заказов пока нет.</p>";
    } catch (e) {
        toast("Ошибка заказов: " + e.message, true);
    }
}

async function updateOrderStatus(orderId) {
    const status = $(`#order-status-${orderId}`).value;
    try {
        await api(`/api/sellers/orders/${orderId}/status`, { method: "PATCH", body: status });
        toast(`Заказ #${orderId} → ${status}`);
        loadSellerOrders();
    } catch (e) {
        toast("Ошибка: " + e.message, true);
    }
}
