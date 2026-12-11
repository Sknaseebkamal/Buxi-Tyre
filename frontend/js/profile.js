(function () {
    async function loadProfile() {
        await window.BuxiAuth.requireAuth();
        const [profile, addresses] = await Promise.all([
            window.BuxiApi.request("/api/profile"),
            window.BuxiApi.request("/api/profile/addresses")
        ]);
        const form = document.querySelector("#profile-form");
        form.fullName.value = profile.fullName || "";
        form.phone.value = profile.phone || "";
        document.querySelector("#address-list").innerHTML = addresses.map(address =>
            `<li>${address.recipientName}, ${address.line1}, ${address.city}</li>`).join("");
    }

    document.addEventListener("submit", event => {
        if (event.target.id === "profile-form") {
            event.preventDefault();
            window.BuxiApi.request("/api/profile", {
                method: "PUT",
                body: { fullName: event.target.fullName.value, phone: event.target.phone.value }
            }).then(() => alert("Profile saved.")).catch(error => alert(error.message));
        }
        if (event.target.id === "address-form") {
            event.preventDefault();
            window.BuxiApi.request("/api/profile/addresses", {
                method: "POST",
                body: {
                    label: event.target.label.value,
                    recipientName: event.target.recipientName.value,
                    phone: event.target.phone.value,
                    line1: event.target.line1.value,
                    line2: event.target.line2.value,
                    city: event.target.city.value,
                    state: event.target.state.value,
                    postalCode: event.target.postalCode.value,
                    country: event.target.country.value,
                    isDefault: event.target.isDefault.checked
                }
            }).then(() => {
                alert("Address added.");
                loadProfile();
            }).catch(error => alert(error.message));
        }
    });

    document.addEventListener("DOMContentLoaded", () => {
        if (document.querySelector("#profile-form")) loadProfile().catch(error => alert(error.message));
    });
})();
