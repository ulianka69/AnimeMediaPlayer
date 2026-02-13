package main.java.com.animemedia.database.models;

import java.util.ArrayList;
import java.util.List;

public class User {
    private int id;
    private String username;
    private String password;
    private String displayName;
    private String email;
    private List<Integer> favoriteAnimeIds;

    // Основной конструктор
    public User(int id, String username, String password, String displayName, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.email = email;
        this.favoriteAnimeIds = new ArrayList<>();
    }

    // Геттеры (ВАЖНО: должны быть public!)
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getDisplayName() { return displayName; }
    public String getEmail() { return email; }
    public List<Integer> getFavoriteAnimeIds() { return favoriteAnimeIds; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "User{username='" + username + "', displayName='" + displayName + "'}";
    }
}