import javax.swing.*;
import java.io.*;
import java.net.*;

public class NetworkManager {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameController controller;
    private volatile boolean running = true;
    private Thread receiverThread;

    public NetworkManager(GameController controller, boolean isServer, String host, int port) throws IOException {
        this.controller = controller;
        if (isServer) {
            ServerSocket serverSocket = new ServerSocket(port);
            // 允许端口立即重用，避免TIME_WAIT状态导致无法重启
            serverSocket.setReuseAddress(true);
            socket = serverSocket.accept();
            serverSocket.close();
        } else {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), 3000);
        }
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        receiverThread = new Thread(this::receiveMoves);
        receiverThread.start();
    }

    private void receiveMoves() {
        try {
            while (running) {
                if (in.ready()) {
                    String line = in.readLine();
                    if (line == null) break;
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        int row = Integer.parseInt(parts[0]);
                        int col = Integer.parseInt(parts[1]);
                        SwingUtilities.invokeLater(() -> controller.processOpponentMove(row, col));
                    }
                } else {
                    Thread.sleep(10);
                }
            }
        } catch (IOException e) {
            if (running) e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            closeStreams();
        }
    }

    public void sendMove(int row, int col) {
        if (running && out != null) {
            out.println(row + "," + col);
        }
    }

    public void close() {
        if (!running) return; // 已关闭
        running = false;
        if (receiverThread != null && receiverThread.isAlive()) {
            receiverThread.interrupt();
            try {
                receiverThread.join(1000);
            } catch (InterruptedException ignored) {}
        }
        closeStreams();
    }

    private void closeStreams() {
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}
        try {
            if (out != null) out.close();
        } catch (Exception ignored) {}
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }
}