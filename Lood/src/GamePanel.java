import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// 棋盘绘制面板
public class GamePanel extends JPanel implements GameListener {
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
        controller.disconnect();

        String msg = (winner == null) ? "平局！" : (winner == PieceColor.BLACK ? "黑棋获胜！" : "白棋获胜！");
        JFrame gameFrame = (JFrame) SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(gameFrame, "游戏结束", false);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JLabel(msg, SwingConstants.CENTER), BorderLayout.CENTER);
        dialog.setSize(200, 100);
        dialog.setLocationRelativeTo(gameFrame);

        Timer timer = new Timer(1500, e -> {
            dialog.dispose();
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