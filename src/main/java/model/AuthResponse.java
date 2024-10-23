package model;

public class AuthResponse {
    private String token;
    private UserTO user;

    public AuthResponse() {
    }

    public AuthResponse(String token, UserTO user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserTO getUser() {
        return user;
    }

    public void setUser(UserTO user) {
        this.user = user;
    }
}