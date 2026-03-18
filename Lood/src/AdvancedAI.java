// 增强AI（智能拦截与进攻）
public class AdvancedAI {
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