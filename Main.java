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
                    int[] c = MoveValidator.validate(scanner.nextLine());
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
