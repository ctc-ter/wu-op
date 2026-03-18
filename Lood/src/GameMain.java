import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

// ==================== 棋子颜色枚举 ====================
enum PieceColor { BLACK, WHITE }

// ==================== 棋盘数据模型 ====================
class Board {
    public static final int SIZE = 15;
    private PieceColor[][] grid;

    public Board() { grid = new PieceColor[SIZE][SIZE]; }

    public boolean placePiece(int row, int col, PieceColor color) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE || grid[row][col] != null) return false;
        grid[row][col] = color;
        return true;
    }

    public void removePiece(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            grid[row][col] = null;
        }
    }

    public PieceColor getPiece(int row, int col) {
        return (row < 0 || row >= SIZE || col < 0 || col >= SIZE) ? null : grid[row][col];
    }

    public boolean checkWin(int row, int col, PieceColor color) {
        int[][] dirs = {{1,0},{0,1},{1,1},{1,-1}};
        for (int[] d : dirs) {
            int cnt = 1;
            for (int step = 1; step < 5; step++) {
                int nr = row + d[0]*step, nc = col + d[1]*step;
                if (nr<0||nr>=SIZE||nc<0||nc>=SIZE||grid[nr][nc]!=color) break;
                cnt++;
            }
            for (int step = 1; step < 5; step++) {
                int nr = row - d[0]*step, nc = col - d[1]*step;
                if (nr<0||nr>=SIZE||nc<0||nc>=SIZE||grid[nr][nc]!=color) break;
                cnt++;
            }
            if (cnt >= 5) return true;
        }
        return false;
    }

    public boolean isFull() {
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++)
                if (grid[i][j] == null) return false;
        return true;
    }

    public void clear() { grid = new PieceColor[SIZE][SIZE]; }
}

// ==================== 游戏监听接口 ====================
interface GameListener {
    void onGameOver(PieceColor winner);
    void onPiecePlaced(int row, int col, PieceColor color);
    void onTurnChanged(PieceColor currentPlayer);
}

// ==================== 游戏模式枚举 ====================
enum GameMode { LOCAL_TWO_PLAYER, VS_AI, NETWORK_SERVER, NETWORK_CLIENT }

// ==================== 增强AI（智能拦截与进攻）====================
class AdvancedAI {
    private static final int[][] DIRS = {{1,0},{0,1},{1,1},{1,-1}};
    private static final int WIN_SCORE = 1000000;
    private static final int LIVE_FOUR = 100000;
    private static final int SLEEP_FOUR = 10000;
    private static final int LIVE_THREE = 5000;
    private static final int SLEEP_THREE = 500;
    private static final int LIVE_TWO = 100;
    private static final int SLEEP_TWO = 10;
    private static final double DEFENSE_RATIO = 0.8;

    private static int[] countDirection(Board board, int row, int col, int dr, int dc, PieceColor color) {
        int cnt = 1;
        int step = 1;
        while (true) {
            int nr = row + dr * step, nc = col + dc * step;
            if (nr < 0 || nr >= Board.SIZE || nc < 0 || nc >= Board.SIZE) break;
            PieceColor p = board.getPiece(nr, nc);
            if (p == color) {
                cnt++;
                step++;
            } else {
                break;
            }
        }
        boolean rightBlocked = (row + dr * step < 0 || row + dr * step >= Board.SIZE ||
                col + dc * step < 0 || col + dc * step >= Board.SIZE ||
                board.getPiece(row + dr * step, col + dc * step) != null);
        step = 1;
        while (true) {
            int nr = row - dr * step, nc = col - dc * step;
            if (nr < 0 || nr >= Board.SIZE || nc < 0 || nc >= Board.SIZE) break;
            PieceColor p = board.getPiece(nr, nc);
            if (p == color) {
                cnt++;
                step++;
            } else {
                break;
            }
        }
        boolean leftBlocked = (row - dr * step < 0 || row - dr * step >= Board.SIZE ||
                col - dc * step < 0 || col - dc * step >= Board.SIZE ||
                board.getPiece(row - dr * step, col - dc * step) != null);
        return new int[]{cnt, leftBlocked ? 1 : 0, rightBlocked ? 1 : 0};
    }

    private static int scorePattern(int cnt, int leftBlocked, int rightBlocked) {
        if (cnt >= 5) return WIN_SCORE;
        if (cnt == 4) {
            if (leftBlocked == 0 && rightBlocked == 0) return LIVE_FOUR;
            else return SLEEP_FOUR;
        }
        if (cnt == 3) {
            if (leftBlocked == 0 && rightBlocked == 0) return LIVE_THREE;
            else return SLEEP_THREE;
        }
        if (cnt == 2) {
            if (leftBlocked == 0 && rightBlocked == 0) return LIVE_TWO;
            else return SLEEP_TWO;
        }
        return 0;
    }

