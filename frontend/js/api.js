(function () {
    async function request(path, options = {}) {
        const headers = new Headers(options.headers || {});
        headers.set("Content-Type", "application/json");

        if (window.BuxiSupabase) {
            const { data } = await window.BuxiSupabase.auth.getSession();
            if (data.session) {
                headers.set("Authorization", "Bearer " + data.session.access_token);
            }
        }

        const response = await fetch(window.BUXI_CONFIG.apiBaseUrl + path, {
            ...options,
            headers,
            body: options.body && typeof options.body !== "string"
                ? JSON.stringify(options.body)
                : options.body
        });

        if (!response.ok) {
            let message = "Request failed";
            try {
                const payload = await response.json();
                message = payload.error || message;
            } catch (_) {
                message = response.statusText || message;
            }
            throw new Error(message);
        }

        if (response.status === 204) return null;
        return response.json();
    }

    window.BuxiApi = { request };
})();
