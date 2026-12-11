(function () {
    function card(product) {
        return `
            <article class="product-card">
                <div class="product-image">${product.imageUrl
                    ? `<img src="${product.imageUrl}" alt="${product.name}">`
                    : "TYRE"}</div>
                <h3>${product.name}</h3>
                <p>${product.brand || ""} ${product.size || ""}</p>
                <strong>₹${Number(product.price).toLocaleString("en-IN")}</strong>
                <div class="card-actions">
                    <a href="product-details.html?id=${product.id}" class="button secondary">Details</a>
                    <button class="button" data-add="${product.id}" ${product.stock < 1 ? "disabled" : ""}>Add to cart</button>
                </div>
            </article>`;
    }

    async function loadProducts() {
        const params = new URLSearchParams(location.search);
        const query = params.get("query") || "";
        const categoryId = params.get("category") || "";
        const [categories, products] = await Promise.all([
            window.BuxiApi.request("/api/categories"),
            window.BuxiApi.request("/api/products?query=" + encodeURIComponent(query) +
                (categoryId ? "&categoryId=" + categoryId : ""))
        ]);

        const categorySelect = document.querySelector("#category-filter");
        if (categorySelect) {
            categorySelect.innerHTML = '<option value="">All categories</option>' +
                categories.map(category => `<option value="${category.id}" ${category.id === categoryId ? "selected" : ""}>${category.name}</option>`).join("");
        }

        const list = document.querySelector("#product-list");
        if (list) {
            list.innerHTML = products.length
                ? products.map(card).join("")
                : '<p class="empty">No products found.</p>';
        }
    }

    async function loadDetails() {
        const id = new URLSearchParams(location.search).get("id");
        if (!id) return;
        const product = await window.BuxiApi.request("/api/products/" + id);
        document.querySelector("#product-details").innerHTML = `
            <div class="details-image">${product.imageUrl ? `<img src="${product.imageUrl}" alt="${product.name}">` : "TYRE"}</div>
            <div>
                <p class="eyebrow">${product.brand || "Tyre"}</p>
                <h1>${product.name}</h1>
                <p>${product.description || ""}</p>
                <p><strong>Size:</strong> ${product.size || "-"}</p>
                <p><strong>Vehicle:</strong> ${product.vehicleType || "-"}</p>
                <h2>₹${Number(product.price).toLocaleString("en-IN")}</h2>
                <button class="button" data-add="${product.id}" ${product.stock < 1 ? "disabled" : ""}>Add to cart</button>
            </div>`;
    }

    async function addToCart(productId) {
        const current = await window.BuxiAuth.requireAuth();
        if (!current) return;
        await window.BuxiApi.request("/api/cart", {
            method: "POST",
            body: { productId, quantity: 1 }
        });
        alert("Added to cart.");
    }

    document.addEventListener("click", event => {
        const button = event.target.closest("[data-add]");
        if (button) addToCart(button.dataset.add).catch(error => alert(error.message));
    });

    document.addEventListener("DOMContentLoaded", () => {
        if (document.querySelector("#product-list")) loadProducts().catch(error => alert(error.message));
        if (document.querySelector("#product-details")) loadDetails().catch(error => alert(error.message));
    });

    document.addEventListener("submit", event => {
        if (event.target.id !== "product-filter") return;
        event.preventDefault();
        const params = new URLSearchParams();
        params.set("query", event.target.query.value);
        if (event.target.category.value) params.set("category", event.target.category.value);
        location.search = params.toString();
    });
})();
