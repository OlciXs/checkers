package server;
import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final GameRoom room;
    private PrintWriter out;
    private boolean color;                    // false = białe, true = czarne
    
    public ClientHandler(Socket socket, GameRoom room) { this.socket = socket; this.room = room; }
    
    public boolean getColor() { return color; }
    public void setColor(boolean color) { this.color = color; }

    @Override public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            room.join(this);
            String line;
            while ((line = in.readLine()) != null)
                {
                line = line.trim();
                if (line.startsWith("MOVE ")) room.handleMove(this, line.substring(5).trim());
                else if (line.equals("RESIGN")) room.handleResign(this);
                }
            }
        catch (IOException ignored) { }
        finally
        {
            room.leave(this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public void send(String msg) { if (out != null) out.println(msg); }
}