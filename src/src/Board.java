package src;

public class Board {
    public static final int SIZE = 15;
    private PieceColor[][] grid;

    public Board() {
        grid = new PieceColor[SIZE][SIZE];
    }

    public boolean placePiece(int row, int col, PieceColor color) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE || grid[row][col] != null)
            return false;
        grid[row][col] = color;
        return true;
    }

    public void removePiece(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE)
            grid[row][col] = null;
    }

    public PieceColor getPiece(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return null;
        return grid[row][col];
    }

    public boolean checkWin(int row, int col, PieceColor color) {
        int[][] dirs = {{1,0},{0,1},{1,1},{1,-1}};
        for (int[] d : dirs) {
            int cnt = 1;
            for (int step = 1; step < 5; step++) {
                int nr = row + d[0]*step, nc = col + d[1]*step;
                if (nr<0 || nr>=SIZE || nc<0 || nc>=SIZE || grid[nr][nc]!=color) break;
                cnt++;
            }
            for (int step = 1; step < 5; step++) {
                int nr = row - d[0]*step, nc = col - d[1]*step;
                if (nr<0 || nr>=SIZE || nc<0 || nc>=SIZE || grid[nr][nc]!=color) break;
                cnt++;
            }
            if (cnt >= 5) return true;
        }
        return false;
    }

    public boolean isFull() {
        for (int i=0; i<SIZE; i++)
            for (int j=0; j<SIZE; j++)
                if (grid[i][j] == null) return false;
        return true;
    }

    public void clear() {
        grid = new PieceColor[SIZE][SIZE];
    }

    public void loadFromStrings(String[] rows) {
        clear();
        for (int i=0; i<SIZE && i<rows.length; i++) {
            String line = rows[i];
            for (int j=0; j<SIZE && j<line.length(); j++) {
                char c = line.charAt(j);
                if (c == 'B') grid[i][j] = PieceColor.BLACK;
                else if (c == 'W') grid[i][j] = PieceColor.WHITE;
            }
        }
    }
}