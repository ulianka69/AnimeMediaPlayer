package main.java.com.animemedia.database;

import main.java.com.animemedia.database.models.Anime;
import main.java.com.animemedia.database.models.User;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static DataManager instance;
    private List<Anime> animeList;
    private List<User> userList;
    private User currentUser;

    private DataManager() {
        System.out.println("=== DataManager: Конструктор (hash: " + System.identityHashCode(this) + ") ===");
        animeList = new ArrayList<>();
        userList = new ArrayList<>();
        currentUser = null;
        loadTestData();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            System.out.println("=== DataManager: СОЗДАЁМ НОВЫЙ ЭКЗЕМПЛЯР ===");
            instance = new DataManager();
        } else {
            System.out.println("=== DataManager: ВОЗВРАЩАЕМ СУЩЕСТВУЮЩИЙ (hash: " +
                              System.identityHashCode(instance) + ") ===");
        }
        return instance;
    }

    private void loadTestData() {
        System.out.println("=== DataManager: Загрузка тестовых данных ===");
        loadTestUsers();
        loadAnimeData();
    }

    private void loadTestUsers() {
        System.out.println("Загрузка пользователей...");
        userList.clear();

        User admin = new User(1, "admin", "admin123", "Администратор", "admin@animemedia.com");
        User user = new User(2, "user", "user123", "Обычный пользователь", "user@animemedia.com");
        User test = new User(3, "test", "test123", "Тестовый аккаунт", "test@animemedia.com");

        userList.add(admin);
        userList.add(user);
        userList.add(test);

        System.out.println("Добавлено пользователей: " + userList.size());
        for (User u : userList) {
            System.out.println("  - " + u.getUsername() + " : " + u.getPassword());
        }
    }

    public void loadAnimeData() {
        animeList.clear();

        animeList.add(new Anime(1, "Наруто",
            "История о ниндзя, который мечтает стать Хокаге", "Экшен", 220, 8.7));
        animeList.add(new Anime(2, "Атака титанов",
            "Борьба человечества против гигантских титанов", "Драма", 75, 9.0));
        animeList.add(new Anime(3, "Ван Пис",
            "Приключения Луффи и его команды в поисках One Piece", "Экшен", 1000, 8.8));
        animeList.add(new Anime(4, "Магическая битва",
            "Юджи Итадори вступает в мир магии и проклятий", "Сверхъестественное", 24, 8.6));
        animeList.add(new Anime(5, "Демон-убийца",
            "Танджиро ищет способ вернуть сестру-демона обратно в человека", "Экшен", 26, 8.7));

        System.out.println("Загружено аниме: " + animeList.size());
    }

    // ============ АУТЕНТИФИКАЦИЯ ============

    public User authenticateUser(String username, String password) {
        System.out.println("\n=== DataManager.authenticateUser() (instance hash: " +
                          System.identityHashCode(this) + ") ===");
        System.out.println("Поиск пользователя: '" + username + "'");
        System.out.println("Пароль (длина): " + password.length());
        System.out.println("Всего пользователей в системе: " + userList.size());

        for (User user : userList) {
            boolean usernameMatch = user.getUsername().equals(username);
            boolean passwordMatch = user.getPassword().equals(password);

            System.out.println("Сравниваю: username '" + username + "' == '" +
                             user.getUsername() + "' ? " + usernameMatch);
            System.out.println("Сравниваю: password '" + password + "' == '" +
                             user.getPassword() + "' ? " + passwordMatch);

            if (usernameMatch && passwordMatch) {
                currentUser = user;
                System.out.println(">>> АУТЕНТИФИКАЦИЯ УСПЕШНА! <<<");
                System.out.println("Текущий пользователь: " + user.getDisplayName());
                return user;
            }
        }

        System.out.println(">>> АУТЕНТИФИКАЦИЯ НЕУДАЧНА <<<");
        return null;
    }

    public boolean registerUser(String username, String password, String email, String displayName) {
        for (User user : userList) {
            if (user.getUsername().equals(username)) {
                return false;
            }
        }

        int newId = userList.size() + 1;
        User newUser = new User(newId, username, password, displayName, email);
        userList.add(newUser);
        currentUser = newUser;
        return true;
    }

    public void logout() {
        System.out.println("DataManager.logout(): currentUser = null");
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    // ============ РАБОТА С АНИМЕ ============

    public List<Anime> getAnimeList() {
        if (animeList.isEmpty()) {
            loadAnimeData();
        }
        return animeList;
    }

    public Anime getAnimeById(int id) {
        for (Anime anime : animeList) {
            if (anime.getId() == id) {
                return anime;
            }
        }
        return null;
    }

    public List<Anime> searchAnime(String query) {
        query = query.toLowerCase();
        List<Anime> result = new ArrayList<>();

        for (Anime anime : animeList) {
            if (anime.getTitle().toLowerCase().contains(query) ||
                anime.getDescription().toLowerCase().contains(query) ||
                anime.getGenre().toLowerCase().contains(query)) {
                result.add(anime);
            }
        }
        return result;
    }

    public List<Anime> filterByGenre(String genre) {
        if (genre.equals("Все жанры")) {
            return animeList;
        }

        List<Anime> result = new ArrayList<>();
        for (Anime anime : animeList) {
            if (anime.getGenre().equals(genre)) {
                result.add(anime);
            }
        }
        return result;
    }

    // ============ РАБОТА С ИЗБРАННЫМ ============

    public List<Anime> getFavoriteAnime() {
        List<Anime> favorites = new ArrayList<>();
        for (Anime anime : animeList) {
            if (anime.isFavorite()) {
                favorites.add(anime);
            }
        }
        System.out.println("Получено избранных аниме: " + favorites.size());
        return favorites;
    }

    public void addToFavorites(Anime anime) {
        anime.setFavorite(true);
        System.out.println("Добавлено в избранное: " + anime.getTitle());
    }

    public void removeFromFavorites(Anime anime) {
        anime.setFavorite(false);
        System.out.println("Удалено из избранного: " + anime.getTitle());
    }

    public void toggleFavorite(Anime anime) {
        anime.setFavorite(!anime.isFavorite());
        System.out.println("Избранное переключено для: " + anime.getTitle() +
                          " - теперь " + (anime.isFavorite() ? "в избранном" : "не в избранном"));
    }

    // ============ РАБОТА С ПРОСМОТРЕННЫМИ ============

    public List<Anime> getWatchedAnime() {
        List<Anime> watched = new ArrayList<>();
        for (Anime anime : animeList) {
            if (anime.isWatched()) {
                watched.add(anime);
            }
        }
        System.out.println("Получено просмотренных аниме: " + watched.size());
        return watched;
    }

    public List<Anime> getInProgressAnime() {
        List<Anime> inProgress = new ArrayList<>();
        for (Anime anime : animeList) {
            if (anime.getWatchedEpisodes() > 0 && !anime.isWatched()) {
                inProgress.add(anime);
            }
        }
        System.out.println("Получено аниме в процессе: " + inProgress.size());
        return inProgress;
    }

    public void updateWatchedProgress(Anime anime, int episode) {
        anime.setWatchedEpisodes(episode);
        System.out.println("Прогресс обновлен для " + anime.getTitle() +
                          ": " + episode + "/" + anime.getEpisodes() +
                          " эп. - " + (anime.isWatched() ? "ПРОСМОТРЕНО" : "в процессе"));
    }

    public void markEpisodeAsWatched(Anime anime, int episode) {
        if (episode <= anime.getEpisodes()) {
            anime.setWatchedEpisodes(episode);
            System.out.println("Эпизод " + episode + " отмечен как просмотренный для: " + anime.getTitle());
        }
    }

    public void markAnimeAsWatched(Anime anime) {
        anime.setWatched(true);
        System.out.println("Аниме отмечено как полностью просмотренное: " + anime.getTitle());
    }

    // ============ СТАТИСТИКА ============

    public int getTotalEpisodesWatched() {
        int total = 0;
        for (Anime anime : animeList) {
            total += anime.getWatchedEpisodes();
        }
        return total;
    }

    public double getWatchingProgress() {
        int totalEpisodes = 0;
        int watchedEpisodes = 0;

        for (Anime anime : animeList) {
            totalEpisodes += anime.getEpisodes();
            watchedEpisodes += anime.getWatchedEpisodes();
        }

        if (totalEpisodes == 0) return 0;
        return (watchedEpisodes * 100.0) / totalEpisodes;
    }

    // ============ ОТЛАДКА ============

    public void printDebugInfo() {
        System.out.println("\n=== DataManager Debug Info ===");
        System.out.println("Instance hash: " + System.identityHashCode(this));
        System.out.println("Current user: " + (currentUser != null ? currentUser.getUsername() : "null"));
        System.out.println("Total users: " + userList.size());
        System.out.println("Total anime: " + animeList.size());

        int favorites = 0;
        int watched = 0;
        int inProgress = 0;

        for (Anime anime : animeList) {
            if (anime.isFavorite()) favorites++;
            if (anime.isWatched()) watched++;
            if (anime.getWatchedEpisodes() > 0 && !anime.isWatched()) inProgress++;
        }

        System.out.println("Favorites: " + favorites);
        System.out.println("Watched: " + watched);
        System.out.println("In progress: " + inProgress);
        System.out.println("Total episodes watched: " + getTotalEpisodesWatched());
        System.out.println("Progress: " + String.format("%.1f", getWatchingProgress()) + "%");
        System.out.println("=============================\n");
    }

    // ============ СОХРАНЕНИЕ/ЗАГРУЗКА (для будущего использования) ============

    public void saveUserData() {
        // TODO: Сохранять данные пользователя (избранное, прогресс) в файл
        System.out.println("Сохранение данных пользователя...");
    }

    public void loadUserData() {
        // TODO: Загружать данные пользователя из файла
        System.out.println("Загрузка данных пользователя...");
    }
}