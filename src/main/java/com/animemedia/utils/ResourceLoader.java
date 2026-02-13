package main.java.com.animemedia.utils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class ResourceLoader {
    private static String projectRoot = null;
    private static boolean debug = true;

    // Карта соответствия названий аниме и имен файлов
    private static final Map<String, String> ANIME_IMAGE_MAP = new HashMap<>();

    static {
        // Русские названия (как в DataManager)
        ANIME_IMAGE_MAP.put("Наруто", "naruto.png");
        ANIME_IMAGE_MAP.put("Атака титанов", "attack_on_titan.png");
        ANIME_IMAGE_MAP.put("Ван Пис", "one_piece.png");
        ANIME_IMAGE_MAP.put("Магическая битва", "jujutsu_kaisen.png");
        ANIME_IMAGE_MAP.put("Демон-убийца", "demon_slayer.png");

        // Английские варианты на всякий случай
        ANIME_IMAGE_MAP.put("Naruto", "naruto.png");
        ANIME_IMAGE_MAP.put("Attack on Titan", "attack_on_titan.png");
        ANIME_IMAGE_MAP.put("One Piece", "one_piece.png");
        ANIME_IMAGE_MAP.put("Jujutsu Kaisen", "jujutsu_kaisen.png");
        ANIME_IMAGE_MAP.put("Demon Slayer", "demon_slayer.png");
    }

    // Определение корня проекта
    private static String getProjectRoot() {
        if (projectRoot != null) return projectRoot;

        // Получаем текущую директорию
        String userDir = System.getProperty("user.dir");
        if (debug) System.out.println("user.dir = " + userDir);

        // Проверяем разные возможные пути
        String[] possibleRoots = {
            userDir,
            userDir + "/AnimeMediaPlayer",
            new File(".").getAbsolutePath(),
            new File("").getAbsolutePath(),
            // Убираем /out/production если мы там
            userDir.replace("\\out\\production", "").replace("/out/production", "")
        };

        for (String root : possibleRoots) {
            // Проверяем наличие папки resources
            File testDir = new File(root, "resources");
            if (debug) System.out.println("Проверяю: " + testDir.getAbsolutePath() + " - существует: " + testDir.exists());

            if (testDir.exists() && testDir.isDirectory()) {
                projectRoot = root;
                if (debug) System.out.println("✓ Корень найден: " + projectRoot);
                return projectRoot;
            }

            // Проверяем наличие src
            testDir = new File(root, "src");
            if (testDir.exists() && testDir.isDirectory()) {
                // Проверяем resources в src/main
                testDir = new File(root, "src/main/resources");
                if (testDir.exists()) {
                    projectRoot = root;
                    if (debug) System.out.println("✓ Корень найден (Maven-style): " + projectRoot);
                    return projectRoot;
                }
            }
        }

        // Если ничего не нашли, создаем папку resources в user.dir
        File resourcesDir = new File(userDir, "resources");
        if (!resourcesDir.exists()) {
            resourcesDir.mkdirs();
            new File(resourcesDir, "images/anime").mkdirs();
            if (debug) System.out.println("Создана папка resources");
        }

        projectRoot = userDir;
        return projectRoot;
    }

    // Загрузка изображения аниме
    public static ImageIcon loadAnimeImage(String animeTitle, int width, int height) {
        if (debug) System.out.println("\nЗагрузка изображения для: " + animeTitle);

        // Получаем имя файла из карты
        String fileName = ANIME_IMAGE_MAP.get(animeTitle);
        if (fileName == null) {
            // Если нет в карте, генерируем из названия
            fileName = animeTitle.toLowerCase()
                    .replace(" ", "_")
                    .replace(":", "")
                    .replace("!", "")
                    .replace("?", "") + ".png";
        }

        if (debug) System.out.println("Имя файла: " + fileName);

        // Получаем корень проекта
        String root = getProjectRoot();

        // Пробуем разные пути
        String[] possiblePaths = {
            root + "/resources/images/anime/" + fileName,
            root + "/src/main/resources/images/anime/" + fileName,
            "resources/images/anime/" + fileName,
            "images/anime/" + fileName,
            "./resources/images/anime/" + fileName,
            "../resources/images/anime/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (debug) System.out.println("Проверяю: " + path + " -> " + (file.exists() ? "НАЙДЕН" : "нет"));

            if (file.exists() && file.isFile()) {
                if (debug) System.out.println("✓ Файл найден: " + file.getAbsolutePath());
                return loadAndScaleImage(file, width, height);
            }
        }

        // Если файл не найден, создаем заглушку
        if (debug) System.out.println("Файл не найден, создаю заглушку");
        return createPlaceholderImage(width, height, animeTitle);
    }

    // Загрузка и масштабирование изображения
    private static ImageIcon loadAndScaleImage(File file, int width, int height) {
        try {
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image image = icon.getImage();

            // Масштабируем с сохранением пропорций
            Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);

        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            return createPlaceholderImage(width, height, file.getName());
        }
    }

    // Создание заглушки
    private static ImageIcon createPlaceholderImage(int width, int height, String text) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        // Градиентный фон
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(30, 30, 46),
            width, height, new Color(124, 77, 255)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);

        // Текст
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));

        // Отображаем название аниме
        String displayText = text.length() > 20 ? text.substring(0, 17) + "..." : text;
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(displayText)) / 2;
        int y = height / 2;
        g2d.drawString(displayText, x, y);

        // Добавляем иконку
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        fm = g2d.getFontMetrics();
        String icon = "🎬";
        x = (width - fm.stringWidth(icon)) / 2;
        g2d.drawString(icon, x, y - 30);

        g2d.dispose();
        return new ImageIcon(image);
    }

    // Получение видеофайла
    public static File getVideoFile(String animeTitle, int episode) {
        if (debug) System.out.println("\nПоиск видео для: " + animeTitle + " эп." + episode);

        String fileName = String.format("episode_%02d.mp4", episode);
        String[] possibleFileNames = {
            fileName,
            String.format("ep%02d.mp4", episode),
            String.format("%d.mp4", episode),
            String.format("Episode %02d.mp4", episode)
        };

        String root = getProjectRoot();
        String animeFolder = animeTitle.toLowerCase()
            .replace(" ", "_")
            .replace(":", "")
            .replace("!", "")
            .replace("?", "");

        // Пробуем разные пути
        String[] basePaths = {
            root + "/resources/videos/",
            root + "/videos/",
            "resources/videos/",
            "videos/"
        };

        for (String basePath : basePaths) {
            for (String name : possibleFileNames) {
                String path = basePath + animeFolder + "/" + name;
                File file = new File(path);

                if (debug) System.out.println("Проверяю: " + path + " -> " + (file.exists() ? "НАЙДЕН" : "нет"));

                if (file.exists() && file.isFile()) {
                    if (debug) System.out.println("✓ Видео найдено: " + file.getAbsolutePath());
                    return file;
                }
            }
        }

        if (debug) System.out.println("Видео не найдено");
        return null;
    }

    // Включение/выключение отладки
    public static void setDebug(boolean enabled) {
        debug = enabled;
    }
}