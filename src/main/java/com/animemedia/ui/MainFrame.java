package main.java.com.animemedia.ui;

import main.java.com.animemedia.database.DataManager;
import main.java.com.animemedia.database.models.Anime;
import main.java.com.animemedia.database.models.User;
import main.java.com.animemedia.auth.LoginFrame;
import main.java.com.animemedia.ui.components.AnimeCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {
    private User currentUser;
    private DataManager dataManager;

    // Компоненты интерфейса
    private JPanel mainPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Кнопки навигации
    private JButton homeButton;
    private JButton myAnimeButton;
    private JButton favoritesButton;
    private JButton settingsButton;
    private JButton logoutButton;

    // Панели контента
    private JPanel homePanel;
    private JPanel myAnimePanel;
    private JPanel favoritesPanel;
    private JPanel settingsPanel;

    // Панели с аниме
    private JPanel homeGridPanel;
    private JPanel favoritesGridPanel;
    private JPanel inProgressPanel;
    private JPanel watchedPanel;
    private JPanel allAnimePanel;

    // Цветовая схема - ДОБАВЛЯЕМ КОНСТАНТЫ
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color BG_MEDIUM = new Color(30, 30, 40);
    private static final Color BG_LIGHT = new Color(40, 40, 50);
    private static final Color ACCENT_PRIMARY = new Color(124, 77, 255);
    private static final Color ACCENT_SECONDARY = new Color(255, 64, 129);
    private static final Color TEXT_PRIMARY = Color.WHITE;
    private static final Color TEXT_SECONDARY = new Color(176, 176, 208);
    private static final Color BUTTON_NORMAL = new Color(30, 30, 46);
    private static final Color BUTTON_HOVER = new Color(124, 77, 255);

    public MainFrame() {
        System.out.println("\n=== MainFrame: Конструктор ===");

        // Настраиваем Look and Feel для удаления квадратов
        setupLookAndFeel();

        dataManager = DataManager.getInstance();
        System.out.println("DataManager instance hash: " + System.identityHashCode(dataManager));

        currentUser = dataManager.getCurrentUser();
        System.out.println("Текущий пользователь: " + (currentUser != null ? currentUser.getUsername() : "null"));

        if (currentUser == null) {
            showErrorAndReturnToLogin();
            return;
        }

        System.out.println("MainFrame: Пользователь '" + currentUser.getDisplayName() + "' успешно авторизован!");

        initWindow();
        initUI();
        refreshAllPanels();
        dataManager.printDebugInfo();
    }

    private void setupLookAndFeel() {
        try {
            // Используем CrossPlatformLookAndFeel для лучшей кастомизации
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            // Убираем рамки фокуса с кнопок
            UIManager.put("Button.focus", new Color(0, 0, 0, 0));
            UIManager.put("Button.select", BUTTON_HOVER);
            UIManager.put("Button.background", BUTTON_NORMAL);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.border", BorderFactory.createEmptyBorder());

            // Убираем рамки с полей ввода
            UIManager.put("TextField.focus", new Color(0, 0, 0, 0));
            UIManager.put("TextField.inactiveBackground", BG_LIGHT);
            UIManager.put("TextField.background", BUTTON_NORMAL);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);

            // Убираем рамки с вкладок
            UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        } catch (Exception e) {
            System.err.println("Ошибка настройки Look and Feel: " + e.getMessage());
        }
    }

    private void initWindow() {
        setTitle("Anime Media Player - " + currentUser.getDisplayName());
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);
        setContentPane(mainPanel);

        mainPanel.add(createTopPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(createNavigationPanel(), BorderLayout.WEST);

        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createContentPanels();

        centerPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "home");
        highlightButton(homeButton);
    }

    public void onVideoPlayerClosed() {
        System.out.println("Видеоплеер закрыт, обновляем интерфейс");
        refreshAllPanels();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_MEDIUM);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel welcomeLabel = new JLabel(
            "<html><div style='color: white; font-size: 20px;'>" +
            "👋 Добро пожаловать, <b>" + currentUser.getDisplayName() + "</b>!" +
            "</div><div style='color: #b0b0d0; font-size: 13px; margin-top: 2px;'>" +
            "Личная коллекция аниме</div></html>"
        );

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);

        JTextField searchField = new JTextField(25);
        searchField.setPreferredSize(new Dimension(250, 35));
        searchField.setBackground(BUTTON_NORMAL);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_PRIMARY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        searchField.putClientProperty("JTextField.placeholderText", "Поиск аниме...");

        JButton searchButton = new JButton("Найти");
        searchButton.setPreferredSize(new Dimension(80, 35));
        searchButton.setBackground(ACCENT_PRIMARY);
        searchButton.setForeground(TEXT_PRIMARY);
        searchButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        searchButton.setFocusPainted(false);
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchButton.setOpaque(true);
        searchButton.setBorderPainted(false);

        searchButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                searchButton.setBackground(ACCENT_SECONDARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                searchButton.setBackground(ACCENT_PRIMARY);
            }
        });

        searchButton.addActionListener(e -> searchAnime(searchField.getText()));
        searchField.addActionListener(e -> searchAnime(searchField.getText()));

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        panel.add(welcomeLabel, BorderLayout.WEST);
        panel.add(searchPanel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_MEDIUM);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 2, ACCENT_PRIMARY),
            BorderFactory.createEmptyBorder(30, 15, 30, 15)
        ));
        panel.setPreferredSize(new Dimension(220, 0));

        JLabel navTitle = new JLabel("МЕНЮ");
        navTitle.setForeground(ACCENT_SECONDARY);
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        navTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        navTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panel.add(navTitle);

        homeButton = createNavButton("🏠 Главная", "home");
        myAnimeButton = createNavButton("🎬 Моё аниме", "myanime");
        favoritesButton = createNavButton("⭐ Избранное", "favorites");
        settingsButton = createNavButton("⚙ Настройки", "settings");
        logoutButton = createNavButton("🚪 Выход", "logout");

        panel.add(homeButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(myAnimeButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(favoritesButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(settingsButton);
        panel.add(Box.createVerticalStrut(30));
        panel.add(logoutButton);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JButton createNavButton(String text, String action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 45));
        button.setPreferredSize(new Dimension(180, 45));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        button.setBackground(BUTTON_NORMAL);
        button.setForeground(TEXT_PRIMARY);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != getActiveButton()) {
                    button.setBackground(BUTTON_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != getActiveButton()) {
                    button.setBackground(BUTTON_NORMAL);
                }
            }
        });

        button.addActionListener(e -> handleNavigation(action));

        return button;
    }

    private void createContentPanels() {
        homePanel = createHomePanel();
        contentPanel.add(homePanel, "home");

        myAnimePanel = createMyAnimePanel();
        contentPanel.add(myAnimePanel, "myanime");

        favoritesPanel = createFavoritesPanel();
        contentPanel.add(favoritesPanel, "favorites");

        settingsPanel = createSettingsPanel();
        contentPanel.add(settingsPanel, "settings");
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("🎌 Популярное аниме");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);
        homeGridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        homeGridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(homeGridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMyAnimePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("🎬 Моё аниме");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG_MEDIUM);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Убираем рамку фокуса с вкладок
        tabbedPane.setFocusable(false);

        inProgressPanel = createScrollableGrid();
        watchedPanel = createScrollableGrid();
        allAnimePanel = createScrollableGrid();

        tabbedPane.addTab("В процессе", inProgressPanel);
        tabbedPane.addTab("Просмотренные", watchedPanel);
        tabbedPane.addTab("Всё", allAnimePanel);

        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFavoritesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("⭐ Избранное");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        favoritesGridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        favoritesGridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(favoritesGridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("⚙ Настройки");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel settingsContent = new JPanel();
        settingsContent.setLayout(new BoxLayout(settingsContent, BoxLayout.Y_AXIS));
        settingsContent.setOpaque(false);
        settingsContent.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel comingSoon = new JLabel("Настройки в разработке");
        comingSoon.setForeground(TEXT_SECONDARY);
        comingSoon.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        comingSoon.setAlignmentX(Component.CENTER_ALIGNMENT);

        settingsContent.add(comingSoon);
        panel.add(settingsContent, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createScrollableGrid() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel gridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        gridPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void refreshAllPanels() {
        refreshHomePanel();
        refreshMyAnimePanels();
        refreshFavoritesPanel();
    }

    private void refreshHomePanel() {
        homeGridPanel.removeAll();
        List<Anime> allAnime = dataManager.getAnimeList();

        for (Anime anime : allAnime) {
            homeGridPanel.add(createAnimeCard(anime));
        }

        homeGridPanel.revalidate();
        homeGridPanel.repaint();
    }

    private void refreshMyAnimePanels() {
        // В процессе
        JPanel inProgressGrid = (JPanel) ((JScrollPane) inProgressPanel.getComponent(0)).getViewport().getView();
        inProgressGrid.removeAll();
        for (Anime anime : dataManager.getInProgressAnime()) {
            inProgressGrid.add(createAnimeCard(anime));
        }
        if (inProgressGrid.getComponentCount() == 0) {
            inProgressGrid.add(createEmptyMessage("Нет аниме в процессе просмотра"));
        }
        inProgressGrid.revalidate();
        inProgressGrid.repaint();

        // Просмотренные
        JPanel watchedGrid = (JPanel) ((JScrollPane) watchedPanel.getComponent(0)).getViewport().getView();
        watchedGrid.removeAll();
        for (Anime anime : dataManager.getWatchedAnime()) {
            watchedGrid.add(createAnimeCard(anime));
        }
        if (watchedGrid.getComponentCount() == 0) {
            watchedGrid.add(createEmptyMessage("Нет просмотренных аниме"));
        }
        watchedGrid.revalidate();
        watchedGrid.repaint();

        // Всё
        JPanel allGrid = (JPanel) ((JScrollPane) allAnimePanel.getComponent(0)).getViewport().getView();
        allGrid.removeAll();
        for (Anime anime : dataManager.getAnimeList()) {
            allGrid.add(createAnimeCard(anime));
        }
        allGrid.revalidate();
        allGrid.repaint();
    }

    private void refreshFavoritesPanel() {
        favoritesGridPanel.removeAll();
        List<Anime> favorites = dataManager.getFavoriteAnime();

        for (Anime anime : favorites) {
            favoritesGridPanel.add(createAnimeCard(anime));
        }

        if (favoritesGridPanel.getComponentCount() == 0) {
            favoritesGridPanel.add(createEmptyMessage("В избранном пока ничего нет"));
        }

        favoritesGridPanel.revalidate();
        favoritesGridPanel.repaint();
    }

    private JPanel createEmptyMessage(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel label = new JLabel(
            "<html><div style='color: #b0b0d0; font-size: 16px; padding: 50px; text-align: center;'>" +
            message + "<br>✨ Добавьте аниме, чтобы оно появилось здесь</div></html>",
            SwingConstants.CENTER
        );
        label.setOpaque(false);
        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    private AnimeCard createAnimeCard(Anime anime) {
        AnimeCard card = new AnimeCard(anime);
        card.addActionListener(e -> openVideoPlayer(anime));
        return card;
    }

    private void searchAnime(String query) {
        if (query == null || query.trim().isEmpty()) {
            refreshHomePanel();
            return;
        }

        homeGridPanel.removeAll();
        List<Anime> results = dataManager.searchAnime(query);

        if (results.isEmpty()) {
            JLabel noResults = new JLabel(
                "<html><div style='color: #b0b0d0; font-size: 16px; padding: 50px; text-align: center;'>" +
                "По запросу \"" + query + "\" ничего не найдено</div></html>",SwingConstants.CENTER
            );
            noResults.setOpaque(false);
            homeGridPanel.add(noResults);
        } else {
            for (Anime anime : results) {
                homeGridPanel.add(createAnimeCard(anime));
            }
        }

        homeGridPanel.revalidate();
        homeGridPanel.repaint();
    }

    private void openVideoPlayer(Anime anime) {
        System.out.println("Открываю видеоплеер для: " + anime.getTitle());
        // TODO: открыть плеер
        JOptionPane.showMessageDialog(this,
            "Видеоплеер для: " + anime.getTitle(),
            "В разработке",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleNavigation(String action) {
        resetAllButtons();

        switch (action) {
            case "home":
                highlightButton(homeButton);
                cardLayout.show(contentPanel, "home");
                refreshHomePanel();
                break;
            case "myanime":
                highlightButton(myAnimeButton);
                cardLayout.show(contentPanel, "myanime");
                refreshMyAnimePanels();
                break;
            case "favorites":
                highlightButton(favoritesButton);
                cardLayout.show(contentPanel, "favorites");
                refreshFavoritesPanel();
                break;
            case "settings":
                highlightButton(settingsButton);
                cardLayout.show(contentPanel, "settings");
                break;
            case "logout":
                logout();
                break;
        }
    }

    private void highlightButton(JButton button) {
        button.setBackground(BUTTON_HOVER);
        button.setForeground(TEXT_PRIMARY);
    }

    private void resetAllButtons() {
        JButton[] buttons = {homeButton, myAnimeButton, favoritesButton, settingsButton};
        for (JButton btn : buttons) {
            btn.setBackground(BUTTON_NORMAL);
            btn.setForeground(TEXT_PRIMARY);
        }
    }

    private JButton getActiveButton() {
        if (homeButton != null && homeButton.getBackground().equals(BUTTON_HOVER)) return homeButton;
        if (myAnimeButton != null && myAnimeButton.getBackground().equals(BUTTON_HOVER)) return myAnimeButton;
        if (favoritesButton != null && favoritesButton.getBackground().equals(BUTTON_HOVER)) return favoritesButton;
        if (settingsButton != null && settingsButton.getBackground().equals(BUTTON_HOVER)) return settingsButton;
        return null;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Вы уверены, что хотите выйти?",
            "Подтверждение выхода",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dataManager.logout();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void showErrorAndReturnToLogin() {
        JOptionPane.showMessageDialog(null,
            "Вы не авторизованы. Пожалуйста, войдите в систему.",
            "Ошибка авторизации", JOptionPane.WARNING_MESSAGE);

        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}