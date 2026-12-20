import java.util.Scanner;
import logic.*;
import ui.ConsoleView;

public class Main {

    public static void main(String[] args) {
        GameSession game = new GameSession();
        ConsoleView view = new ConsoleView();
        view.render(game.getBoard(), game.turnName());

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                try {
                    int[] path = MoveParser.parse(scanner.nextLine());
                    game.applyMove(path);
                } catch (GameException e) {
                    view.showMessage(e.getMessage());
                    continue;
                }
                view.render(game.getBoard(), game.turnName());
            }
        }
    }
}
