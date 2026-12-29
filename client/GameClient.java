package client;
import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import logic.Board;
import ui.AwtView;
import ui.ConsoleView;
import ui.GameView;

public class GameClient {
    public static void main(String[] args) throws IOException {
        boolean consoleMode = args.length > 0 && args[args.length - 1].equals("--console"); //jak pzy gameclient damu --console to widok konsolowy, w przeciwnym razie AWT
        String host = args.length > 0 && !args[0].equals("--console") ? args[0] : "localhost";
        int port = 5000;

        try (Socket socket = new Socket(host, port)) {
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            GameView view = consoleMode
                    ? new ConsoleView()
                    : new AwtView(command -> {
                        if (command.equals("RESIGN")) out.println("RESIGN");
                        else out.println("MOVE " + command);
                    }, () -> closeSocket(socket));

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

            if (consoleMode) {
                Scanner scanner = new Scanner(System.in);
                while (scanner.hasNextLine()) {
                    String move = scanner.nextLine().trim();
                    if (!move.isEmpty()) out.println("MOVE " + move);
                }
            } else {
                try {
                    reader.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private static void closeSocket(Socket socket) {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Nie udało się zamknąć połączenia: " + e.getMessage());
        }
    }
}