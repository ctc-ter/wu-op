package src;

import java.util.ArrayList;
import java.util.Random;

public class AdvancedAI {
    private static final int[][] DIRS = {{1,0},{0,1},{1,1},{1,-1}};
    private static final int WIN_SCORE = 1_000_000;
    private static final int LIVE_FOUR = 100_000;
    private static final int SLEEP_FOUR = 10_000;
    private static final int LIVE_THREE = 5_000;
    private static final int SLEEP_THREE = 500;
    private static final int LIVE_TWO = 100;
    private static final int SLEEP_TWO = 10;
    private static Random random = new Random();

    private static int[] countDirection(Board board, int row, int col, int dr, int dc, PieceColor color) {
        int cnt = 1;
        int step = 1;
        while (true) {
            int nr = row + dr*step, nc = col + dc*step;
            if (nr<0 || nr>= Board.SIZE || nc<0 || nc>= Board.SIZE) break;
            PieceColor p = board.getPiece(nr, nc);
            if (p == color) { cnt++; step++; }
            else break;
        }
        boolean rightBlocked = (row + dr*step < 0 || row + dr*step >= Board.SIZE ||
                col + dc*step < 0 || col + dc*step >= Board.SIZE ||
                board.getPiece(row + dr*step, col + dc*step) != null);
        step = 1;
        while (true) {
            int nr = row - dr*step, nc = col - dc*step;
            if (nr<0 || nr>= Board.SIZE || nc<0 || nc>= Board.SIZE) break;
            PieceColor p = board.getPiece(nr, nc);
            if (p == color) { cnt++; step++; }
            else break;
        }
        boolean leftBlocked = (row - dr*step < 0 || row - dr*step >= Board.SIZE ||
                col - dc*step < 0 || col - dc*step >= Board.SIZE ||
                board.getPiece(row - dr*step, col - dc*step) != null);
        return new int[]{cnt, leftBlocked ? 1 : 0, rightBlocked ? 1 : 0};
    }

    private static int scorePattern(int cnt, int leftBlocked, int rightBlocked) {
        if (cnt >= 5) return WIN_SCORE;
        if (cnt == 4) return (leftBlocked==0 && rightBlocked==0) ? LIVE_FOUR : SLEEP_FOUR;
        if (cnt == 3) return (leftBlocked==0 && rightBlocked==0) ? LIVE_THREE : SLEEP_THREE;
        if (cnt == 2) return (leftBlocked==0 && rightBlocked==0) ? LIVE_TWO : SLEEP_TWO;
        return 0;
    }

    private static int evaluatePosition(Board board, int row, int col, PieceColor color) {
        int total = 0;
        for (int[] d : DIRS) {
            int[] res = countDirection(board, row, col, d[0], d[1], color);
            total += scorePattern(res[0], res[1], res[2]);
        }
        return total;
    }

    private static boolean wouldWin(Board board, int row, int col, PieceColor color) {
        board.placePiece(row, col, color);
        boolean win = board.checkWin(row, col, color);
        board.removePiece(row, col);
        return win;
    }

    public static int[] getBestMove(Board board, PieceColor aiColor, AIDifficulty difficulty) {
        PieceColor playerColor = (aiColor == PieceColor.BLACK) ? PieceColor.WHITE : PieceColor.BLACK;

        if (difficulty == AIDifficulty.EASY) {
            if (random.nextInt(100) < 30) {
                ArrayList<int[]> empty = new ArrayList<>();
                for (int r = 0; r< Board.SIZE; r++)
                    for (int c = 0; c< Board.SIZE; c++)
                        if (board.getPiece(r,c) == null) empty.add(new int[]{r,c});
                if (!empty.isEmpty()) return empty.get(random.nextInt(empty.size()));
            }
            int bestR=-1,bestC=-1,bestScore=-1;
            for (int r = 0; r< Board.SIZE; r++) {
                for (int c = 0; c< Board.SIZE; c++) {
                    if (board.getPiece(r,c)!=null) continue;
                    int score = evaluatePosition(board, r, c, aiColor);
                    if (score > bestScore) { bestScore=score; bestR=r; bestC=c; }
                }
            }
            return new int[]{bestR,bestC};
        }

        double defense = (difficulty == AIDifficulty.HARD) ? 1.0 : 0.6;

        for (int r = 0; r< Board.SIZE; r++)
            for (int c = 0; c< Board.SIZE; c++)
                if (board.getPiece(r,c)==null && wouldWin(board,r,c,aiColor))
                    return new int[]{r,c};
        for (int r = 0; r< Board.SIZE; r++)
            for (int c = 0; c< Board.SIZE; c++)
                if (board.getPiece(r,c)==null && wouldWin(board,r,c,playerColor))
                    return new int[]{r,c};

        int bestR=-1,bestC=-1,maxScore=-1;
        for (int r = 0; r< Board.SIZE; r++) {
            for (int c = 0; c< Board.SIZE; c++) {
                if (board.getPiece(r,c)!=null) continue;
                int attack = evaluatePosition(board, r, c, aiColor);
                int defenseScore = (int)(evaluatePosition(board, r, c, playerColor) * defense);
                int total = attack + defenseScore;
                if (total > maxScore) {
                    maxScore = total;
                    bestR = r; bestC = c;
                }
            }
        }
        return new int[]{bestR,bestC};
    }
}