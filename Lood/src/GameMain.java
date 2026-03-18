import javax.swing.*;

// 程序入口
public class GameMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}