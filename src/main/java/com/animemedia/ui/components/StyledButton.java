package main.java.com.animemedia.ui.components;

import main.java.com.animemedia.utils.StyleManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class StyledButton extends JButton {
    private String styleType = "primary";
    private boolean isHovered = false;
    private boolean isPressed = false;
    private float elevation = 0f;
    private Color rippleColor = new Color(255, 255, 255, 50);
    private Point ripplePoint = null;
    private Timer rippleTimer;
    private float rippleRadius = 0f;

    public StyledButton(String text) {
        super(text);
        initButton();
        setupEffects();
        setupAnimations();
    }

    public StyledButton(String text, String styleType) {
        super(text);
        this.styleType = styleType;
        initButton();
        setupEffects();
        setupAnimations();
    }

    public StyledButton(Icon icon, String styleType) {
        super(icon);
        this.styleType = styleType;
        initButton();
        setupEffects();
        setupAnimations();
    }

    private void initButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Настройки в зависимости от типа
        switch (styleType) {
            case "primary":
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBorder(new EmptyBorder(12, 24, 12, 24));
                break;

            case "secondary":
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBorder(new EmptyBorder(12, 24, 12, 24));
                break;

            case "outline":
                setForeground(StyleManager.getColor("primary"));
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setBorder(new EmptyBorder(10, 22, 10, 22));
                break;

            case "icon":
                setBorder(new EmptyBorder(8, 8, 8, 8));
                break;

            default:
                setForeground(StyleManager.getColor("text-primary"));
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setBorder(new EmptyBorder(10, 20, 10, 20));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Рисуем тень
        drawShadow(g2);

        // Основная форма кнопки
        drawButtonShape(g2);

        // Эффект ripple
        drawRippleEffect(g2);

        // Текст или иконка
        drawContent(g2);

        g2.dispose();
    }

    private void drawShadow(Graphics2D g2) {
        int shadowSize = (int) (elevation * 2);
        Color shadowColor = new Color(0, 0, 0, (int)(30 + elevation * 20));

        for (int i = 0; i < shadowSize; i++) {
            float opacity = (float)(shadowSize - i) / shadowSize;
            g2.setColor(new Color(0, 0, 0, (int)(shadowColor.getAlpha() * opacity)));
            g2.fill(new RoundRectangle2D.Float(
                i, i + elevation,
                getWidth() - i*2, getHeight() - i*2,
                25, 25
            ));
        }
    }

    private void drawButtonShape(Graphics2D g2) {
        RoundRectangle2D buttonShape = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25);

        // Градиентный фон
        GradientPaint gradient = getButtonGradient();
        g2.setPaint(gradient);
        g2.fill(buttonShape);

        // Обводка
        if (styleType.equals("outline")) {
            g2.setColor(StyleManager.getColor("primary"));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(buttonShape);
        }

        // Эффект нажатия
        if (isPressed) {
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fill(buttonShape);
        }
    }

    private GradientPaint getButtonGradient() {
        Color startColor, endColor;

        switch (styleType) {
            case "primary":
                startColor = StyleManager.getColor("primary");
                endColor = isHovered ?
                    StyleManager.getColor("primary").brighter() :
                    StyleManager.getColor("primary");
                break;

            case "secondary":
                startColor = StyleManager.getColor("secondary");
                endColor = isHovered ?
                    StyleManager.getColor("secondary").brighter() :
                    StyleManager.getColor("secondary");
                break;

            case "outline":
                startColor = Color.WHITE;
                endColor = isHovered ?
                    new Color(240, 240, 255) :
                    Color.WHITE;
                break;

            default:
                startColor = StyleManager.getColor("surface");
                endColor = isHovered ?
                    StyleManager.getColor("surface").brighter() :
                    StyleManager.getColor("surface");
        }

        return new GradientPaint(
            0, 0, startColor,
            0, getHeight(), endColor
        );
    }

    private void drawRippleEffect(Graphics2D g2) {
        if (ripplePoint != null && rippleRadius > 0) {
            g2.setColor(rippleColor);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                1 - rippleRadius / Math.min(getWidth(), getHeight())));
            g2.fillOval(
                (int)(ripplePoint.x - rippleRadius),
                (int)(ripplePoint.y - rippleRadius),
                (int)(rippleRadius * 2),
                (int)(rippleRadius * 2)
            );
        }
    }

    private void drawContent(Graphics2D g2) {
        // Сохраняем оригинальный цвет для текста
        Color originalColor = getForeground();

        // Рисуем текст с тенью для лучшей читаемости
        if (getText() != null && !getText().isEmpty()) {
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();

            // Тень текста
            g2.setColor(new Color(0, 0, 0, 100));
            g2.drawString(getText(),
                (getWidth() - fm.stringWidth(getText())) / 2 + 1,
                (getHeight() + fm.getAscent()) / 2 - 1 + 1
            );

            // Основной текст
            g2.setColor(originalColor);
            g2.drawString(getText(),
                (getWidth() - fm.stringWidth(getText())) / 2,
                (getHeight() + fm.getAscent()) / 2 - 1
            );
        }

        // Рисуем иконку
        if (getIcon() != null) {
            Icon icon = getIcon();
            int iconX = (getWidth() - icon.getIconWidth()) / 2;
            int iconY = (getHeight() - icon.getIconHeight()) / 2;
            icon.paintIcon(this, g2, iconX, iconY);
        }
    }

    private void setupEffects() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                startHoverAnimation(true);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                startHoverAnimation(false);
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                startRippleEffect(e.getPoint());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    private void setupAnimations() {
        // Таймер для анимации ripple
        rippleTimer = new Timer(16, e -> {
            rippleRadius += 10;
            if (rippleRadius > Math.max(getWidth(), getHeight()) * 1.5) {
                rippleTimer.stop();
                rippleRadius = 0;
                ripplePoint = null;
            }
            repaint();
        });
    }

    private void startHoverAnimation(boolean hoverIn) {
        Timer hoverTimer = new Timer(16, null);
        final float[] targetElevation = {hoverIn ? 3f : 0f};
        final float[] currentElevation = {elevation};

        hoverTimer.addActionListener(e -> {
            float speed = 0.3f;
            if (currentElevation[0] < targetElevation[0]) {
                currentElevation[0] = Math.min(targetElevation[0], currentElevation[0] + speed);
            } else {
                currentElevation[0] = Math.max(targetElevation[0], currentElevation[0] - speed);
            }

            elevation = currentElevation[0];
            repaint();

            if (Math.abs(currentElevation[0] - targetElevation[0]) < 0.1f) {
                ((Timer)e.getSource()).stop();
            }
        });
        hoverTimer.start();
    }

    private void startRippleEffect(Point point) {
        ripplePoint = point;
        rippleRadius = 0;
        rippleTimer.start();
    }

    public void setStyleType(String styleType) {
        this.styleType = styleType;
        initButton();
        repaint();
    }

    public String getStyleType() {
        return styleType;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(enabled ?
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) :
            Cursor.getDefaultCursor());
        repaint();
    }
}