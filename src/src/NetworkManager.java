package src;

public class NetworkManager {
    private GameController controller;
    public NetworkManager(GameController controller, boolean isServer, String host, int port) {
        this.controller = controller;
    }
    public void sendMove(int row, int col) {}
    public void close() {}
}