package server;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


// nasłuchuje i przyjmuje graczy
public class GameServer {
    public static void main(String[] args) throws IOException {
        int port = 5000;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Serwer na porcie " + port);
            //GameRoom room = new GameRoom(); <- logika, dodawanie graczy, wykonywanie ruchu
            while (true) {
                Socket s = server.accept();
                //new ClientHandler(s, room).start(); <- jeden wątek na klienta, dołączanie klienta
            }
        }
    }
}