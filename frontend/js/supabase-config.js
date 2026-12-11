(function () {

    window.BUXI_CONFIG = {
        supabaseUrl: "https://nqulyyljcfqgkvntwegb.supabase.co",

        supabaseAnonKey: "sb_publishable_evfvEe5zL56w_XVEl1xfSw_RdQ-qmtr",

        apiBaseUrl: "http://localhost:8080",

        paymentProofBucket: "payment-proofs"
    };

    if (!window.supabase) {
        console.error("Supabase CDN is not loaded.");
        return;
    }

    window.BuxiSupabase = window.supabase.createClient(
        window.BUXI_CONFIG.supabaseUrl,
        window.BUXI_CONFIG.supabaseAnonKey
    );

    console.log("Buxi-TyreMart Supabase initialized successfully!");

})();