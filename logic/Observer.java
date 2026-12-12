package logic;

public class Observer {

    private final Board board;

    public Observer() {
        this.board = new Board(); 
    }

    // WYJŚCIE: plansza dla main
    public Board getBoard() { return board; }



    public synchronized boolean captureObserver(int fromRow, int fromCol, int toRow, int toCol, boolean turn) {

        if (!basicChecks(fromRow, fromCol, toRow, toCol, turn)) return false;

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;
        if (Math.abs(dRow) != 2 || Math.abs(dCol) != 2) return false; // to nie bicie

        int midRow = fromRow + dRow / 2;
        int midCol = fromCol + dCol / 2;
        Field middle = board.getField(midRow, midCol);

        // pośrodku musi stać pionek PRZECIWNIKA
        if (middle.isEmpty() || middle.getPiece().getColor() == turn) return false;

        board.capture(midRow, midCol);   // Board usuwa zbitego, dane: row i col przesyla do Board
        return true;
    }



    public synchronized boolean moveObserver(int fromRow, int fromCol, int toRow, int toCol, boolean turn) {

        if (!basicChecks(fromRow, fromCol, toRow, toCol, turn)) return false;

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;

        if (Math.abs(dRow) == 1 && Math.abs(dCol) == 1) {
            // ruch zwykły: tylko do przodu (biały +1, czarny -1)
            int direction = (turn == false) ? 1 : -1;
            if (dRow != direction) return false;
            board.move(fromRow, fromCol, toRow, toCol);

        } else if (Math.abs(dRow) == 2 && Math.abs(dCol) == 2) {
            // bicie: capture() sprawdza i usuwa zbitego
            if (!captureObserver(fromRow, fromCol, toRow, toCol, turn)) return false;
            board.move(fromRow, fromCol, toRow, toCol);

        } else {
            return false;
        }

        return true; // ruch się udał
    }

    // Wspólne sprawdzenia dla move i capture
    private boolean basicChecks(int fromRow, int fromCol, int toRow, int toCol, boolean turn) {
        Field from = board.getField(fromRow, fromCol);
        Field to   = board.getField(toRow, toCol);

        if (from.isEmpty()) return false;                      // na FROM brak pionka
        if (from.getPiece().getColor() != turn) return false;  // pionek nie z tury
        if ((toRow + toCol) % 2 != 0) return false;            // TO jasne
        if (!to.isEmpty()) return false;                       // TO zajęte
        return true;
    }
}