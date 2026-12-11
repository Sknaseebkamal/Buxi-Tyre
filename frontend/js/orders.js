(function () {
    async function loadOrders() {
        await window.BuxiAuth.requireAuth();
        const orders = await window.BuxiApi.request("/api/orders");
        const container = document.querySelector("#orders-list");
        container.innerHTML = orders.length ? orders.map(view => `
            <article class="order-card">
                <h3>${view.order.orderNumber}</h3>
                <p>Status: <strong>${view.order.status}</strong></p>
                <p>Payment: ${view.order.paymentMethod}</p>
                <p>Total: ₹${Number(view.order.total).toLocaleString("en-IN")}</p>
                <ul>${view.items.map(item => `<li>${item.productName} × ${item.quantity}</li>`).join("")}</ul>
            </article>`).join("") : '<p class="empty">No orders yet.</p>';
    }

    document.addEventListener("DOMContentLoaded", () => {
        if (document.querySelector("#orders-list")) loadOrders().catch(error => alert(error.message));
    });
})();
