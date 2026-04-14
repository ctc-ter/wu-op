package src;

public interface GameListener {
    void onGameOver(PieceColor winner);
    void onPiecePlaced(int row, int col, PieceColor color);
    void onTurnChanged(PieceColor currentPlayer);
}