import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("五子棋 - 选择模式");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton btnLocal = new JButton("本地双人");
        JButton btnAI = new JButton("人机对战");
        JButton btnServer = new JButton("创建房间（服务器）");
        JButton btnClient = new JButton("加入房间（客户端）");

        btnLocal.addActionListener(e -> startGame(GameMode.LOCAL_TWO_PLAYER));
        btnAI.addActionListener(e -> startGame(GameMode.VS_AI));
        btnServer.addActionListener(e -> {
            String portStr = JOptionPane.showInputDialog(this, "请输入端口号:", "8888");
            if (portStr != null) startGame(GameMode.NETWORK_SERVER, portStr.trim());
        });
        btnClient.addActionListener(e -> {
            String addr = JOptionPane.showInputDialog(this, "请输入服务器IP:", "127.0.0.1");
            if (addr == null) return;
            String portStr = JOptionPane.showInputDialog(this, "请输入端口号:", "8888");
            if (portStr != null) startGame(GameMode.NETWORK_CLIENT, addr.trim(), portStr.trim());
        });

        add(btnLocal); add(btnAI); add(btnServer); add(btnClient);
        pack();
        setLocationRelativeTo(null);
    }

    private void startGame(GameMode mode, String... params) {
        dispose();
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController(mode, params);
            if (mode == GameMode.NETWORK_CLIENT && controller.getMode() == GameMode.NETWORK_CLIENT && controller.getBoard() == null) {
                return;
            }
            JFrame gameFrame = new JFrame("五子棋");
            gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            // 添加窗口监听器，确保关闭时断开网络连接
            gameFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    controller.disconnect();
                }
            });

            JPanel buttonPanel = new JPanel();
            JButton exitButton = new JButton("退出游戏");
            exitButton.addActionListener(e -> {
                controller.disconnect();
                gameFrame.dispose();
                MainMenu.showMenu();
            });
            buttonPanel.add(exitButton);

            gameFrame.setLayout(new BorderLayout());
            gameFrame.add(new GamePanel(controller), BorderLayout.CENTER);
            gameFrame.add(buttonPanel, BorderLayout.SOUTH);

            gameFrame.pack();
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setResizable(false);
            gameFrame.setVisible(true);
        });
    }

    public static void showMenu() {
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });
    }
}