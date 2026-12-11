(function () {
    const supabase = () => window.BuxiSupabase;

    async function session() {
        if (!supabase()) return null;
        const { data, error } = await supabase().auth.getSession();
        if (error) throw error;
        return data.session;
    }

    async function signUp(email, password, fullName) {
        const { data, error } = await supabase().auth.signUp({
            email,
            password,
            options: { data: { full_name: fullName } }
        });
        if (error) throw error;
        if (data.session) {
            await syncProfile(fullName);
        }
        return data;
    }

    async function signIn(email, password) {
        const { data, error } = await supabase().auth.signInWithPassword({ email, password });
        if (error) throw error;
        return data;
    }

    async function signOut() {
        const { error } = await supabase().auth.signOut();
        if (error) throw error;
        location.href = "index.html";
    }

    async function syncProfile(fullName) {
        const current = await session();
        if (!current) return;
        await window.BuxiApi.request("/api/profile", {
            method: "PUT",
            body: { fullName, phone: "" }
        });
    }

    async function requireAuth() {
        const current = await session();
        if (!current) {
            location.href = "login.html";
            return null;
        }
        return current;
    }

    async function updateNavigation() {
        const current = await session();
        document.querySelectorAll("[data-auth]").forEach(element => {
            element.hidden = current ? element.dataset.auth !== "in" : element.dataset.auth !== "out";
        });
    }

    window.BuxiAuth = {
        session,
        signUp,
        signIn,
        signOut,
        syncProfile,
        requireAuth,
        updateNavigation
    };

    document.addEventListener("DOMContentLoaded", updateNavigation);
})();
