package main.java.com.animemedia.database.models;

import java.io.Serializable;

public class Anime implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String description;
    private String genre;
    private int episodes;
    private double rating;

    // Новые поля для пользовательского взаимодействия
    private boolean isFavorite;
    private int watchedEpisodes;  // сколько эпизодов просмотрено
    private boolean isWatched;     // полностью просмотрено

    public Anime(int id, String title, String description, String genre, int episodes, double rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.episodes = episodes;
        this.rating = rating;
        this.isFavorite = false;
        this.watchedEpisodes = 0;
        this.isWatched = false;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getEpisodes() { return episodes; }
    public void setEpisodes(int episodes) { this.episodes = episodes; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    // Новые геттеры/сеттеры
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public int getWatchedEpisodes() { return watchedEpisodes; }
    public void setWatchedEpisodes(int watchedEpisodes) {
        this.watchedEpisodes = watchedEpisodes;
        this.isWatched = watchedEpisodes >= episodes;
    }

    public boolean isWatched() { return isWatched; }
    public void setWatched(boolean watched) {
        isWatched = watched;
        if (watched) {
            watchedEpisodes = episodes;
        }
    }

    // Добавить просмотренный эпизод
    public void addWatchedEpisode() {
        if (watchedEpisodes < episodes) {
            watchedEpisodes++;
            isWatched = watchedEpisodes >= episodes;
        }
    }

    @Override
    public String toString() {
        return id + ":" + title + ":" + genre + ":" + episodes + ":" + rating;
    }
}