package main.java.com.animemedia.database.storage;

import main.java.com.animemedia.database.models.Anime;
import main.java.com.animemedia.database.models.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class FileStorage {
    private static final String DATA_DIR = "app_data";
    private static final String ANIME_FILE = DATA_DIR + "/anime.dat";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";
    private static final String CONFIG_FILE = DATA_DIR + "/config.properties";

    // Инициализация директории
    static {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            if (dataDir.mkdirs()) {
                System.out.println("Создана директория данных: " + DATA_DIR);
            } else {
                System.err.println("Не удалось создать директорию данных: " + DATA_DIR);
            }
        }
    }


    public static boolean saveAnimeList(List<Anime> animeList) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ANIME_FILE))) {

            oos.writeObject(animeList);
            System.out.println("Сохранено аниме: " + animeList.size() + " элементов");
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка сохранения аниме: " + e.getMessage());
            return false;
        }
    }


    @SuppressWarnings("unchecked")
    public static List<Anime> loadAnimeList() {
        File file = new File(ANIME_FILE);
        if (!file.exists()) {
            System.out.println("Файл аниме не найден, возвращаем пустой список");
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(ANIME_FILE))) {

            List<Anime> animeList = (List<Anime>) ois.readObject();
            System.out.println("Загружено аниме: " + animeList.size() + " элементов");
            return animeList;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки аниме: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public static boolean saveUsersList(List<User> userList) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(USERS_FILE))) {

            oos.writeObject(userList);
            System.out.println("Сохранено пользователей: " + userList.size());
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка сохранения пользователей: " + e.getMessage());
            return false;
        }
    }


    @SuppressWarnings("unchecked")
    public static List<User> loadUsersList() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            System.out.println("Файл пользователей не найден, возвращаем пустой список");
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(USERS_FILE))) {

            List<User> userList = (List<User>) ois.readObject();
            System.out.println("Загружено пользователей: " + userList.size());
            return userList;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки пользователей: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public static boolean saveConfig(String key, String value) {
        try {
            Properties props = new Properties();
            File configFile = new File(CONFIG_FILE);

            // Загружаем существующие свойства
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    props.load(fis);
                }
            }

            // Добавляем/обновляем свойство
            props.setProperty(key, value);

            // Сохраняем обратно
            try (FileOutputStream fos = new FileOutputStream(configFile)) {
                props.store(fos, "Anime Media Player Configuration");
            }

            System.out.println("Сохранена конфигурация: " + key + " = " + value);
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка сохранения конфигурации: " + e.getMessage());
            return false;
        }
    }


    public static String loadConfig(String key, String defaultValue) {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            return defaultValue;
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            Properties props = new Properties();
            props.load(fis);
            return props.getProperty(key, defaultValue);

        } catch (IOException e) {
            System.err.println("Ошибка загрузки конфигурации: " + e.getMessage());
            return defaultValue;
        }
    }


    public static boolean saveImage(String imageName, byte[] imageData) {
        File imageFile = new File(DATA_DIR + "/images/" + imageName);
        File imageDir = imageFile.getParentFile();

        // Создаем директорию если не существует
        if (imageDir != null && !imageDir.exists()) {
            if (!imageDir.mkdirs()) {
                System.err.println("Не удалось создать директорию для изображений");
                return false;
            }
        }

        try (FileOutputStream fos = new FileOutputStream(imageFile)) {
            fos.write(imageData);
            System.out.println("Сохранено изображение: " + imageName);
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка сохранения изображения: " + e.getMessage());
            return false;
        }
    }


    public static byte[] loadImage(String imageName) {
        File imageFile = new File(DATA_DIR + "/images/" + imageName);
        if (!imageFile.exists()) {
            return null;
        }

        try (FileInputStream fis = new FileInputStream(imageFile);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }

            System.out.println("Загружено изображение: " + imageName);
            return bos.toByteArray();

        } catch (IOException e) {
            System.err.println("Ошибка загрузки изображения: " + e.getMessage());
            return null;
        }
    }


    public static boolean fileExists(String filename) {
        File file = new File(DATA_DIR + "/" + filename);
        return file.exists();
    }


    public static boolean deleteFile(String filename) {
        File file = new File(DATA_DIR + "/" + filename);
        if (file.exists()) {
            boolean deleted = file.delete();
            System.out.println("Удален файл: " + filename + " - " + (deleted ? "успешно" : "неудача"));
            return deleted;
        }
        return false;
    }


    public static List<String> listFiles(String subdirectory) {
        List<String> files = new ArrayList<>();
        File dir = new File(DATA_DIR + "/" + subdirectory);

        if (dir.exists() && dir.isDirectory()) {
            File[] fileList = dir.listFiles();
            if (fileList != null) {
                for (File file : fileList) {
                    if (file.isFile()) {
                        files.add(file.getName());
                    }
                }
            }
        }

        return files;
    }


    public static String getFileSize(String filename) {
        File file = new File(DATA_DIR + "/" + filename);
        if (!file.exists()) {
            return "0 B";
        }

        long bytes = file.length();
        if (bytes < 1024) return bytes + " B";

        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "i";

        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }


    public static String getFileInfo(String filename) {
        File file = new File(DATA_DIR + "/" + filename);
        if (!file.exists()) {
            return "Файл не существует";
        }

        return String.format(
            "Имя: %s\nРазмер: %s\nПуть: %s\nИзменен: %s",
            file.getName(),
            getFileSize(filename),
            file.getAbsolutePath(),
            new java.util.Date(file.lastModified())
        );
    }


    public static int cleanupOldFiles(int daysOld) {
        int deletedCount = 0;
        File dataDir = new File(DATA_DIR);
        long cutoffTime = System.currentTimeMillis() - (daysOld * 24L * 60 * 60 * 1000);

        if (dataDir.exists() && dataDir.isDirectory()) {
            File[] files = dataDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.lastModified() < cutoffTime) {
                        if (file.delete()) {
                            deletedCount++;
                            System.out.println("Удален старый файл: " + file.getName());
                        }
                    }
                }
            }
        }

        return deletedCount;
    }


    public static boolean createBackup() {
        String backupDir = DATA_DIR + "/backups";
        String backupFile = backupDir + "/backup_" +
                           new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".zip";

        try {
            // Создаем директорию для бэкапов
            File backupDirFile = new File(backupDir);
            if (!backupDirFile.exists()) {
                backupDirFile.mkdirs();
            }

            // Архивируем основную директорию данных
            try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(
                    new FileOutputStream(backupFile))) {

                addDirectoryToZip(DATA_DIR, "", zos);
            }

            System.out.println("Создана резервная копия: " + backupFile);
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка создания резервной копии: " + e.getMessage());
            return false;
        }
    }

    private static void addDirectoryToZip(String path, String base, java.util.zip.ZipOutputStream zos)
            throws IOException {
        File dir = new File(path);
        File[] files = dir.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    addDirectoryToZip(file.getPath(), base + file.getName() + "/", zos);
                } else {
                    byte[] buffer = new byte[1024];
                    try (FileInputStream fis = new FileInputStream(file)) {
                        zos.putNextEntry(new java.util.zip.ZipEntry(base + file.getName()));

                        int length;
                        while ((length = fis.read(buffer)) > 0) {
                            zos.write(buffer, 0, length);
                        }

                        zos.closeEntry();
                    }
                }
            }
        }
    }
}