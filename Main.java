import java.util.Scanner;

import logic.*;

public class Main {

    // Sprawdza format "A1-B2" i zamienia na {rowFrom, colFrom, rowTo, colTo} (0-7).
    // Przy złym formacie rzuca GameException(INVALID_FORMAT).
    static int[] validate(String text) throws GameException {
        if (text == null) {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        text = text.trim().toUpperCase(); // "a1-b2" też zadziała

        // dokładnie 5 znaków: litera, cyfra, '-', litera, cyfra
        if (text.length() != 5 || text.charAt(2) != '-') {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        char colFromChar = text.charAt(0);
        char rowFromChar = text.charAt(1);
        char colToChar   = text.charAt(3);
        char rowToChar   = text.charAt(4);

        // litery tylko A-H, cyfry tylko 1-8
        if (colFromChar < 'A' || colFromChar > 'H'
         || colToChar   < 'A' || colToChar   > 'H'
         || rowFromChar < '1' || rowFromChar > '8'
         || rowToChar   < '1' || rowToChar   > '8') {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        int colFrom = colFromChar - 'A'; // zamiana na 0-7
        int rowFrom = rowFromChar - '1';
        int colTo   = colToChar   - 'A';
        int rowTo   = rowToChar   - '1';

        return new int[] { rowFrom, colFrom, rowTo, colTo };
    }

    public static void main(String[] args) {
        GameSession game = new GameSession();
        ConsoleView view = new ConsoleView();
        view.render(game.getBoard(), game.turnName());

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                try {
                    int[] c = validate(scanner.nextLine());
                    game.applyMove(c[0], c[1], c[2], c[3]);
                } catch (GameException e) {
                    view.showMessage(e.getMessage());
                    continue;
                }
                view.render(game.getBoard(), game.turnName());
            }
        }
    }
}
