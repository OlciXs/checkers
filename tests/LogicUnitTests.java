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

    static void clearDarkSquares(Board board) {
        for (int row = 0; row < 8; row++) {
            for (int col = row % 2; col < 8; col += 2) {
                board.getField(row, col).setPiece(null);
            }
        }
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

        run("GameSession: poddanie konczy gre wynikiem FINISHED", () -> {
            GameSession session = new GameSession();
            session.endGame(false);

            check(session.getStatus() == GameStatus.FINISHED, "poddanie powinno ustawic FINISHED");
            check(session.isGameOver(), "poddanie powinno zakonczyc sesje");
            expectError(ErrorType.GAME_OVER, () -> session.applyMove(2, 0, 3, 1));
        });

        run("GameSession: brak pionow przeciwnika konczy ruch jako FINISHED", () -> {
            GameSession session = new GameSession();
            Board board = session.getBoard();
            Piece white = board.getField(2, 2).getPiece();
            Piece black = board.getField(5, 5).getPiece();
            clearDarkSquares(board);
            board.getField(2, 2).setPiece(white);
            board.getField(3, 3).setPiece(black);

            session.applyMove(new int[] { 2, 2, 4, 4 });

            check(session.getStatus() == GameStatus.FINISHED,
                    "po zbiciu ostatniego pionka przeciwnika status powinien byc FINISHED");
            check(session.getTurn() == BLACK, "ruch bialych powinien pozostawic kolej czarnych");
        });

        run("GameSession: brak legalnego ruchu przeciwnika konczy jako FINISHED", () -> {
            GameSession session = new GameSession();
            Board board = session.getBoard();
            Piece white = board.getField(2, 0).getPiece();
            Piece black = board.getField(5, 7).getPiece();
            clearDarkSquares(board);
            board.getField(2, 0).setPiece(white);
            board.getField(0, 0).setPiece(black);

            session.applyMove(2, 0, 3, 1);

            check(session.getStatus() == GameStatus.FINISHED,
                    "zablokowany przeciwnik powinien zakonczyc gre");
        });

        run("GameSession: 15 cichych ruchow damy konczy jako DRAW", () -> {
            GameSession session = new GameSession();
            Board board = session.getBoard();
            Piece white = board.getField(2, 2).getPiece();
            Piece black = board.getField(5, 5).getPiece();
            clearDarkSquares(board);
            white.promote();
            black.promote();
            board.getField(0, 0).setPiece(white);
            board.getField(7, 5).setPiece(black);

            int[][] whitePositions = {
                    {0, 0}, {1, 1}, {0, 2}, {1, 3}, {0, 4},
                    {1, 5}, {0, 6}, {1, 7}, {2, 6}
            };

            for (int i = 1; i < whitePositions.length
                    && session.getStatus() == GameStatus.ONGOING; i++) {
                int[] fromW = whitePositions[i - 1];
                int[] toW = whitePositions[i];
                session.applyMove(fromW[0], fromW[1], toW[0], toW[1]);

                if (session.getStatus() == GameStatus.ONGOING) {
                    int blackRow = board.getField(7, 5).isEmpty() ? 6 : 7;
                    int blackCol = blackRow == 7 ? 5 : 4;
                    int nextRow = blackRow == 7 ? 6 : 7;
                    int nextCol = blackRow == 7 ? 4 : 5;
                    session.applyMove(blackRow, blackCol, nextRow, nextCol);
                }
            }

            check(session.getStatus() == GameStatus.DRAW,
                    "15 cichych ruchow damy powinno ustawic DRAW");
        });

        run("GameSession: trzy powtorzenia pozycji koncza jako DRAW", () -> {
            GameSession session = new GameSession();
            Board board = session.getBoard();
            Piece white = board.getField(2, 2).getPiece();
            Piece black = board.getField(5, 5).getPiece();
            clearDarkSquares(board);
            white.promote();
            black.promote();
            board.getField(0, 0).setPiece(white);
            board.getField(7, 5).setPiece(black);

            for (int cycle = 0; cycle < 3 && session.getStatus() == GameStatus.ONGOING; cycle++) {
                session.applyMove(0, 0, 1, 1);
                if (session.getStatus() != GameStatus.ONGOING) break;
                session.applyMove(7, 5, 6, 4);
                if (session.getStatus() != GameStatus.ONGOING) break;
                session.applyMove(1, 1, 0, 0);
                if (session.getStatus() != GameStatus.ONGOING) break;
                session.applyMove(6, 4, 7, 5);
            }

            check(session.getStatus() == GameStatus.DRAW,
                    "trzecie powtorzenie pozycji powinno ustawic DRAW");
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
