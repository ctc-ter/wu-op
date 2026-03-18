import javax.swing.*;
import java.io.IOException;

public class GameController {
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
                JOptionPane.showMessageDialog(null,
                        "连接服务器失败：" + e.getMessage() + "\n请检查服务器是否已启动，IP和端口是否正确。",
                        "网络错误", JOptionPane.ERROR_MESSAGE);
                MainMenu.showMenu();
                return;
            }
        }
    }

    public void setListener(GameListener listener) { this.listener = listener; }

    public void disconnect() {
        if (netMgr != null) {
            netMgr.close();
            netMgr = null;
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