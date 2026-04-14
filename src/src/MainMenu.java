package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainMenu extends JFrame {
    private MusicPlayer musicPlayer;
    private JComboBox<AIDifficulty> difficultyCombo;
    private JComboBox<String> levelCombo;
    private List<ChallengeLevel> levels;

    public MainMenu() {
        setTitle("五子棋 · 灵韵棋境");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        initLevels();

        JPanel mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D)g;
                GradientPaint gp = new GradientPaint(0,0,new Color(50,30,20), getWidth(), getHeight(), new Color(120,70,40));
                g2d.setPaint(gp);
                g2d.fillRect(0,0,getWidth(),getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15,15,15,15);

        JLabel titleLabel = new JLabel("五子棋 · 灵韵棋境");
        titleLabel.setFont(new Font("华文行书", Font.BOLD, 48));
        titleLabel.setForeground(new Color(255,215,0));
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2;
        mainPanel.add(titleLabel, gbc);

        Font btnFont = new Font("微软雅黑", Font.BOLD, 20);
        Dimension btnSize = new Dimension(250, 60);

        JButton btnLocal = createStyledButton("👥 本地双人对弈", btnFont, btnSize);
        btnLocal.addActionListener(e -> startGame(GameMode.LOCAL_TWO_PLAYER, AIDifficulty.MEDIUM, null, 0));
        gbc.gridwidth=1; gbc.gridy=1;
        mainPanel.add(btnLocal, gbc);

        JPanel aiPanel = new JPanel(new FlowLayout());
        aiPanel.setOpaque(false);
        JButton btnAI = createStyledButton("🤖 人机对战", btnFont, btnSize);
        difficultyCombo = new JComboBox<>(AIDifficulty.values());
        difficultyCombo.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        difficultyCombo.setBackground(new Color(255,240,200));
        aiPanel.add(btnAI);
        aiPanel.add(difficultyCombo);
        btnAI.addActionListener(e -> {
            AIDifficulty diff = (AIDifficulty) difficultyCombo.getSelectedItem();
            startGame(GameMode.VS_AI, diff, null, 0);
        });
        gbc.gridy=2;
        mainPanel.add(aiPanel, gbc);

        JPanel challengePanel = new JPanel(new FlowLayout());
        challengePanel.setOpaque(false);
        JButton btnChallenge = createStyledButton("🧩 残局闯关", btnFont, btnSize);
        levelCombo = new JComboBox<>();
        for (ChallengeLevel lvl : levels) levelCombo.addItem(lvl.name);
        levelCombo.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        levelCombo.setBackground(new Color(255,240,200));
        challengePanel.add(btnChallenge);
        challengePanel.add(levelCombo);
        btnChallenge.addActionListener(e -> {
            int idx = levelCombo.getSelectedIndex();
            startGame(GameMode.CHALLENGE, AIDifficulty.MEDIUM, levels.get(idx), idx);
        });
        gbc.gridy=3;
        mainPanel.add(challengePanel, gbc);

        JButton btnMusic = createStyledButton("🎵 关闭音乐", btnFont, btnSize);
        musicPlayer = new MusicPlayer();
        musicPlayer.playLoop();
        btnMusic.addActionListener(e -> {
            if (btnMusic.getText().contains("关闭")) {
                musicPlayer.stop();
                btnMusic.setText("🎵 开启音乐");
            } else {
                musicPlayer.playLoop();
                btnMusic.setText("🎵 关闭音乐");
            }
        });
        gbc.gridy=4;
        mainPanel.add(btnMusic, gbc);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, Font font, Dimension size) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setPreferredSize(size);
        btn.setBackground(new Color(210,180,140));
        btn.setForeground(new Color(80,50,20));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(139,69,19), 2),
                new EmptyBorder(10,20,10,20)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(240,210,150)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(210,180,140)); }
        });
        return btn;
    }

    private void initLevels() {
        levels = new ArrayList<>();
        String[] board1 = {
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                ".......BW......",
                ".......BBW.....",
                ".......BW......",
                "...............",
                "...............",
                "...............",
                "...............",
                "..............."
        };
        levels.add(new ChallengeLevel("初出茅庐", board1, PieceColor.BLACK, PieceColor.BLACK, "黑棋三三绝杀，落子中央"));

        String[] board2 = {
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                ".......B.......",
                "......B.B......",
                ".....B...B.....",
                "....B.....B....",
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                "..............."
        };
        levels.add(new ChallengeLevel("长蛇阵", board2, PieceColor.WHITE, PieceColor.WHITE, "白棋如何破解黑棋活四？"));

        String[] board3 = {
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                "........B......",
                ".......WB......",
                "......WWB......",
                ".....WWWB......",
                "...............",
                "...............",
                "...............",
                "...............",
                "...............",
                "..............."
        };
        levels.add(new ChallengeLevel("征子陷阱", board3, PieceColor.BLACK, PieceColor.BLACK, "黑棋连续冲四取胜"));
    }

    private void startGame(GameMode mode, AIDifficulty diff, ChallengeLevel level, int levelIndex) {
        dispose();
        GameController controller;
        if (mode == GameMode.CHALLENGE) {
            controller = new GameController(mode, diff, level, levels, levelIndex);
        } else if (mode == GameMode.VS_AI) {
            controller = new GameController(mode, diff, null, null, 0);
        } else {
            controller = new GameController(mode, AIDifficulty.MEDIUM, null, null, 0);
        }
        JFrame gameFrame = new JFrame("五子棋");
        gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout());
        GamePanel gp = new GamePanel(controller);
        content.add(gp, BorderLayout.CENTER);
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(100,70,40));
        JButton exitBtn = new JButton("返回主菜单");
        exitBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        exitBtn.addActionListener(e -> { controller.disconnect(); gameFrame.dispose(); MainMenu.showMenu(); });
        btnPanel.add(exitBtn);
        content.add(btnPanel, BorderLayout.SOUTH);
        gameFrame.add(content);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setVisible(true);
    }

    public static void showMenu() {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}