    private static int evaluatePosition(Board board, int row, int col, PieceColor color) {
        int totalScore = 0;
        for (int[] d : DIRS) {
            int[] res = countDirection(board, row, col, d[0], d[1], color);
            totalScore += scorePattern(res[0], res[1], res[2]);
        }
        return totalScore;
    }

    private static boolean wouldWin(Board board, int row, int col, PieceColor color) {
        board.placePiece(row, col, color);
        boolean win = board.checkWin(row, col, color);
        board.removePiece(row, col);
        return win;
    }

    public static int[] getBestMove(Board board, PieceColor aiColor) {
        PieceColor playerColor = (aiColor == PieceColor.BLACK) ? PieceColor.WHITE : PieceColor.BLACK;
        int bestRow = -1, bestCol = -1;
        int maxScore = -1;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.getPiece(row, col) != null) continue;
                if (wouldWin(board, row, col, aiColor)) {
                    return new int[]{row, col};
                }
            }
        }

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.getPiece(row, col) != null) continue;
                if (wouldWin(board, row, col, playerColor)) {
                    return new int[]{row, col};
                }
            }
        }

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.getPiece(row, col) != null) continue;
                int attackScore = evaluatePosition(board, row, col, aiColor);
                int defenseScore = (int)(evaluatePosition(board, row, col, playerColor) * DEFENSE_RATIO);
                int total = attackScore + defenseScore;
                if (total > maxScore) {
                    maxScore = total;
                    bestRow = row; bestCol = col;
                }
            }
        }

        return new int[]{bestRow, bestCol};
    }
}

// ==================== 网络管理器 ====================
class NetworkManager {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameController controller;
    private volatile boolean connected = false;

    public NetworkManager(GameController controller, boolean isServer, String host, int port) throws IOException {
        this.controller = controller;
        if (isServer) {
            ServerSocket serverSocket = new ServerSocket(port);
            socket = serverSocket.accept();
            serverSocket.close();
        } else {
            socket = new Socket(host, port);
        }
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        connected = true;
        new Thread(this::receiveMoves).start();
    }

    private void receiveMoves() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    int row = Integer.parseInt(parts[0]);
                    int col = Integer.parseInt(parts[1]);
                    SwingUtilities.invokeLater(() -> controller.processOpponentMove(row, col));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            close();
        }
    }

    public void sendMove(int row, int col) {
        if (connected) {
            out.println(row + "," + col);
        }
    }

    public void close() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }
}

// ==================== 游戏控制器（增加 disconnect 方法）====================
class GameController {
    private Board board;
    private PieceColor currentPlayer;
    private boolean gameOver;
    private GameListener listener;
    private GameMode mode;
    private NetworkManager netMgr;
    private boolean isMyTurn;
    private PieceColor localColor;

