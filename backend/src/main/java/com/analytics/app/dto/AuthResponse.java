package com.analytics.app.dto;

public class AuthResponse {
    private String token;
    private Long userId;
    private String email;
    private String name;

    public AuthResponse() {}

    public AuthResponse(String token, Long userId, String email, String name) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.name = name;
    }

    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public static class AuthResponseBuilder {
        private String token;
        private Long userId;
        private String email;
        private String name;

        public AuthResponseBuilder token(String token) { this.token = token; return this; }
        public AuthResponseBuilder userId(Long userId) { this.userId = userId; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder name(String name) { this.name = name; return this; }

        public AuthResponse build() {
            return new AuthResponse(token, userId, email, name);
        }
    }
}
