package main.java.com.animemedia.ui;

import main.java.com.animemedia.database.DataManager;
import main.java.com.animemedia.database.models.Anime;
import main.java.com.animemedia.database.models.User;
import main.java.com.animemedia.utils.ResourceLoader;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class VideoPlayerFrame extends JFrame {
    private Anime anime;
    private User currentUser;
    private MainFrame mainFrame;
    private DataManager dataManager;
    
    private int currentEpisode = 1;
    private boolean isPlaying = false;
    private int progressValue = 0;
    
    // Компоненты интерфейса
    private JLabel videoPlaceholder;
    private JLabel episodeLabel;
    private JLabel timeLabel;
    private JSlider progressSlider;
    private JButton playPauseButton;
    private JButton prevButton;
    private JButton nextButton;
    private JButton favoriteButton;
    private Timer animationTimer;
    
    // Цветовая схема
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color BG_MEDIUM = new Color(30, 30, 40);
    private static final Color BG_LIGHT = new Color(40, 40, 50);
    private static final Color ACCENT_PRIMARY = new Color(124, 77, 255);
    private static final Color ACCENT_SECONDARY = new Color(255, 64, 129);
    private static final Color TEXT_PRIMARY = Color.WHITE;
    private static final Color TEXT_SECONDARY = new Color(176, 176, 208);
    
    public VideoPlayerFrame(Anime anime, User user, MainFrame mainFrame) {
        this.anime = anime;
        this.currentUser = user;
        this.mainFrame = mainFrame;
        this.dataManager = DataManager.getInstance();
        this.currentEpisode = Math.max(1, anime.getWatchedEpisodes() + 1);
        if (currentEpisode > anime.getEpisodes()) {
            currentEpisode = anime.getEpisodes();
        }
        
        initUI();
        startAnimationTimer();
    }
    
    private void initUI() {
        setTitle("Anime Media Player - " + anime.getTitle());
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Обработчик закрытия
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                stopAnimationTimer();
                if (mainFrame != null) {
                    mainFrame.onVideoPlayerClosed();
                }
            }
        });
        
        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);
        setContentPane(mainPanel);
        
        // Верхняя панель
        mainPanel.add(createTopPanel(), BorderLayout.NORTH);
        
        // Центральная панель - видео
        mainPanel.add(createVideoPanel(), BorderLayout.CENTER);
        
        // Нижняя панель - управление
        mainPanel.add(createControlPanel(), BorderLayout.SOUTH);
        
        // Правая панель - информация
        mainPanel.add(createInfoPanel(), BorderLayout.EAST);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_MEDIUM);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Левая часть - название
        JLabel titleLabel = new JLabel(anime.getTitle());
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        // Центр - эпизод
        episodeLabel = new JLabel("Эпизод " + currentEpisode + " из " + anime.getEpisodes());
        episodeLabel.setForeground(ACCENT_SECONDARY);
        episodeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        // Правая часть - рейтинг и жанр
        JLabel infoLabel = new JLabel(
            anime.getGenre() + " | ⭐ " + anime.getRating()
        );
        infoLabel.setForeground(TEXT_SECONDARY);
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(episodeLabel, BorderLayout.CENTER);
        panel.add(infoLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createVideoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createLineBorder(ACCENT_PRIMARY, 2));
        
        // Загружаем изображение аниме
        ImageIcon animeImage = ResourceLoader.loadAnimeImage(anime.getTitle(), 600, 400);
        
        // Создаем панель с изображением и overlay
        videoPlaceholder = new JLabel(animeImage) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!isPlaying) {
                    // Рисуем полупрозрачный overlay
                    g.setColor(new Color(0, 0, 0, 150));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    
                    // Рисуем большую кнопку Play
                    g.setColor(ACCENT_PRIMARY);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 80));
                    FontMetrics fm = g.getFontMetrics();
                    String playIcon = "▶";
                    int x = (getWidth() - fm.stringWidth(playIcon)) / 2;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g.drawString(playIcon, x, y);
                }
            }
        };
        
        videoPlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        videoPlaceholder.setPreferredSize(new Dimension(600, 400));
        videoPlaceholder.setCursor(new Cursor(Cursor.HAND_CURSOR));
        videoPlaceholder.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                togglePlayPause();
            }
        });
        
        panel.add(videoPlaceholder, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_MEDIUM);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Левая часть - навигация по эпизодам
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navPanel.setOpaque(false);
        
        prevButton = createControlButton("⏮", "prev", "Предыдущий эпизод");
        nextButton = createControlButton("⏭", "next", "Следующий эпизод");
        
        navPanel.add(prevButton);
        navPanel.add(nextButton);
        
        // Центральная часть - управление воспроизведением
        JPanel playPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        playPanel.setOpaque(false);
        
        playPauseButton = createControlButton("▶", "play", "Воспроизвести/Пауза");
        JButton stopButton = createControlButton("⏹", "stop", "Остановить");
        
        playPanel.add(playPauseButton);
        playPanel.add(stopButton);
        
        // Ползунок прогресса
        progressSlider = new JSlider(0, 100, 0);
        progressSlider.setPreferredSize(new Dimension(300, 20));
        progressSlider.setBackground(BG_LIGHT);
        progressSlider.setForeground(ACCENT_PRIMARY);
        
        timeLabel = new JLabel("00:00 / 24:00");
        timeLabel.setForeground(TEXT_SECONDARY);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        playPanel.add(progressSlider);
        playPanel.add(timeLabel);
        
        // Правая часть - избранное и закрытие
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        
        favoriteButton = createControlButton(
            anime.isFavorite() ? "❤️" : "🤍", 
            "favorite", 
            "Добавить в избранное"
        );
        updateFavoriteButton();
        
        JButton closeButton = createControlButton("✕", "close", "Закрыть");
        
        rightPanel.add(favoriteButton);
        rightPanel.add(closeButton);
        
        panel.add(navPanel, BorderLayout.WEST);
        panel.add(playPanel, BorderLayout.CENTER);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_MEDIUM);
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 2, 0, 0, ACCENT_PRIMARY),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        
        // Описание
        JLabel descTitle = new JLabel("ОПИСАНИЕ");
        descTitle.setForeground(ACCENT_SECONDARY);
        descTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        descTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea description = new JTextArea(anime.getDescription());
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBackground(BG_LIGHT);
        description.setForeground(TEXT_PRIMARY);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Прогресс
        JLabel progressTitle = new JLabel("ПРОГРЕСС");
        progressTitle.setForeground(ACCENT_SECONDARY);
        progressTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        progressTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JProgressBar progressBar = new JProgressBar(0, anime.getEpisodes());
        progressBar.setValue(anime.getWatchedEpisodes());
        progressBar.setString(anime.getWatchedEpisodes() + "/" + anime.getEpisodes() + " эп.");
        progressBar.setStringPainted(true);
        progressBar.setForeground(ACCENT_PRIMARY);
        progressBar.setBackground(BG_LIGHT);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Список эпизодов
        JLabel episodesTitle = new JLabel("ЭПИЗОДЫ");
        episodesTitle.setForeground(ACCENT_SECONDARY);
        episodesTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        episodesTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel episodesPanel = new JPanel();
        episodesPanel.setLayout(new BoxLayout(episodesPanel, BoxLayout.Y_AXIS));
        episodesPanel.setBackground(BG_LIGHT);
        episodesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        for (int i = 1; i <= anime.getEpisodes(); i++) {
            JButton episodeBtn = createEpisodeButton(i);
            episodesPanel.add(episodeBtn);
            episodesPanel.add(Box.createVerticalStrut(5));
        }
        
        JScrollPane scrollPane = new JScrollPane(episodesPanel);
        scrollPane.setPreferredSize(new Dimension(220, 200));
        scrollPane.setBorder(null);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(descTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(description);
        panel.add(Box.createVerticalStrut(20));
        panel.add(progressTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(progressBar);
        panel.add(Box.createVerticalStrut(20));
        panel.add(episodesTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(scrollPane);
        
        return panel;
    }
    
    private JButton createEpisodeButton(int episodeNumber) {
        JButton button = new JButton("Эпизод " + episodeNumber);
        button.setMaximumSize(new Dimension(200, 35));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        if (episodeNumber == currentEpisode) {
            button.setBackground(ACCENT_PRIMARY);
            button.setForeground(TEXT_PRIMARY);
        } else if (episodeNumber <= anime.getWatchedEpisodes()) {
            button.setBackground(new Color(76, 175, 80)); // Зеленый - просмотрено
            button.setForeground(TEXT_PRIMARY);
        } else {
            button.setBackground(BG_LIGHT);
            button.setForeground(TEXT_SECONDARY);
        }
        
        button.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addActionListener(e -> loadEpisode(episodeNumber));
        
        return button;
    }
    
    private JButton createControlButton(String text, String action, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setBackground(BG_LIGHT);
        button.setForeground(TEXT_PRIMARY);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_PRIMARY);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (action.equals("favorite") && anime.isFavorite()) {
                    button.setBackground(ACCENT_SECONDARY);
                } else {
                    button.setBackground(BG_LIGHT);
                }
            }
        });
        
        button.addActionListener(e -> handleControlAction(action));
        
        return button;
    }
    
    private void handleControlAction(String action) {
        switch (action) {
            case "play":
            case "pause":
                togglePlayPause();
                break;
                
            case "stop":
                stopPlayback();
                break;
                
            case "prev":
                if (currentEpisode > 1) {
                    loadEpisode(currentEpisode - 1);
                }
                break;
                
            case "next":
                if (currentEpisode < anime.getEpisodes()) {
                    loadEpisode(currentEpisode + 1);
                } else {
                    // Если это последний эпизод, отмечаем аниме как просмотренное
                    anime.setWatched(true);
                    JOptionPane.showMessageDialog(this,
                        "Поздравляем! Вы просмотрели все эпизоды! 🎉",
                        "Завершено", JOptionPane.INFORMATION_MESSAGE);
                }
                break;
                
            case "favorite":
                toggleFavorite();
                break;
                
            case "close":
                dispose();
                break;
        }
    }
    
    private void togglePlayPause() {
        isPlaying = !isPlaying;
        if (isPlaying) {
            playPauseButton.setText("⏸");
            playPauseButton.setToolTipText("Пауза");
            startProgressSimulation();
        } else {
            playPauseButton.setText("▶");
            playPauseButton.setToolTipText("Воспроизвести");
            stopProgressSimulation();
        }
        videoPlaceholder.repaint();
    }
    
    private void stopPlayback() {
        isPlaying = false;
        playPauseButton.setText("▶");
        progressValue = 0;
        progressSlider.setValue(0);
        timeLabel.setText("00:00 / 24:00");
        stopProgressSimulation();
        videoPlaceholder.repaint();
    }
    
    private void toggleFavorite() {
        dataManager.toggleFavorite(anime);
        updateFavoriteButton();
    }
    
    private void updateFavoriteButton() {
        if (anime.isFavorite()) {
            favoriteButton.setText("❤️");
            favoriteButton.setBackground(ACCENT_SECONDARY);
            favoriteButton.setToolTipText("Удалить из избранного");
        } else {
            favoriteButton.setText("🤍");
            favoriteButton.setBackground(BG_LIGHT);
            favoriteButton.setToolTipText("Добавить в избранное");
        }
    }
    
    private void loadEpisode(int episode) {
        currentEpisode = episode;
        episodeLabel.setText("Эпизод " + currentEpisode + " из " + anime.getEpisodes());
        
        // Обновляем кнопки эпизодов
        recreateInfoPanel();
        
        // Сбрасываем прогресс
        stopPlayback();
        
        // Ищем видеофайл
        File videoFile = ResourceLoader.getVideoFile(anime.getTitle(), episode);
        if (videoFile != null && videoFile.exists()) {
            JOptionPane.showMessageDialog(this,
                "Готов к воспроизведению: " + videoFile.getName(),
                "Видео загружено", JOptionPane.INFORMATION_MESSAGE);
        } else {
            // Если видео нет, показываем симуляцию
            startProgressSimulation();
        }
    }
    
    private void recreateInfoPanel() {
        Container content = getContentPane();
        content.remove(3); // Удаляем старую info панель
        content.add(createInfoPanel(), BorderLayout.EAST);
        content.revalidate();
        content.repaint();
    }
    
    private void startAnimationTimer() {
        animationTimer = new Timer(100, e -> {
            if (isPlaying) {
                progressValue = (progressValue + 1) % 101;
                progressSlider.setValue(progressValue);
                
                // Симуляция времени
                int totalSeconds = 24 * 60; // 24 минуты
                int currentSeconds = (progressValue * totalSeconds) / 100;
                String currentTime = String.format("%02d:%02d", 
                    currentSeconds / 60, currentSeconds % 60);
                timeLabel.setText(currentTime + " / 24:00");
                
                // Если достигли конца эпизода
                if (progressValue >= 100) {
                    finishEpisode();
                }
            }
        });
    }
    
    private void startProgressSimulation() {
        if (animationTimer != null && !animationTimer.isRunning()) {
            animationTimer.start();
        }
    }
    
    private void stopProgressSimulation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }
    
    private void stopAnimationTimer() {
        if (animationTimer != null) {
            animationTimer.stop();
            animationTimer = null;
        }
    }
    
    private void finishEpisode() {
        isPlaying = false;
        playPauseButton.setText("▶");
        stopProgressSimulation();

        // Отмечаем эпизод как просмотренный
        if (currentEpisode > anime.getWatchedEpisodes()) {
            dataManager.updateWatchedProgress(anime, currentEpisode);
        }
        
        // Предлагаем следующий эпизод
        if (currentEpisode < anime.getEpisodes()) {
            int result = JOptionPane.showConfirmDialog(this,
                "Эпизод завершен! Перейти к следующему?",
                "Следующий эпизод",
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                loadEpisode(currentEpisode + 1);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Вы завершили последний эпизод!",
                "Сериал завершен", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}