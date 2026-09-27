package e_commerce.com.util;

public final class Constants {

    private Constants() {}

    public static final String API_BASE = "/api";
    public static final String AUTH_WHITELIST = "/api/auth/**";
    public static final String JWT_HEADER = "Authorization";
    public static final String JWT_PREFIX = "Bearer ";
    public static final long JWT_EXPIRATION_MS = 86400000L; // 24 hours
}
