package main.java.com.animemedia.utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class StyleManager {
    private static Map<String, Color> colors = new HashMap<>();
    private static Font defaultFont = new Font("Segoe UI", Font.PLAIN, 14);
    private static Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    private static Font titleFont = new Font("Segoe UI", Font.BOLD, 28);

    static {
        // Инициализация цветовой палитры
        colors.put("primary", new Color(255, 64, 129));     // Розовый акцент
        colors.put("secondary", new Color(124, 77, 255));   // Фиолетовый
        colors.put("background", new Color(30, 30, 46));    // Темный фон
        colors.put("surface", new Color(40, 40, 60));       // Поверхности
        colors.put("text-primary", Color.WHITE);            // Основной текст
        colors.put("text-secondary", new Color(176, 176, 208)); // Вторичный текст
        colors.put("success", new Color(76, 175, 80));      // Успех
        colors.put("warning", new Color(255, 152, 0));      // Предупреждение
        colors.put("error", new Color(244, 67, 54));        // Ошибка
        colors.put("info", new Color(33, 150, 243));        // Информация
        colors.put("border", new Color(124, 77, 255));      // Цвет рамки
        colors.put("input-bg", new Color(50, 50, 70));      // Фон полей ввода
    }

    // Применение стилей к кнопке
    public static void styleButton(JButton button, String styleType) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(boldFont);

        // Устанавливаем предпочтительный размер для кнопок
        Dimension buttonSize = new Dimension(250, 45);
        button.setPreferredSize(buttonSize);
        button.setMinimumSize(buttonSize);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        switch (styleType) {
            case "primary":
                button.setBackground(colors.get("primary"));
                button.setForeground(Color.WHITE);
                button.setBorder(new RoundedBorder(25, colors.get("primary"), 10));
                break;

            case "secondary":
                button.setBackground(colors.get("secondary"));
                button.setForeground(Color.WHITE);
                button.setBorder(new RoundedBorder(25, colors.get("secondary"), 10));
                break;

            case "outline":
                button.setBackground(Color.WHITE);
                button.setForeground(colors.get("primary"));
                button.setBorder(new CompoundBorder(
                    new LineBorder(colors.get("primary"), 2),
                    new EmptyBorder(10, 20, 10, 20)
                ));
                break;

            default:
                button.setBackground(colors.get("surface"));
                button.setForeground(colors.get("text-primary"));
                button.setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = button.getBackground();

            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });
    }

    public static void styleTextField(JTextField textField) {
        textField.setBackground(colors.get("input-bg"));
        textField.setForeground(colors.get("text-primary"));
        textField.setCaretColor(Color.WHITE);
        textField.setFont(defaultFont);

        // Устанавливаем размер для полей ввода
        Dimension fieldSize = new Dimension(250, 40);
        textField.setPreferredSize(fieldSize);
        textField.setMinimumSize(fieldSize);
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        // Без внутренних отступов в EmptyBorder - они мешают компоновке
        Border border = new CompoundBorder(
            new LineBorder(colors.get("border"), 2),
            new EmptyBorder(0, 10, 0, 10)  // Минимальные отступы
        );
        textField.setBorder(border);

        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                textField.setBorder(new CompoundBorder(
                    new LineBorder(colors.get("primary"), 2),
                    new EmptyBorder(0, 10, 0, 10)
                ));
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                textField.setBorder(new CompoundBorder(
                    new LineBorder(colors.get("border"), 2),
                    new EmptyBorder(0, 10, 0, 10)
                ));
            }
        });
    }

    // Применение стилей к панели
    public static void stylePanel(JPanel panel, String styleType) {
        switch (styleType) {
            case "glass":
                panel.setBackground(new Color(255, 255, 255, 30));
                panel.setBorder(new EmptyBorder(20, 20, 20, 20));
                break;

            case "card":
                panel.setBackground(colors.get("surface"));
                panel.setBorder(new CompoundBorder(
                    new LineBorder(colors.get("primary"), 2),
                    new EmptyBorder(15, 15, 15, 15)
                ));
                break;

            case "black":
                // Градиентный фон
                panel.setLayout(new BorderLayout());
                GradientPanel gradientPanel = new GradientPanel();
                panel.add(gradientPanel, BorderLayout.CENTER);
                break;

            default:
                panel.setBackground(colors.get("background"));
        }
    }

    // Применение стилей к метке
    public static void styleLabel(JLabel label, String styleType) {
        label.setFont(defaultFont);

        switch (styleType) {
            case "title":
                label.setFont(titleFont);
                label.setForeground(colors.get("text-primary"));
                break;

            case "subtitle":
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                label.setForeground(colors.get("text-secondary"));
                break;

            case "error":
                label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                label.setForeground(colors.get("error"));
                break;

            default:
                label.setForeground(colors.get("text-primary"));
        }
    }

    // Получение цвета
    public static Color getColor(String colorName) {
        return colors.getOrDefault(colorName, Color.WHITE);
    }

    // Получение шрифта
    public static Font getFont(String fontType) {
        switch (fontType) {
            case "bold": return boldFont;
            case "title": return titleFont;
            default: return defaultFont;
        }
    }

    // Класс для скругленных границ
    private static class RoundedBorder implements Border {
        private int radius;
        private Color color;
        private int thickness;

        RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        public boolean isBorderOpaque() {
            return true;
        }

        public void paintBorder(Component c, Graphics g, int x, int y,
                               int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            g2d.drawRoundRect(x + thickness/2, y + thickness/2,
                             width - thickness, height - thickness,
                             radius, radius);
            g2d.dispose();
        }
    }

    // Класс для градиентной панели
    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            Color color1 = colors.get("background");
            Color color2 = new Color(22, 33, 62); // #16213e
            Color color3 = new Color(15, 52, 96); // #0f3460

            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color3);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
