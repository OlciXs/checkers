package tests;

import java.net.Socket;
import server.ClientHandler;
import server.GameRoom;

public class ServerTests {

    static int passed = 0;
    static int failed = 0;

    interface TestBody { void run() throws Exception; }

    static void run(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("OK    " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + t);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        run("pokoj: reconnect dostaje zwolniony kolor", () -> {
            GameRoom room = new GameRoom();
            try (Socket whiteSocket = new Socket();
                 Socket blackSocket = new Socket();
                 Socket reconnectSocket = new Socket()) {
                ClientHandler white = new ClientHandler(whiteSocket, room);
                ClientHandler black = new ClientHandler(blackSocket, room);
                ClientHandler reconnect = new ClientHandler(reconnectSocket, room);

                room.join(white);
                check(!white.getColor(), "pierwszy gracz powinien dostac biale");

                room.join(black);
                check(black.getColor(), "drugi gracz powinien dostac czarne");

                room.leave(white);
                room.join(reconnect);
                check(!reconnect.getColor(), "po rozlaczeniu bialych reconnect powinien dostac biale");
                check(black.getColor(), "pozostaly gracz powinien zachowac czarne");
            }
        });

        System.out.println();
        System.out.println("Zaliczone: " + passed + ", niezaliczone: " + failed);
        if (failed > 0) System.exit(1);
    }
}
