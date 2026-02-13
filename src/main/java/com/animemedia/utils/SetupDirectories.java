package main.java.com.animemedia.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SetupDirectories {

    public static void createAllDirectories() {
        System.out.println("=== Создание структуры папок ===");

        // Получаем текущую рабочую директорию
        String userDir = System.getProperty("user.dir");
        System.out.println("Текущая директория: " + userDir);

        // Список всех необходимых папок
        String[] folders = {
            "resources",
            "resources/images",
            "resources/images/anime",
            "resources/images/backgrounds",
            "resources/images/icons",
            "resources/videos",
            "resources/styles",
            "resources/fonts",
            "app_data",
            "lib"
        };

        // Создаем каждую папку
        for (String folder : folders) {
            File dir = new File(folder);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                System.out.println("Создана папка: " + folder + " - " + (created ? "✓" : "✗"));
            } else {
                System.out.println("Папка уже существует: " + folder);
            }
        }

        // Создаем README файл с инструкциями
        createReadmeFile();

        System.out.println("=== Готово ===");
    }

    public static void createReadmeFile() {
        String content = """
            ANIME MEDIA PLAYER - Инструкция по размещению файлов
            ====================================================
            
            1. ИЗОБРАЖЕНИЯ (PNG/JPG):
               Поместите в папку: resources/images/anime/
               Названия файлов должны быть:
               - naruto.png
               - attack_on_titan.png
               - one_piece.png
               - jujutsu_kaisen.png
               - demon_slayer.png
               
            2. ВИДЕОФАЙЛЫ:
               Поместите в папку: resources/videos/
               Создайте подпапки для каждого аниме:
               - resources/videos/naruto/episode_01.mp4
               - resources/videos/attack_on_titan/episode_01.mp4
               
            3. ИКОНКИ (опционально):
               Поместите в: resources/images/icons/
               
            4. ШРИФТЫ (опционально):
               Поместите в: resources/fonts/
               
            5. СТИЛИ CSS (опционально):
               Поместите в: resources/styles/
               
            ТЕКУЩАЯ РАБОЧАЯ ДИРЕКТОРИЯ: """ + System.getProperty("user.dir") + """
            
            Чтобы проверить, что все пути правильные, запустите DebugPathChecker
            """;

        try {
            Files.writeString(Paths.get("README_RESOURCES.txt"), content);
            System.out.println("Создан файл инструкции: README_RESOURCES.txt");
        } catch (IOException e) {
            System.err.println("Не удалось создать README: " + e.getMessage());
        }
    }

    public static void checkPaths() {
        System.out.println("\n=== ПРОВЕРКА ПУТЕЙ ===");
        System.out.println("user.dir = " + System.getProperty("user.dir"));
        System.out.println("java.class.path = " + System.getProperty("java.class.path"));
        System.out.println("java.home = " + System.getProperty("java.home"));

        // Проверяем, откуда загружаются классы
        String classLocation = SetupDirectories.class.getProtectionDomain()
            .getCodeSource().getLocation().getPath();
        System.out.println("Class location: " + classLocation);

        // Проверяем ресурсы
        checkResourcePath("images/anime/naruto.png");
        checkResourcePath("images/anime/attack_on_titan.png");
        }

    private static void checkResourcePath(String resourcePath) {
        // Проверка как файл
        File file = new File("resources/" + resourcePath);
        System.out.println("Файл resources/" + resourcePath + " существует: " + file.exists());

        // Проверка через ClassLoader
        java.net.URL url = SetupDirectories.class.getClassLoader()
            .getResource(resourcePath);
        System.out.println("ClassLoader ресурс " + resourcePath + ": " + (url != null ? "найден" : "не найден"));
    }
}