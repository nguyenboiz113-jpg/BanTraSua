import gui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Nếu không set được look and feel hệ thống thì dùng mặc định 1
            }
            new MainFrame().setVisible(true);
        });
    }
}
