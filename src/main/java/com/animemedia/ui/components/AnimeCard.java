package main.java.com.animemedia.ui.components;

import main.java.com.animemedia.database.DataManager;
import main.java.com.animemedia.database.models.Anime;
import main.java.com.animemedia.utils.ResourceLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class AnimeCard extends JPanel {
    private Anime anime;
    private JLabel imageLabel;
    private JLabel titleLabel;
    private JButton favoriteButton;
    private JButton watchButton;
    private JProgressBar progressBar;
    private List<ActionListener> actionListeners;
    private DataManager dataManager;

    // Цвета
    private static final Color DARK_BG = new Color(40, 40, 60);
    private static final Color DARKER_BG = new Color(30, 30, 46);
    private static final Color ACCENT_COLOR = new Color(124, 77, 255);
    private static final Color FAVORITE_COLOR = new Color(255, 64, 129);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color SECONDARY_TEXT = new Color(176, 176, 208);
    private static final Color BUTTON_BG = new Color(30, 30, 46);
    private static final Color BUTTON_HOVER = new Color(124, 77, 255);

    public AnimeCard(Anime anime) {
        this.anime = anime;
        this.actionListeners = new ArrayList<>();
        this.dataManager = DataManager.getInstance();
        initUI();
        updateFavoriteButton();
        updateProgressBar();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(280, 480));
        setBackground(DARK_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Верхняя часть - изображение
        JPanel imagePanel = createImagePanel();

        // Центральная часть - информация
        JPanel infoPanel = createInfoPanel();

        // Нижняя часть - кнопки и прогресс
        JPanel bottomPanel = createBottomPanel();

        add(imagePanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setupHoverEffects();
    }

    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(250, 180));
        panel.setBackground(DARKER_BG);
        panel.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));

        imageLabel = new JLabel("", SwingConstants.CENTER);
        imageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        imageLabel.setForeground(SECONDARY_TEXT);
        panel.add(imageLabel, BorderLayout.CENTER);

        loadImage();

        return panel;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        titleLabel = new JLabel("<html><div style='text-align: center;'><b>" +
                               anime.getTitle() + "</b></div></html>");
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel badgesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        badgesPanel.setOpaque(false);

        badgesPanel.add(createBadge(anime.getGenre(), new Color(255, 64, 129)));
        badgesPanel.add(createBadge(anime.getEpisodes() + " эп.", new Color(33, 150, 243)));
        badgesPanel.add(createBadge("⭐ " + anime.getRating(), new Color(76, 175, 80)));

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(badgesPanel);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        progressBar = new JProgressBar(0, anime.getEpisodes());
        progressBar.setValue(anime.getWatchedEpisodes());
        progressBar.setStringPainted(true);
        progressBar.setString(anime.getWatchedEpisodes() + "/" + anime.getEpisodes() + " эп.");
        progressBar.setForeground(ACCENT_COLOR);
        progressBar.setBackground(DARKER_BG);
        progressBar.setPreferredSize(new Dimension(250, 20));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);

        // Кнопка избранного - без белого фона
        favoriteButton = new JButton("⭐ В избранное");
        favoriteButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        favoriteButton.setBackground(BUTTON_BG);
        favoriteButton.setForeground(TEXT_COLOR);
        favoriteButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        favoriteButton.setFocusPainted(false);
        favoriteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        favoriteButton.setOpaque(true);
        favoriteButton.setBorderPainted(false);

        // Кнопка просмотра - без белого фона
        watchButton = new JButton("▶ Смотреть");
        watchButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        watchButton.setBackground(BUTTON_BG);
        watchButton.setForeground(TEXT_COLOR);
        watchButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        watchButton.setFocusPainted(false);
        watchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        watchButton.setOpaque(true);
        watchButton.setBorderPainted(false);

        // Эффекты наведения для кнопок
        setupButtonHover(favoriteButton, BUTTON_BG, FAVORITE_COLOR);
        setupButtonHover(watchButton, BUTTON_BG, BUTTON_HOVER);

        favoriteButton.addActionListener(e -> toggleFavorite());
        watchButton.addActionListener(e -> firePlayEvent());

        buttonPanel.add(favoriteButton);
        buttonPanel.add(watchButton);

        panel.add(progressBar);
        panel.add(Box.createVerticalStrut(10));
        panel.add(buttonPanel);

        return panel;
    }

    private void setupButtonHover(JButton button, Color normal, Color hover) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button == favoriteButton && anime.isFavorite()) {
                    button.setBackground(FAVORITE_COLOR);
                } else {
                    button.setBackground(normal);
                }
            }
        });
    }

    private JLabel createBadge(String text, Color color) {
        JLabel badge = new JLabel(" " + text + " ");
        badge.setForeground(TEXT_COLOR);
        badge.setBackground(color);
        badge.setOpaque(true);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.brighter(), 1),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
        return badge;

}

    private void setupHoverEffects() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(new Color(50, 50, 70));
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(DARK_BG);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(60, 60, 80), 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    firePlayEvent();
                }
            }
        });
    }

    private void toggleFavorite() {
        dataManager.toggleFavorite(anime);
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        if (anime.isFavorite()) {
            favoriteButton.setText("⭐ В избранном");
            favoriteButton.setBackground(FAVORITE_COLOR);
        } else {
            favoriteButton.setText("⭐ В избранное");
            favoriteButton.setBackground(BUTTON_BG);
        }
    }

    private void updateProgressBar() {
        progressBar.setValue(anime.getWatchedEpisodes());
        progressBar.setString(anime.getWatchedEpisodes() + "/" + anime.getEpisodes() + " эп.");

        if (anime.isWatched()) {
            progressBar.setForeground(new Color(76, 175, 80));
        }
    }

    public void markEpisodeWatched(int episode) {
        if (episode <= anime.getEpisodes()) {
            anime.setWatchedEpisodes(episode);
            dataManager.updateWatchedProgress(anime, episode);
            updateProgressBar();
            repaint();
        }
    }

    private void loadImage() {
        ImageIcon icon = ResourceLoader.loadAnimeImage(anime.getTitle(), 240, 170);
        imageLabel.setIcon(icon);
        imageLabel.setText("");
    }

    public void addActionListener(ActionListener listener) {
        actionListeners.add(listener);
    }

    private void firePlayEvent() {
        ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "play");
        for (ActionListener listener : actionListeners) {
            listener.actionPerformed(event);
        }
    }

    public Anime getAnime() {
        return anime;
    }
}