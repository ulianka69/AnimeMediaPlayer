package main.java.com.animemedia.auth;

import main.java.com.animemedia.database.DataManager;
import main.java.com.animemedia.database.models.User;
import main.java.com.animemedia.ui.MainFrame;
import main.java.com.animemedia.utils.StyleManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;

    public LoginFrame() {
        System.out.println("=== LoginFrame: Конструктор ===");
        initUI();
        setupListeners();
    }

    private void initUI() {
    setTitle("Anime Media Player - Авторизация");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setResizable(false);

    // Основная панель с градиентом
    JPanel mainPanel = new JPanel(new BorderLayout());
    StyleManager.stylePanel(mainPanel, "gradient");

    // Центральная панель с содержимым
    JPanel centerPanel = new JPanel(new GridBagLayout());
    centerPanel.setOpaque(false);
    centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

    // Заголовок
    JPanel titlePanel = createTitlePanel();

    // Форма
    JPanel formPanel = createFormPanel();

    // Собираем всё в центре
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.NORTH;
    centerPanel.add(titlePanel, gbc);

    gbc.gridy = 1;
    gbc.weighty = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    centerPanel.add(formPanel, gbc);

    mainPanel.add(centerPanel, BorderLayout.CENTER);

    setContentPane(mainPanel);
    pack(); // Автоматическая подгонка размера
    setLocationRelativeTo(null); // Центрирование после pack()

    // Фокус на поле ввода
    SwingUtilities.invokeLater(() -> {
        usernameField.requestFocus();
    });
}

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Anime Media Player", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(StyleManager.getColor("text-primary"));

        JLabel subtitleLabel = new JLabel("Войдите в свой аккаунт", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(StyleManager.getColor("text-secondary"));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(subtitleLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFormPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 20, 5, 20); // Увеличил горизонтальные отступы
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0; // Очень важно для растягивания

    // Поле имени пользователя
    gbc.gridx = 0;
    gbc.gridy = 0;
    JLabel usernameLabel = new JLabel("Имя пользователя:");
    usernameLabel.setForeground(StyleManager.getColor("text-primary"));
    usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panel.add(usernameLabel, gbc);

    gbc.gridy = 1;
    gbc.insets = new Insets(0, 20, 15, 20); // Уменьшил верхний отступ
    usernameField = new JTextField();
    StyleManager.styleTextField(usernameField);
    panel.add(usernameField, gbc);

    // Поле пароля
    gbc.gridy = 2;
    gbc.insets = new Insets(10, 20, 0, 20);
    JLabel passwordLabel = new JLabel("Пароль:");
    passwordLabel.setForeground(StyleManager.getColor("text-primary"));
    passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    panel.add(passwordLabel, gbc);

    gbc.gridy = 3;
    gbc.insets = new Insets(0, 20, 20, 20);
    passwordField = new JPasswordField();
    passwordField.setEchoChar('•');
    StyleManager.styleTextField(passwordField);
    panel.add(passwordField, gbc);

    // Кнопки
    gbc.gridy = 4;
    gbc.insets = new Insets(10, 20, 5, 20);
    loginButton = new JButton("Войти");
    StyleManager.styleButton(loginButton, "primary");
    panel.add(loginButton, gbc);

    gbc.gridy = 5;
    gbc.insets = new Insets(5, 20, 20, 20);
    registerButton = new JButton("Регистрация");
    StyleManager.styleButton(registerButton, "outline");
    panel.add(registerButton, gbc);

    // Статус
    gbc.gridy = 6;
    gbc.insets = new Insets(5, 20, 10, 20);
    statusLabel = new JLabel(" ", SwingConstants.CENTER);
    statusLabel.setForeground(StyleManager.getColor("error"));
    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    panel.add(statusLabel, gbc);

    // Тестовые данные
    gbc.gridy = 7;
    gbc.insets = new Insets(15, 20, 5, 20);
    JLabel testLabel = new JLabel(
        "<html><center><i>Тестовые аккаунты:</i><br>" +
        "<b>admin</b> / <b>admin123</b><br>" +
        "<b>user</b> / <b>user123</b><br>" +
        "<b>test</b> / <b>test123</b></center></html>",
        SwingConstants.CENTER
    );
    testLabel.setForeground(StyleManager.getColor("text-secondary"));
    testLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    panel.add(testLabel, gbc);

    // Добавляем пустую панель для растягивания
    gbc.gridy = 8;
    gbc.weighty = 1.0; // Растягивается вниз
    gbc.fill = GridBagConstraints.BOTH;
    panel.add(Box.createGlue(), gbc);

    return panel;
}

    private void setupListeners() {
        // Кнопка входа
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("\n=== LoginFrame: Нажата кнопка Войти ===");
                login();
            }
        });

        // Кнопка регистрации
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRegistrationDialog();
            }
        });

        // Enter в полях
        usernameField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
    }

    private void login() {
    // === ОТЛАДОЧНЫЙ ВЫВОД ===
    System.out.println("\n" + "=".repeat(50));
    System.out.println("=== DEBUG: LoginFrame.login() вызван ===");

    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    System.out.println("ВВЕДЕННЫЕ ДАННЫЕ:");
    System.out.println("  Логин: '" + username + "' (длина: " + username.length() + ")");
    System.out.println("  Пароль: '" + password + "' (длина: " + password.length() + ")");
    System.out.println("  Пароль как массив: " + java.util.Arrays.toString(passwordField.getPassword()));

    char[] passArray = passwordField.getPassword();
    System.out.print("  Пароль посимвольно (коды ASCII): ");
    for (char c : passArray) {
        System.out.print("[" + (int)c + "='" + c + "'] ");
    }
    System.out.println();
    System.out.println("=".repeat(50));
    // === КОНЕЦ ОТЛАДКИ ===

    // Валидация
    if (username.isEmpty() || password.isEmpty()) {
        setStatus("Заполните все поля", StyleManager.getColor("error"));
        System.out.println("Ошибка: пустые поля");
        return;
    }

    // Получаем DataManager
    DataManager dataManager = DataManager.getInstance();
    System.out.println("DataManager получен: " + (dataManager != null ? "OK" : "NULL"));

    // ПРОСТАЯ И ПРАВИЛЬНАЯ АУТЕНТИФИКАЦИЯ
    User user = dataManager.authenticateUser(username, password);

    if (user != null) {
        // Успешный вход
        System.out.println(">>> АУТЕНТИФИКАЦИЯ УСПЕШНА! <<<");
        System.out.println("DataManager вернул пользователя: " + user.getDisplayName());

        setStatus("Успешный вход! Добро пожаловать, " + user.getDisplayName(),
                 StyleManager.getColor("success"));

        // Открываем главное окно с задержкой
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openMainFrame();
            }
        });
        timer.setRepeats(false);
        timer.start();

    } else {
        // Неудачный вход
        System.out.println(">>> АУТЕНТИФИКАЦИЯ НЕУДАЧНА <<<");
        System.out.println("DataManager не нашел пользователя");
        setStatus("Неверное имя пользователя или пароль", StyleManager.getColor("error"));

        // Для отладки показываем ожидаемые данные
        System.out.println("\nОЖИДАЕМЫЕ ТЕСТОВЫЕ АККАУНТЫ:");
        System.out.println("  admin / admin123");
        System.out.println("  user / user123");
        System.out.println("  test / test123");

        // Проверяем, может быть проблема с пробелами
        System.out.println("\nПРОВЕРКА НА ПРОБЕЛЫ:");
        System.out.println("  Логин начинается/заканчивается пробелом: " +
                          (usernameField.getText().startsWith(" ") ||
                           usernameField.getText().endsWith(" ")));
        System.out.println("  Оригинальный пароль из поля: " +
                          java.util.Arrays.toString(passwordField.getPassword()));
    }
}

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private void showRegistrationDialog() {
        JOptionPane.showMessageDialog(this,
            "Регистрация временно недоступна\n" +
            "Используйте тестовые аккаунты:\n" +
            "• admin / admin123\n" +
            "• user / user123\n" +
            "• test / test123",
            "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openMainFrame() {
        System.out.println("=== LoginFrame: Открываю MainFrame ===");

        try {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);

            // Закрываем окно авторизации
            this.dispose();
            System.out.println("LoginFrame закрыт");

        } catch (Exception e) {
            System.err.println("Ошибка при открытии MainFrame: " + e.getMessage());
            e.printStackTrace();

            JOptionPane.showMessageDialog(this,
                "Ошибка при открытии главного окна: " + e.getMessage() + "\n\nПроверьте консоль для подробностей.",
                "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Главный метод для запуска
    public static void main(String[] args) {
        System.out.println("=== ЗАПУСК ПРИЛОЖЕНИЯ ===");
        System.out.println("Рабочая директория: " + System.getProperty("user.dir"));

        // Устанавливаем нативный Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запускаем окно авторизации
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame frame = new LoginFrame();
                frame.setVisible(true);
                System.out.println("LoginFrame открыт");
            }
        });
    }
}