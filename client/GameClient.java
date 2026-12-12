package client;
import logic.Board;
import ui.ConsoleView;
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = 5000;

        try (Socket socket = new Socket(host, port)) {
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);
            ConsoleView view = new ConsoleView();

            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        if (line.startsWith("STATE ")) {
                            String[] p = line.split(" ", 3);
                            String turn = p[1].equals("black") ? "Czarne" : "Białe";
                            view.render(Board.decode(p[2]), turn);
                        } else if (line.startsWith("COLOR ")) {
                            boolean black = line.substring(6).trim().equals("black");
                            view.showMessage("Jesteś: " + (black ? "czarne" : "białe"));
                        } else if (line.startsWith("ERROR ")) {
                            view.showMessage(line.substring(6));
                        } else {
                            view.showMessage(line);        // WAITING / START
                        }
                    }
                } catch (IOException ignored) {}
            });
            reader.start();

            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String move = scanner.nextLine().trim();
                if (!move.isEmpty()) out.println("MOVE " + move);
            }
        }
    }
}