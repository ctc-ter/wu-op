package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements GameListener {
    private static final int CELL_SIZE = 45, MARGIN = 40;
    private GameController controller;
    private Board board;
    private int hoverRow = -1, hoverCol = -1;
    private BufferedImage backgroundImage;

    public GamePanel(GameController controller) {
        this.controller = controller;
        this.board = controller.getBoard();
        controller.setListener(this);
        setPreferredSize(new Dimension(MARGIN*2+(Board.SIZE-1)*CELL_SIZE, MARGIN*2+(Board.SIZE-1)*CELL_SIZE));
        setBackground(new Color(210, 180, 140));
        backgroundImage = createGradientImage();

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { handleClick(e.getX(), e.getY()); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) { updateHover(e.getX(), e.getY()); }
        });
    }

    private BufferedImage createGradientImage() {
        int w = getPreferredSize().width, h = getPreferredSize().height;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        GradientPaint gp = new GradientPaint(0, 0, new Color(230, 200, 150), w, h, new Color(180, 130, 80));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);
        g2d.dispose();
        return img;
    }

    private void handleClick(int mx, int my) {
        boolean canPlay = false;
        if (controller.getMode() == GameMode.LOCAL_TWO_PLAYER) canPlay = true;
        else if (controller.getMode() == GameMode.VS_AI) canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK);
        else {
            if (controller.getMode() == GameMode.CHALLENGE) {
                canPlay = (controller.getCurrentPlayer() == controller.getCurrentLevel().playerColor);
            }
        }
        if (!canPlay) return;
        int col = Math.round((float)(mx - MARGIN) / CELL_SIZE);
        int row = Math.round((float)(my - MARGIN) / CELL_SIZE);
        if (row>=0 && row< Board.SIZE && col>=0 && col< Board.SIZE && board.getPiece(row,col)==null)
            controller.playerMove(row, col);
    }

    private void updateHover(int mx, int my) {
        int col = Math.round((float)(mx - MARGIN) / CELL_SIZE);
        int row = Math.round((float)(my - MARGIN) / CELL_SIZE);
        if (row>=0 && row< Board.SIZE && col>=0 && col< Board.SIZE) {
            if (hoverRow!=row || hoverCol!=col) { hoverRow=row; hoverCol=col; repaint(); }
        } else if (hoverRow!=-1 || hoverCol!=-1) { hoverRow=-1; hoverCol=-1; repaint(); }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D)g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (backgroundImage != null) g2d.drawImage(backgroundImage, 0, 0, null);

        g2d.setColor(new Color(139, 69, 19));
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i< Board.SIZE; i++) {
            int y = MARGIN + i*CELL_SIZE;
            g2d.drawLine(MARGIN, y, MARGIN+(Board.SIZE-1)*CELL_SIZE, y);
            g2d.drawLine(MARGIN+i*CELL_SIZE, MARGIN, MARGIN+i*CELL_SIZE, MARGIN+(Board.SIZE-1)*CELL_SIZE);
        }
        int[] stars = {3,7,11};
        for (int r : stars) for (int c : stars) {
            int x = MARGIN + c*CELL_SIZE - 6;
            int y = MARGIN + r*CELL_SIZE - 6;
            g2d.setColor(new Color(255,215,0));
            g2d.fillOval(x, y, 12, 12);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(x, y, 12, 12);
        }
        for (int r = 0; r< Board.SIZE; r++) {
            for (int c = 0; c< Board.SIZE; c++) {
                PieceColor p = board.getPiece(r,c);
                if (p != null) {
                    int x = MARGIN + c*CELL_SIZE - 18;
                    int y = MARGIN + r*CELL_SIZE - 18;
                    RadialGradientPaint rgp;
                    if (p == PieceColor.BLACK) {
                        rgp = new RadialGradientPaint(x+10, y+10, 18, new float[]{0f,1f}, new Color[]{Color.DARK_GRAY, Color.BLACK});
                    } else {
                        rgp = new RadialGradientPaint(x+10, y+10, 18, new float[]{0f,1f}, new Color[]{Color.WHITE, Color.LIGHT_GRAY});
                    }
                    g2d.setPaint(rgp);
                    g2d.fillOval(x, y, 36, 36);
                    g2d.setColor(Color.BLACK);
                    g2d.drawOval(x, y, 36, 36);
                }
            }
        }
        if (hoverRow>=0 && hoverCol>=0 && board.getPiece(hoverRow, hoverCol)==null) {
            boolean canPlay = false;
            if (controller.getMode() == GameMode.LOCAL_TWO_PLAYER) canPlay = true;
            else if (controller.getMode() == GameMode.VS_AI) canPlay = (controller.getCurrentPlayer() == PieceColor.BLACK);
            else if (controller.getMode() == GameMode.CHALLENGE) canPlay = (controller.getCurrentPlayer() == controller.getCurrentLevel().playerColor);
            if (canPlay) {
                int cx = MARGIN + hoverCol*CELL_SIZE;
                int cy = MARGIN + hoverRow*CELL_SIZE;
                g2d.setColor(new Color(255,255,0,120));
                g2d.fillOval(cx-12, cy-12, 24, 24);
            }
        }
    }

    @Override
    public void onGameOver(PieceColor winner) {
        String msg;
        if (winner == null) msg = "平局！";
        else if (winner == PieceColor.BLACK) msg = "黑棋胜利！";
        else msg = "白棋胜利！";
        int opt = JOptionPane.showOptionDialog(this, msg + "\n是否继续？", "游戏结束",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new String[]{"重新开始", "返回主菜单"}, "重新开始");
        if (opt == JOptionPane.YES_OPTION) {
            if (controller.getMode() == GameMode.CHALLENGE) controller.nextChallenge();
            else controller.restart();
            repaint();
        } else {
            JFrame top = (JFrame)SwingUtilities.getWindowAncestor(this);
            top.dispose();
            MainMenu.showMenu();
        }
    }

    @Override
    public void onPiecePlaced(int r, int c, PieceColor color) { repaint(); }

    @Override
    public void onTurnChanged(PieceColor cur) {
        JFrame top = (JFrame)SwingUtilities.getWindowAncestor(this);
        if (top != null) {
            String title = "五子棋 - ";
            if (controller.getMode() == GameMode.VS_AI) title += "人机对战 - ";
            else if (controller.getMode() == GameMode.CHALLENGE) title += "残局挑战 - " + controller.getCurrentLevel().name + " - ";
            title += (cur == PieceColor.BLACK ? "黑棋" : "白棋") + "落子";
            if (controller.getMode() == GameMode.CHALLENGE && controller.getCurrentLevel().hint != null && !controller.getCurrentLevel().hint.isEmpty())
                title += "   提示：" + controller.getCurrentLevel().hint;
            top.setTitle(title);
        }
    }
}