package src;

public class ChallengeLevel {
    public String name;
    public String[] boardData;
    public PieceColor currentTurn;
    public PieceColor playerColor;
    public String hint;

    public ChallengeLevel(String name, String[] boardData, PieceColor currentTurn, PieceColor playerColor, String hint) {
        this.name = name;
        this.boardData = boardData;
        this.currentTurn = currentTurn;
        this.playerColor = playerColor;
        this.hint = hint;
    }
}