    public GameController(GameMode mode, String... netParams) {
        this.board = new Board();
        this.currentPlayer = PieceColor.BLACK;
        this.gameOver = false;
        this.mode = mode;

        if (mode == GameMode.NETWORK_SERVER) {
            localColor = PieceColor.BLACK;
            isMyTurn = true;
            try {
                netMgr = new NetworkManager(this, true, null, Integer.parseInt(netParams[0]));
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "服务器启动失败：" + e.getMessage());
                System.exit(1);
            }
        } else if (mode == GameMode.NETWORK_CLIENT) {
            localColor = PieceColor.WHITE;
            isMyTurn = false;
            try {
                netMgr = new NetworkManager(this, false, netParams[0], Integer.parseInt(netParams[1]));
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "连接服务器失败：" + e.getMessage());
                System.exit(1);
            }
        }
    }

    public void setListener(GameListener listener) { this.listener = listener; }

    // 主动断开网络连接（用于退出游戏时）
    public void disconnect() {
        if (netMgr != null) {
            netMgr.close();
        }
    }

    public void playerMove(int row, int col) {
        if (gameOver) return;
        if (mode == GameMode.NETWORK_SERVER || mode == GameMode.NETWORK_CLIENT) {
            if (!isMyTurn || (currentPlayer != localColor)) return;
        }
        if (!board.placePiece(row, col, currentPlayer)) return;

        if (listener != null) listener.onPiecePlaced(row, col, currentPlayer);
        if (netMgr != null) netMgr.sendMove(row, col);

        if (board.checkWin(row, col, currentPlayer)) {
            gameOver = true;
            if (listener != null) listener.onGameOver(currentPlayer);
            return;
        }
        if (board.isFull()) {
            gameOver = true;
            if (listener != null) listener.onGameOver(null);
            return;
        }

        currentPlayer = (currentPlayer == PieceColor.BLACK) ? PieceColor.WHITE : PieceColor.BLACK;
        if (mode == GameMode.NETWORK_SERVER || mode == GameMode.NETWORK_CLIENT) {
            isMyTurn = !isMyTurn;
        }
        if (listener != null) listener.onTurnChanged(currentPlayer);

        if (mode == GameMode.VS_AI && currentPlayer == PieceColor.WHITE && !gameOver) {
            Timer timer = new Timer(200, e -> aiMove());
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void aiMove() {
        if (gameOver || currentPlayer != PieceColor.WHITE) return;
        int[] move = AdvancedAI.getBestMove(board, PieceColor.WHITE);
        if (move[0] >= 0 && move[1] >= 0) {
            playerMove(move[0], move[1]);
        }
    }

    public void processOpponentMove(int row, int col) {
        if (gameOver) return;
        if (!board.placePiece(row, col, currentPlayer)) return;

        if (listener != null) listener.onPiecePlaced(row, col, currentPlayer);

        if (board.checkWin(row, col, currentPlayer)) {
            gameOver = true;
            if (listener != null) listener.onGameOver(currentPlayer);
            return;
        }
        if (board.isFull()) {
            gameOver = true;
            if (listener != null) listener.onGameOver(null);
            return;
        }

        currentPlayer = (currentPlayer == PieceColor.BLACK) ? PieceColor.WHITE : PieceColor.BLACK;
        isMyTurn = !isMyTurn;
        if (listener != null) listener.onTurnChanged(currentPlayer);
    }

    public void restart() {
        board.clear();
        currentPlayer = PieceColor.BLACK;
        gameOver = false;
        if (mode == GameMode.NETWORK_SERVER) {
            isMyTurn = true;
        } else if (mode == GameMode.NETWORK_CLIENT) {
            isMyTurn = false;
        }
        if (listener != null) listener.onTurnChanged(currentPlayer);
    }

    public Board getBoard() { return board; }
    public PieceColor getCurrentPlayer() { return currentPlayer; }
    public boolean isMyTurn() { return (mode != GameMode.NETWORK_SERVER && mode != GameMode.NETWORK_CLIENT) || isMyTurn; }
    public GameMode getMode() { return mode; }
}

// ==================== 棋盘绘制面板 ====================
class GamePanel extends JPanel implements GameListener {
    private static final int CELL_SIZE = 40, MARGIN = 30;
    private GameController controller;
    private Board board;
    private int hoverRow = -1, hoverCol = -1;

    public GamePanel(GameController controller) {
        this.controller = controller;
        this.board = controller.getBoard();
        controller.setListener(this);
        setPreferredSize(new Dimension(MARGIN*2 + (Board.SIZE-1)*CELL_SIZE, MARGIN*2 + (Board.SIZE-1)*CELL_SIZE));
        setBackground(new Color(222,184,135));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getX(), e.getY());
            }
        });
    }

    private void handleClick(int mouseX, int mouseY) {
        boolean canPlay = false;
        if (controller.getMode() == GameMode.LOCAL_TWO_PLAYER) {
            canPlay = true;
        } else if (controller.getMode() == GameMode.VS_AI) {
            canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK);
        } else if (controller.getMode() == GameMode.NETWORK_SERVER) {
            canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK && controller.isMyTurn());
        } else if (controller.getMode() == GameMode.NETWORK_CLIENT) {
            canPlay = (controller.getCurrentPlayer() == PieceColor.WHITE && controller.isMyTurn());
        }
        if (!canPlay) return;

        int col = Math.round((float)(mouseX - MARGIN) / CELL_SIZE);
        int row = Math.round((float)(mouseY - MARGIN) / CELL_SIZE);
        if (row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE) {
            controller.playerMove(row, col);
        }
    }

    private void updateHover(int mouseX, int mouseY) {
        int col = Math.round((float)(mouseX - MARGIN) / CELL_SIZE);
        int row = Math.round((float)(mouseY - MARGIN) / CELL_SIZE);
        if (row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE) {
            if (hoverRow != row || hoverCol != col) {
                hoverRow = row;
                hoverCol = col;
                repaint();
            }
        } else if (hoverRow != -1 || hoverCol != -1) {
            hoverRow = -1;
            hoverCol = -1;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Color.BLACK);

        for (int i = 0; i < Board.SIZE; i++) {
            g2d.drawLine(MARGIN, MARGIN + i*CELL_SIZE, MARGIN + (Board.SIZE-1)*CELL_SIZE, MARGIN + i*CELL_SIZE);
            g2d.drawLine(MARGIN + i*CELL_SIZE, MARGIN, MARGIN + i*CELL_SIZE, MARGIN + (Board.SIZE-1)*CELL_SIZE);
        }

        int[] stars = {3,7,11};
        for (int r : stars) for (int c : stars) g2d.fillOval(MARGIN + c*CELL_SIZE-4, MARGIN + r*CELL_SIZE-4, 8, 8);

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                PieceColor p = board.getPiece(row, col);
                if (p != null) {
                    int x = MARGIN + col*CELL_SIZE - 15;
                    int y = MARGIN + row*CELL_SIZE - 15;
                    g2d.setColor(p == PieceColor.BLACK ? Color.BLACK : Color.WHITE);
                    g2d.fillOval(x, y, 30, 30);
                    if (p == PieceColor.WHITE) {
                        g2d.setColor(Color.BLACK);
                        g2d.drawOval(x, y, 30, 30);
                    }
                }
            }
        }

        if (hoverRow >= 0 && hoverCol >= 0 && board.getPiece(hoverRow, hoverCol) == null) {
            boolean canPlay = false;
            if (controller.getMode() == GameMode.LOCAL_TWO_PLAYER) {
                canPlay = true;
            } else if (controller.getMode() == GameMode.VS_AI) {
                canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK);
            } else if (controller.getMode() == GameMode.NETWORK_SERVER) {
                canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK && controller.isMyTurn());
            } else if (controller.getMode() == GameMode.NETWORK_CLIENT) {
                canPlay = (controller.getCurrentPlayer() == PieceColor.WHITE && controller.isMyTurn());
            }
            if (canPlay) {
                int centerX = MARGIN + hoverCol * CELL_SIZE;
                int centerY = MARGIN + hoverRow * CELL_SIZE;
                g2d.setColor(new Color(255, 255, 0, 100));
                g2d.fillOval(centerX - 10, centerY - 10, 20, 20);
            }
        }
    }

    @Override
    public void onGameOver(PieceColor winner) {
        String msg = (winner == null) ? "平局！" : (winner == PieceColor.BLACK ? "黑棋获胜！" : "白棋获胜！");

        JFrame gameFrame = (JFrame) SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(gameFrame, "游戏结束", false);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JLabel(msg, SwingConstants.CENTER), BorderLayout.CENTER);
        dialog.setSize(200, 100);
        dialog.setLocationRelativeTo(gameFrame);

        Timer timer = new Timer(1500, e -> {
            dialog.dispose();
            controller.disconnect(); // 断开网络连接
            gameFrame.dispose();
            MainMenu.showMenu();
        });
        timer.setRepeats(false);
        timer.start();

        dialog.setVisible(true);
    }

    @Override
    public void onPiecePlaced(int row, int col, PieceColor color) { repaint(); }

    @Override
    public void onTurnChanged(PieceColor currentPlayer) {
        JFrame top = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (top != null) {
            String modeStr = "";
            if (controller.getMode() == GameMode.VS_AI) modeStr = "人机对战 - ";
            else if (controller.getMode() == GameMode.NETWORK_SERVER || controller.getMode() == GameMode.NETWORK_CLIENT) modeStr = "网络对战 - ";
            top.setTitle("五子棋 " + modeStr + "当前: " + (currentPlayer == PieceColor.BLACK ? "黑棋" : "白棋"));
        }
    }
}

// ==================== 主菜单窗口 ====================
class MainMenu extends JFrame {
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
        dispose(); // 关闭菜单
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController(mode, params);
            JFrame gameFrame = new JFrame("五子棋");
            gameFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // 只关闭当前窗口

            // 创建按钮面板，包含退出按钮
            JPanel buttonPanel = new JPanel();
            JButton exitButton = new JButton("退出游戏");
            exitButton.addActionListener(e -> {
                controller.disconnect();   // 断开网络连接
                gameFrame.dispose();       // 关闭游戏窗口
                MainMenu.showMenu();        // 返回主菜单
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

// ==================== 启动类 ====================
public class GameMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}