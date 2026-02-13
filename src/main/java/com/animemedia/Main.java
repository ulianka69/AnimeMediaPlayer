package main.java.com.animemedia;

import main.java.com.animemedia.auth.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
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
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}