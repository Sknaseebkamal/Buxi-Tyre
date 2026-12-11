(function () {
    async function loadCheckout() {
        await window.BuxiAuth.requireAuth();
        const [addresses, settings, cart] = await Promise.all([
            window.BuxiApi.request("/api/profile/addresses"),
            window.BuxiApi.request("/api/payment-settings"),
            window.BuxiApi.request("/api/cart")
        ]);

        const addressSelect = document.querySelector("#address");
        addressSelect.innerHTML = addresses.map(address =>
            `<option value="${address.id}">${address.recipientName}, ${address.line1}, ${address.city}</option>`
        ).join("");
        document.querySelector("#upi-details").textContent =
            settings.upiId ? `UPI ID: ${settings.upiId} — ${settings.instructions || ""}` : "UPI unavailable";

        const total = cart.reduce((sum, item) => sum + Number(item.lineTotal), 0);
        document.querySelector("#checkout-total").textContent = "₹" + total.toLocaleString("en-IN");
    }

    async function uploadProof(file) {
        if (!file) return null;
        const current = await window.BuxiAuth.session();
        if (!current) throw new Error("Authentication required");
        const name = "payment-" + Date.now() + "-" + file.name.replace(/[^a-zA-Z0-9.-]/g, "-");
        const path = current.user.id + "/" + name;
        const { error } = await window.BuxiSupabase.storage
            .from(window.BUXI_CONFIG.paymentProofBucket)
            .upload(path, file, { cacheControl: "3600", upsert: false });
        if (error) throw error;
        return path;
    }

    async function placeOrder(event) {
        event.preventDefault();
        const form = event.currentTarget;
        const paymentMethod = form.paymentMethod.value;
        const proofUrl = await uploadProof(form.proof.files[0]);
        const order = await window.BuxiApi.request("/api/orders", {
            method: "POST",
            body: {
                addressId: form.address.value,
                paymentMethod,
                utr: form.utr.value || null,
                proofUrl,
                notes: form.notes.value || null
            }
        });
        alert("Order placed: " + order.orderNumber);
        location.href = "my-orders.html";
    }

    document.addEventListener("DOMContentLoaded", () => {
        if (document.querySelector("#checkout-form")) {
            loadCheckout().catch(error => alert(error.message));
            document.querySelector("#checkout-form").addEventListener("submit", placeOrder);
        }
    });
})();
