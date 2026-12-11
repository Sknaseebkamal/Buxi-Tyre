(function () {
    const escapeHtml = value => String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#039;"
    })[character]);

    async function ensureAdmin() {
        const current = await window.BuxiAuth.requireAuth();
        if (!current) return false;
        const metadata = current.user.app_metadata || {};
        if (metadata.role !== "admin") {
            alert("Administrator access required.");
            location.href = "../index.html";
            return false;
        }
        return true;
    }

    async function dashboard() {
        const data = await window.BuxiApi.request("/api/admin/dashboard");
        document.querySelector("#customer-count").textContent = data.customers;
        document.querySelector("#product-count").textContent = data.products;
        document.querySelector("#order-count").textContent = data.orders;
        document.querySelector("#pending-payments").textContent = data.pendingPayments;
        document.querySelector("#sales-total").textContent = "₹" + Number(data.sales).toLocaleString("en-IN");
    }

    async function products() {
        const [items, categories] = await Promise.all([
            window.BuxiApi.request("/api/admin/products"),
            window.BuxiApi.request("/api/admin/categories")
        ]);
        const categorySelect = document.querySelector("#category");
        if (categorySelect) {
            categorySelect.innerHTML = categories.map(category =>
                `<option value="${category.id}">${escapeHtml(category.name)}</option>`).join("");
        }
        document.querySelector("#admin-product-list").innerHTML = items.map(product => `
            <tr>
                <td>${escapeHtml(product.name)}</td>
                <td>${escapeHtml(product.brand || "")}</td>
                <td>₹${Number(product.price).toLocaleString("en-IN")}</td>
                <td>${product.stock}</td>
                <td>${product.active ? "Active" : "Inactive"}</td>
                <td><button class="button danger" data-delete-product="${product.id}">Deactivate</button></td>
            </tr>`).join("");
    }

    async function categories() {
        const items = await window.BuxiApi.request("/api/admin/categories");
        document.querySelector("#admin-category-list").innerHTML = items.map(category => `
            <tr>
                <td>${escapeHtml(category.name)}</td>
                <td>${escapeHtml(category.slug)}</td>
                <td>${category.active ? "Active" : "Inactive"}</td>
                <td><button class="button danger" data-delete-category="${category.id}">Deactivate</button></td>
            </tr>`).join("");
    }

    async function orders() {
        const items = await window.BuxiApi.request("/api/admin/orders");
        document.querySelector("#admin-order-list").innerHTML = items.map(order => `
            <tr>
                <td>${escapeHtml(order.orderNumber)}</td>
                <td>${escapeHtml(order.paymentMethod)}</td>
                <td>₹${Number(order.total).toLocaleString("en-IN")}</td>
                <td>
                    <select data-order-status="${order.id}">
                        ${["PLACED", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED", "REJECTED"]
                            .map(status => `<option ${status === order.status ? "selected" : ""}>${status}</option>`).join("")}
                    </select>
                </td>
            </tr>`).join("");
    }

    async function customers() {
        const items = await window.BuxiApi.request("/api/admin/customers");
        document.querySelector("#admin-customer-list").innerHTML = items.map(profile => `
            <tr>
                <td>${escapeHtml(profile.fullName)}</td>
                <td>${escapeHtml(profile.phone || "")}</td>
                <td>${escapeHtml(profile.role)}</td>
            </tr>`).join("");
    }

    async function payments() {
        const items = await window.BuxiApi.request("/api/admin/payments");
        document.querySelector("#admin-payment-list").innerHTML = items.map(payment => `
            <tr>
                <td>${payment.orderId}</td>
                <td>${escapeHtml(payment.method)}</td>
                <td>${escapeHtml(payment.utr || "")}</td>
                <td>${payment.proofUrl ? `<span data-proof="${escapeHtml(payment.proofUrl)}">Loading proof...</span>` : "-"}</td>
                <td>${escapeHtml(payment.status)}</td>
                <td>
                    <button class="button" data-verify="${payment.orderId}" data-status="VERIFIED">Verify</button>
                    <button class="button danger" data-verify="${payment.orderId}" data-status="REJECTED">Reject</button>
                    ${payment.method === "COD"
                        ? `<button class="button" data-verify="${payment.orderId}" data-status="COLLECTED">Mark collected</button>`
                        : ""}
                </td>
            </tr>`).join("");
        document.querySelectorAll("[data-proof]").forEach(async element => {
            const { data, error } = await window.BuxiSupabase.storage
                .from(window.BUXI_CONFIG.paymentProofBucket)
                .createSignedUrl(element.dataset.proof, 3600);
            element.innerHTML = error
                ? "Unavailable"
                : `<a href="${data.signedUrl}" target="_blank" rel="noopener">Proof</a>`;
        });
    }

    async function paymentSettings() {
        const settings = await window.BuxiApi.request("/api/admin/payment-settings");
        const form = document.querySelector("#payment-settings-form");
        if (!form) return;
        form.upiId.value = settings.upiId || "";
        form.payeeName.value = settings.payeeName || "";
        form.instructions.value = settings.instructions || "";
        form.active.checked = settings.active;
    }

    async function inventory() {
        const items = await window.BuxiApi.request("/api/admin/products");
        document.querySelector("#inventory-list").innerHTML = items.map(product => `
            <tr>
                <td>${escapeHtml(product.name)}</td>
                <td>${product.stock}</td>
                <td>${product.lowStockThreshold}</td>
                <td>${product.stock <= product.lowStockThreshold ? "Low" : "OK"}</td>
            </tr>`).join("");
    }

    async function init() {
        if (!(await ensureAdmin())) return;
        const page = document.body.dataset.adminPage;
        const loaders = { dashboard, products, categories, orders, customers, payments, "payment-settings": paymentSettings, inventory };
        if (loaders[page]) loaders[page]().catch(error => alert(error.message));
    }

    document.addEventListener("submit", event => {
        const form = event.target;
        if (form.id === "product-form") {
            event.preventDefault();
            window.BuxiApi.request("/api/admin/products", {
                method: "POST",
                body: {
                    categoryId: form.category.value || null,
                    name: form.name.value,
                    slug: form.slug.value,
                    brand: form.brand.value,
                    description: form.description.value,
                    size: form.size.value,
                    vehicleType: form.vehicleType.value,
                    price: Number(form.price.value),
                    stock: Number(form.stock.value),
                    lowStockThreshold: Number(form.lowStockThreshold.value),
                    imageUrl: form.imageUrl.value,
                    active: true
                }
            }).then(products).catch(error => alert(error.message));
        }
        if (form.id === "category-form") {
            event.preventDefault();
            window.BuxiApi.request("/api/admin/categories", {
                method: "POST",
                body: { name: form.name.value, slug: form.slug.value, description: form.description.value, active: true }
            }).then(categories).catch(error => alert(error.message));
        }
        if (form.id === "payment-settings-form") {
            event.preventDefault();
            window.BuxiApi.request("/api/admin/payment-settings", {
                method: "PUT",
                body: {
                    upiId: form.upiId.value,
                    payeeName: form.payeeName.value,
                    instructions: form.instructions.value,
                    active: form.active.checked
                }
            }).then(() => alert("Payment settings saved.")).catch(error => alert(error.message));
        }
    });

    document.addEventListener("change", event => {
        const select = event.target.closest("[data-order-status]");
        if (!select) return;
        window.BuxiApi.request("/api/admin/orders/" + select.dataset.orderStatus + "/status", {
            method: "PATCH",
            body: { status: select.value }
        }).catch(error => alert(error.message));
    });

    document.addEventListener("click", event => {
        const deleteProduct = event.target.closest("[data-delete-product]");
        if (deleteProduct) {
            window.BuxiApi.request("/api/admin/products/" + deleteProduct.dataset.deleteProduct, { method: "DELETE" })
                .then(products).catch(error => alert(error.message));
        }
        const deleteCategory = event.target.closest("[data-delete-category]");
        if (deleteCategory) {
            window.BuxiApi.request("/api/admin/categories/" + deleteCategory.dataset.deleteCategory, { method: "DELETE" })
                .then(categories).catch(error => alert(error.message));
        }
        const verify = event.target.closest("[data-verify]");
        if (verify) {
            window.BuxiApi.request("/api/admin/payments/" + verify.dataset.verify, {
                method: "PATCH",
                body: { status: verify.dataset.status, rejectionReason: verify.dataset.status === "REJECTED" ? "Rejected by admin" : null }
            }).then(payments).catch(error => alert(error.message));
        }
    });

    document.addEventListener("DOMContentLoaded", init);
})();
