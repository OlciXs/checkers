package server;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


// nasłuchuje i przyjmuje połączenia
public class GameServer {
    public static void main(String[] args) throws IOException {
        int port = 5000;
        // Uruchomienie: java -cp out server.GameServer --bot
        // Człowiek gra wtedy białymi, bot czarnymi.
        BotPlayer bot = args.length > 0 && args[0].equals("--bot") ? new BotPlayer(true) : null;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Serwer na porcie " + port);
            GameRoom room = new GameRoom(bot);
            while (true) {
                Socket s = server.accept();
                new ClientHandler(s, room).start();
            }
        }
    }
}