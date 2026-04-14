package src;

import javax.swing.*;
import java.util.List;

public class GameController {
    private Board board;
    private PieceColor currentPlayer;
    private boolean gameOver;
    private GameListener listener;
    private GameMode mode;
    private NetworkManager netMgr;
    private boolean isMyTurn;
    private PieceColor localColor;
    private AIDifficulty aiDifficulty;
    private ChallengeLevel currentLevel;
    private int currentLevelIndex;
    private List<ChallengeLevel> levels;

    public GameController(GameMode mode, AIDifficulty difficulty, ChallengeLevel level, List<ChallengeLevel> allLevels, int levelIndex) {
        this.board = new Board();
        this.currentPlayer = PieceColor.BLACK;
        this.gameOver = false;
        this.mode = mode;
        this.aiDifficulty = difficulty;
        this.currentLevel = level;
        this.levels = allLevels;
        this.currentLevelIndex = levelIndex;
        if (mode == GameMode.CHALLENGE && level != null) {
            board.loadFromStrings(level.boardData);
            currentPlayer = level.currentTurn;
            localColor = level.playerColor;
            if (currentPlayer != localColor && !gameOver) {
                SwingUtilities.invokeLater(() -> aiMove());
            }
        }
    }

    public void setListener(GameListener listener) { this.listener = listener; }

    public void playerMove(int row, int col) {
        if (gameOver) return;
        if (mode == GameMode.CHALLENGE && currentPlayer != localColor) return;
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
        switchTurn();
        if (mode == GameMode.CHALLENGE && currentPlayer != localColor && !gameOver) {
            new Timer(200, e -> aiMove()).start();
        } else if (mode == GameMode.VS_AI && currentPlayer == PieceColor.WHITE && !gameOver) {
            new Timer(200, e -> aiMove()).start();
        }
    }

    private void switchTurn() {
        currentPlayer = (currentPlayer == PieceColor.BLACK) ? PieceColor.WHITE : PieceColor.BLACK;
        if (listener != null) listener.onTurnChanged(currentPlayer);
    }

    private void aiMove() {
        if (gameOver) return;
        PieceColor aiColor = (mode == GameMode.VS_AI) ? PieceColor.WHITE :
                (mode == GameMode.CHALLENGE ? (localColor == PieceColor.BLACK ? PieceColor.WHITE : PieceColor.BLACK) : null);
        if (aiColor == null || currentPlayer != aiColor) return;
        int[] move = AdvancedAI.getBestMove(board, aiColor, aiDifficulty);
        if (move[0] >= 0 && move[1] >= 0) playerMove(move[0], move[1]);
    }

    public void processOpponentMove(int row, int col) {}

    public void restart() {
        board.clear();
        currentPlayer = PieceColor.BLACK;
        gameOver = false;
        if (listener != null) listener.onTurnChanged(currentPlayer);
    }

    public void nextChallenge() {
        if (levels != null && currentLevelIndex + 1 < levels.size()) {
            currentLevelIndex++;
            currentLevel = levels.get(currentLevelIndex);
            board.loadFromStrings(currentLevel.boardData);
            currentPlayer = currentLevel.currentTurn;
            localColor = currentLevel.playerColor;
            gameOver = false;
            if (listener != null) {
                listener.onTurnChanged(currentPlayer);
                for (int i = 0; i< Board.SIZE; i++) for (int j = 0; j< Board.SIZE; j++) {
                    PieceColor p = board.getPiece(i,j);
                    if (p != null) listener.onPiecePlaced(i,j,p);
                }
            }
            if (currentPlayer != localColor && !gameOver) {
                new Timer(200, e -> aiMove()).start();
            }
        } else {
            JOptionPane.showMessageDialog(null, "恭喜你完成了所有残局！");
        }
    }

    public void disconnect() { if (netMgr != null) netMgr.close(); }
    public Board getBoard() { return board; }
    public PieceColor getCurrentPlayer() { return currentPlayer; }
    public boolean isMyTurn() { return true; }
    public GameMode getMode() { return mode; }
    public ChallengeLevel getCurrentLevel() { return currentLevel; }
}