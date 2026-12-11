(function () {
    async function loadCart() {
        await window.BuxiAuth.requireAuth();
        const items = await window.BuxiApi.request("/api/cart");
        const container = document.querySelector("#cart-items");
        if (!container) return;
        if (!items.length) {
            container.innerHTML = '<p class="empty">Your cart is empty.</p>';
            document.querySelector("#cart-total").textContent = "₹0";
            return;
        }
        container.innerHTML = items.map(item => `
            <article class="cart-row">
                <div>
                    <h3>${item.name}</h3>
                    <p>₹${Number(item.price).toLocaleString("en-IN")}</p>
                </div>
                <input type="number" min="1" value="${item.quantity}" data-quantity="${item.productId}">
                <strong>₹${Number(item.lineTotal).toLocaleString("en-IN")}</strong>
                <button class="button danger" data-remove="${item.productId}">Remove</button>
            </article>`).join("");
        const total = items.reduce((sum, item) => sum + Number(item.lineTotal), 0);
        document.querySelector("#cart-total").textContent = "₹" + total.toLocaleString("en-IN");
    }

    document.addEventListener("change", event => {
        const input = event.target.closest("[data-quantity]");
        if (!input) return;
        window.BuxiApi.request("/api/cart/" + input.dataset.quantity, {
            method: "PUT",
            body: { productId: input.dataset.quantity, quantity: Number(input.value) }
        }).then(loadCart).catch(error => alert(error.message));
    });

    document.addEventListener("click", event => {
        const button = event.target.closest("[data-remove]");
        if (!button) return;
        window.BuxiApi.request("/api/cart/" + button.dataset.remove, { method: "DELETE" })
            .then(loadCart).catch(error => alert(error.message));
    });

    document.addEventListener("DOMContentLoaded", () => {
        if (document.querySelector("#cart-items")) loadCart().catch(error => alert(error.message));
    });
})();
