package tests;

import logic.*;

public class LogicUnitTests {

    static final boolean WHITE = false;
    static final boolean BLACK = true;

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

    static void expectError(ErrorType expected, TestBody body) throws Exception {
        try {
            body.run();
        } catch (GameException e) {
            check(e.getType() == expected, "oczekiwano " + expected + ", jest " + e.getType());
            return;
        }
        throw new AssertionError("oczekiwano wyjatku " + expected + ", a go nie bylo");
    }

    public static void main(String[] args) {
        run("GameSession: zmiana tury po ruchu", () -> {
            GameSession session = new GameSession();
            session.applyMove(2, 0, 3, 1);
            check(session.getTurn() == BLACK, "po ruchu bialych powinna byc tura czarnych");
        });

        run("GameSession: blad nie zmienia tury", () -> {
            GameSession session = new GameSession();
            expectError(ErrorType.ILLEGAL_MOVE, () -> session.applyMove(2, 0, 3, 3));
            check(session.getTurn() == WHITE, "po bledzie nadal powinna byc tura bialych");
        });

        run("GameSession: listener tylko po sukcesie", () -> {
            GameSession session = new GameSession();
            int[] notifications = { 0 };
            boolean[] notifiedTurn = { WHITE };
            session.addListener((board, turn) -> {
                notifications[0]++;
                notifiedTurn[0] = turn;
            });

            session.applyMove(2, 0, 3, 1);
            check(notifications[0] == 1, "udany ruch powinien powiadomic listenera");
            check(notifiedTurn[0] == BLACK, "listener powinien otrzymac nowa ture");

            expectError(ErrorType.ILLEGAL_MOVE, () -> session.applyMove(5, 1, 4, 4));
            check(notifications[0] == 1, "bledny ruch nie powinien powiadomic listenera");
        });

        run("GameSession: remis powiadamia listenera", () -> {
            GameSession session = new GameSession();
            int[] notifications = { 0 };
            session.addListener((board, turn) -> notifications[0]++);

            session.endGame(true);
            check(session.getStatus() == GameStatus.DRAW, "status powinien oznaczac remis");
            check(notifications[0] == 1, "zmiana statusu powinna powiadomic listenera");
        });

        run("Board: encode/decode round-trip", () -> {
            Board board = new RulesValidator().getBoard();
            String encoded = board.encode();
            check(Board.decode(encoded).encode().equals(encoded), "plansza po decode/encode powinna byc taka sama");
        });

        run("Board: round-trip damki, puste i jasne pola", () -> {
            StringBuilder encoded = new StringBuilder(new RulesValidator().getBoard().encode());
            encoded.setCharAt(0, 'B');
            encoded.setCharAt(2, 'C');
            encoded.setCharAt(25, '.');

            Board decoded = Board.decode(encoded.toString());
            check(decoded.encode().equals(encoded.toString()), "kodowanie powinno zachowac damki i puste pola");
            check(decoded.getField(0, 0).getPiece().getType(), "biale pole powinno byc damka");
            check(decoded.getField(0, 2).getPiece().getColor() == BLACK, "czarna damka powinna zachowac kolor");
            check(decoded.getField(0, 2).getPiece().getType(), "czarne pole powinno byc damka");
            check(decoded.getField(3, 1).isEmpty(), "ciemne pole powinno pozostac puste");
            check(decoded.getField(0, 1) == null, "jasne pole powinno pozostac null");
        });

        run("MoveParser: poprawne formaty A3-B4 i a3-b4", () -> {
            int[] uppercase = MoveParser.parse("A3-B4");
            int[] lowercase = MoveParser.parse("a3-b4");
            check(uppercase[0] == 2 && uppercase[1] == 0
                    && uppercase[2] == 3 && uppercase[3] == 1,
                    "A3-B4 powinno zostac zamienione na {2, 0, 3, 1}");
            check(lowercase[0] == uppercase[0] && lowercase[1] == uppercase[1]
                    && lowercase[2] == uppercase[2] && lowercase[3] == uppercase[3],
                    "a3-b4 powinno dawac te same wspolrzedne co A3-B4");
        });

        run("MoveParser: bledne formaty", () -> {
            expectError(ErrorType.INVALID_FORMAT, () -> MoveParser.parse("A3B4"));
            expectError(ErrorType.INVALID_FORMAT, () -> MoveParser.parse("I9-J10"));
            expectError(ErrorType.INVALID_FORMAT, () -> MoveParser.parse(null));
        });

        System.out.println();
        System.out.println("Zaliczone: " + passed + ", niezaliczone: " + failed);
        if (failed > 0) System.exit(1);
    }
}
