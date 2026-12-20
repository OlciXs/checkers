package tests;

import logic.*;

public class LogicTests {

    static final boolean WHITE = false;
    static final boolean BLACK = true;

    static int passed = 0;
    static int failed = 0;

    static RulesValidator validator;
    static Board board;

    interface TestBody { void run() throws Exception; }

    // Tworzy swieza gre i uruchamia jeden test, wypisuje wynik.
    static void run(String name, TestBody body) {
        validator = new RulesValidator();
        board = validator.getBoard();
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
        if (!condition) throw new AssertionError(message); // standardowy blad javy
    }

    // Sprawdza, ze podany kod rzuca GameException z oczekiwanym typem bledu.
    static void expectError(ErrorType expected, TestBody body) throws Exception {
        try {
            body.run();
        } catch (GameException e) {
            ErrorType actual = e.getType();
            check(actual == expected, "oczekiwano " + expected + ", jest " + actual);
            return;
        }
        throw new AssertionError("oczekiwano wyjatku " + expected + ", a go nie bylo");
    }

    // Zamienia pionek stojacy na (row, col) w dame
    static void makeKing(int row, int col) {
        board.getField(row, col).getPiece().promote();
    }

    // ---------- testy ----------

    public static void main(String[] args) {

        // BOARD

        // Ustawienie poczatkowe: 12 bialych, 12 czarnych, rzedy 3-4 puste, jasne pola null.
        run("board: ustawienie poczatkowe", () -> {
            int white = 0, black = 0;
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    if ((r + c) % 2 != 0) {
                        check(board.getField(r, c) == null, "jasne pole powinno byc null");
                    } else if (r <= 2) {
                        check(!board.getField(r, c).isEmpty(), "biale pole puste");
                        check(board.getField(r, c).getPiece().getColor() == WHITE, "zly kolor");
                        white++;
                    } else if (r <= 4) {
                        check(board.getField(r, c).isEmpty(), "srodek powinien byc pusty");
                    } else {
                        check(!board.getField(r, c).isEmpty(), "czarne pole puste");
                        check(board.getField(r, c).getPiece().getColor() == BLACK, "zly kolor");
                        black++;
                    }
                }
            }
            check(white == 12, "bialych: " + white);
            check(black == 12, "czarnych: " + black);
        });

        // Board.move przenosi pionek i czysci pole zrodlowe.
        run("board: move przenosi pionek", () -> {
            board.move(2, 0, 3, 1);
            check(board.getField(2, 0).isEmpty(), "zrodlo powinno byc puste");
            check(!board.getField(3, 1).isEmpty(), "cel powinien miec pionek");
        });

        // Board.capture usuwa pionek z pola.
        run("board: capture usuwa pionek", () -> {
            board.capture(5, 1);
            check(board.getField(5, 1).isEmpty(), "pole powinno byc puste");
        });

        // RUCH ZWYKLY - poprawny

        // Bialy idzie do przodu o jedno pole.
        run("ruch: bialy do przodu", () -> {
            check(validator.validateMove(2, 0, 3, 1, WHITE), "ruch powinien sie udac");
            check(board.getField(2, 0).isEmpty(), "zrodlo puste");
            check(board.getField(3, 1).getPiece().getColor() == WHITE, "bialy na (3,1)");
        });

        // Czarny idzie do przodu (rzad maleje).
        run("ruch: czarny do przodu", () -> {
            check(validator.validateMove(5, 1, 4, 2, BLACK), "ruch powinien sie udac");
            check(board.getField(4, 2).getPiece().getColor() == BLACK, "czarny na (4,2)");
        });

        // RUCH ZWYKLY - bledy

        // Ruch do tylu -> WRONG_DIRECTION.
        run("ruch: do tylu -> WRONG_DIRECTION", () -> {
            validator.validateMove(2, 0, 3, 1, WHITE);
            expectError(ErrorType.WRONG_DIRECTION, () -> validator.validateMove(3, 1, 2, 0, WHITE));
        });

        // Ruch z pustego pola -> NO_PIECE.
        run("ruch: z pustego pola -> NO_PIECE", () ->
            expectError(ErrorType.NO_PIECE, () -> validator.validateMove(3, 1, 4, 2, WHITE)));

        // Ruch pionkiem przeciwnika -> NOT_YOUR_PIECE.
        run("ruch: cudzy pionek -> NOT_YOUR_PIECE", () ->
            expectError(ErrorType.NOT_YOUR_PIECE, () -> validator.validateMove(2, 0, 3, 1, BLACK)));

        // Ruch na jasne pole -> LIGHT_SQUARE.
        run("ruch: na jasne pole -> LIGHT_SQUARE", () ->
            expectError(ErrorType.LIGHT_SQUARE, () -> validator.validateMove(2, 0, 3, 2, WHITE)));

        // Ruch na zajete pole -> TARGET_OCCUPIED.
        run("ruch: na zajete pole -> TARGET_OCCUPIED", () ->
            expectError(ErrorType.TARGET_OCCUPIED, () -> validator.validateMove(1, 1, 2, 0, WHITE)));

        // Zly dystans (1 w rzedzie, 3 w kolumnie) -> ILLEGAL_MOVE.
        run("ruch: zly dystans -> ILLEGAL_MOVE", () ->
            expectError(ErrorType.ILLEGAL_MOVE, () -> validator.validateMove(2, 0, 3, 3, WHITE)));

        // BICIE

        // Pelne bicie: bialy (3,3) bije czarnego (4,4) i laduje na (5,5).
        run("bicie: usuwa przeciwnika i przesuwa pionek", () -> {
            validator.validateMove(2, 2, 3, 3, WHITE);
            validator.validateMove(5, 5, 4, 4, BLACK);
            check(validator.validateMove(3, 3, 5, 5, WHITE), "bicie powinno sie udac");
            check(board.getField(4, 4).isEmpty(), "zbity pionek powinien zniknac");
            check(board.getField(3, 3).isEmpty(), "pole startowe powinno byc puste");
            check(board.getField(5, 5).getPiece().getColor() == WHITE, "bialy na (5,5)");
        });

        // Skok nad pustym polem -> NOTHING_TO_CAPTURE.
        run("bicie: nad pustym polem -> NOTHING_TO_CAPTURE", () ->
            expectError(ErrorType.NOTHING_TO_CAPTURE, () -> validator.validateMove(2, 2, 4, 4, WHITE)));

        // Skok nad wlasnym pionkiem -> NOTHING_TO_CAPTURE, pionek zostaje.
        run("bicie: nad wlasnym pionkiem -> NOTHING_TO_CAPTURE", () -> {
            expectError(ErrorType.NOTHING_TO_CAPTURE, () -> validator.validateMove(1, 1, 3, 3, WHITE));
            check(!board.getField(2, 2).isEmpty(), "wlasny pionek nie moze zniknac");
        });

        // validateCapture sam usuwa zbitego, ale NIE przesuwa atakujacego.
        run("validateCapture: usuwa zbitego, nie rusza atakujacego", () -> {
            validator.validateMove(2, 2, 3, 3, WHITE);
            validator.validateMove(5, 5, 4, 4, BLACK);
            check(validator.validateCapture(3, 3, 5, 5, WHITE), "powinno zwrocic true");
            check(board.getField(4, 4).isEmpty(), "zbity pionek powinien zniknac");
            check(!board.getField(3, 3).isEmpty(), "atakujacy zostaje na (3,3)");
            check(board.getField(5, 5).isEmpty(), "(5,5) nadal puste");
        });

        // validateCapture dla ruchu o 1 pole -> ILLEGAL_MOVE.
        run("validateCapture: ruch o 1 pole -> ILLEGAL_MOVE", () ->
            expectError(ErrorType.ILLEGAL_MOVE, () -> validator.validateCapture(2, 0, 3, 1, WHITE)));


                // AWANS NA DAME

        // Pelna sekwencja z gry: c3-d4, f6-e5, d4-f6(bicie), d6-c5, g3-h4, c7-d6, h2-g3, d8-c7, f6-d8(bicie na ostatni rzad).
        run("awans: sekwencja z gry konczy sie dama na d8", () -> {
            validator.validateMove(2, 2, 3, 3, WHITE);   // c3-d4
            validator.validateMove(5, 5, 4, 4, BLACK);   // f6-e5
            validator.validateMove(3, 3, 5, 5, WHITE);   // d4-f6 (bicie)
            validator.validateMove(5, 3, 4, 2, BLACK);   // d6-c5
            validator.validateMove(2, 6, 3, 7, WHITE);   // g3-h4
            validator.validateMove(6, 2, 5, 3, BLACK);   // c7-d6
            validator.validateMove(1, 7, 2, 6, WHITE);   // h2-g3
            validator.validateMove(7, 3, 6, 2, BLACK);   // d8-c7
            validator.validateMove(5, 5, 7, 3, WHITE);   // f6-d8 (bicie + awans)
            check(board.getField(6, 4).isEmpty(), "e7 powinno byc zbite");
            check(board.getField(7, 3).getPiece().getType(), "na d8 powinna byc dama");
        });

        // Zwykly ruch na ostatni rzad tez awansuje.
        run("awans: zwykly ruch bialego na rzad 7", () -> {
            board.capture(7, 3);
            board.capture(6, 2);
            board.move(2, 0, 6, 2);                       // bialy pionek "teleportem" na (6,2)
            validator.validateMove(6, 2, 7, 3, WHITE);
            check(board.getField(7, 3).getPiece().getType(), "bialy powinien awansowac");
        });

        // Czarny awansuje na rzedzie 0.
        run("awans: czarny na rzad 0", () -> {
            board.capture(1, 1);
            board.capture(0, 0);
            board.move(5, 1, 1, 1);                       // czarny pionek na (1,1)
            validator.validateMove(1, 1, 0, 0, BLACK);
            check(board.getField(0, 0).getPiece().getType(), "czarny powinien awansowac");
        });

        // Ruch w srodku planszy nie awansuje.
        run("awans: brak awansu w srodku planszy", () -> {
            validator.validateMove(2, 0, 3, 1, WHITE);
            check(!board.getField(3, 1).getPiece().getType(), "to nadal zwykly pionek");
        });

        // DAMA

        // Dama jedzie o kilka pol po pustej przekatnej.
        run("dama: ruch o kilka pol", () -> {
            makeKing(2, 2);
            check(validator.validateMove(2, 2, 4, 4, WHITE), "ruch powinien sie udac");
            check(board.getField(2, 2).isEmpty(), "zrodlo puste");
            check(board.getField(4, 4).getPiece().getType(), "dama nadal jest dama");
        });

        // Dama moze isc do tylu.
        run("dama: ruch do tylu", () -> {
            board.move(2, 2, 4, 4);
            makeKing(4, 4);
            check(validator.validateMove(4, 4, 3, 3, WHITE), "ruch do tylu powinien sie udac");
            check(!board.getField(3, 3).isEmpty(), "dama na (3,3)");
        });

        // Dama nie po przekatnej -> ILLEGAL_MOVE.
        run("dama: nie po przekatnej -> ILLEGAL_MOVE", () -> {
            makeKing(2, 2);
            expectError(ErrorType.ILLEGAL_MOVE, () -> validator.validateMove(2, 2, 4, 2, WHITE));
        });

        // Wlasny pionek na drodze -> YOUR_PIECE.
        run("dama: wlasny pionek na drodze -> YOUR_PIECE", () -> {
            board.capture(0, 0);                          // zwolnij cel
            makeKing(2, 2);                               // na drodze stoi bialy (1,1)
            expectError(ErrorType.YOUR_PIECE, () -> validator.validateMove(2, 2, 0, 0, WHITE));
        });

        // Bicie z dystansu: jeden czarny na drodze, dama laduje 2 pola za nim.
        run("dama: bicie z dystansu", () -> {
            board.capture(6, 6);
            board.capture(7, 7);
            makeKing(2, 2);
            check(validator.validateMove(2, 2, 7, 7, WHITE), "bicie powinno sie udac");
            check(board.getField(5, 5).isEmpty(), "zbity pionek powinien zniknac");
            check(board.getField(2, 2).isEmpty(), "zrodlo puste");
            check(board.getField(7, 7).getPiece().getType(), "dama na (7,7)");
        });

        // Dwa pionki przeciwnika na drodze -> TWO_PIECES, nic sie nie zmienia.
        run("dama: dwa pionki na drodze -> TWO_PIECES", () -> {
            board.capture(7, 7);                          // (5,5) i (6,6) zostaja czarne
            makeKing(2, 2);
            expectError(ErrorType.TWO_PIECES, () -> validator.validateMove(2, 2, 7, 7, WHITE));
            check(!board.getField(5, 5).isEmpty(), "pionek (5,5) nie moze zniknac");
            check(!board.getField(2, 2).isEmpty(), "dama zostaje na miejscu");
        });

        System.out.println();
        System.out.println("Zaliczone: " + passed + ", niezaliczone: " + failed);
    }
}