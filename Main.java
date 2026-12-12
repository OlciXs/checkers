import logic.*;
import java.util.Scanner;

public class Main {

    static int[] validate(String text) {
        if (text == null) return null;

        text = text.trim().toUpperCase(); // "a1-b2" też zadziała

        // dokładnie 5 znaków: litera, cyfra, '-', litera, cyfra
        if (text.length() != 5 || text.charAt(2) != '-') return null;

        char colFromChar = text.charAt(0);
        char rowFromChar = text.charAt(1);
        char colToChar   = text.charAt(3);
        char rowToChar   = text.charAt(4);

        // litery tylko A-H, cyfry tylko 1-8
        if (colFromChar < 'A' || colFromChar > 'H') return null;
        if (colToChar   < 'A' || colToChar   > 'H') return null;
        if (rowFromChar < '1' || rowFromChar > '8') return null;
        if (rowToChar   < '1' || rowToChar   > '8') return null;

        int colFrom = colFromChar - 'A'; //zamiana na 0-7
        int rowFrom = rowFromChar - '1';
        int colTo   = colToChar   - 'A';
        int rowTo   = rowToChar   - '1';

        return new int[] { rowFrom, colFrom, rowTo, colTo };
    }

    public static void main(String[] args) {
        Observer observer = new Observer();
        ConsoleView view = new ConsoleView();
        boolean turn = false;                           // false = białe zaczynają

        view.render(observer.getBoard(), "Białe");      // plansza początkowa

        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                System.out.print((turn == false ? "Białe" : "Czarne") + " - podaj ruch (np. A3-B4): ");
                int[] c = validate(scanner.nextLine());

                if (c == null) {
                    view.showMessage("Zły format. Użyj np. A3-B4");
                    continue;
                }

                if (!observer.moveObserver(c[0], c[1], c[2], c[3], turn)) {
                    view.showMessage("Ruch niedozwolony.");
                    continue;
                }

                turn = !turn;             // zmiana tury po udanym ruchu
                view.render(observer.getBoard(), turn ? "Czarne" : "Białe");
            }
        }
    }
}