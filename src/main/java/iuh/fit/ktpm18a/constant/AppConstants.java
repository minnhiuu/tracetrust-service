package iuh.fit.ktpm18a.constant;

public final class AppConstants {
    private AppConstants() {
        // Restrict instantiation
    }

    // Public Endpoints configuration
    public static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/health",
            "/health",
            "/api/v1/auth/login",
            "/api/v1/auth/verify",
            "/api/v1/auth/refresh",
            "/auth/login",
            "/auth/verify",
            "/auth/refresh",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/public/trace/**",
            "/api/v1/public/trace/**",
            "/public/quality-alerts",
            "/api/v1/public/quality-alerts",
            "/api/v1/signatures/**",
            "/signatures/**"
    };

    // Default API response codes and messages
    public static final int SUCCESS_CODE = 1000;
    public static final String SUCCESS_MESSAGE = "Success";

}
