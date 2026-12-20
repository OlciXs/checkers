package logic;

// Walidator reguł gry (nie mylić ze wzorcem Observer — patrz GameListener).
public class RulesValidator {

    private final Board board;

    public RulesValidator() {
        this.board = new Board(); 
    }

    // WYJŚCIE: plansza dla main
    public Board getBoard() { return board; }

    private void promoteIfNeeded(int row, int col, boolean turn) {
        // białe (false) idą w dół indeksów do wiersza 7, czarne (true) do wiersza 0
        if (row == (turn ? 0 : 7)) board.getField(row, col).getPiece().promote();
    }

    public synchronized boolean validateCapture(int fromRow, int fromCol,
                                        int toRow, int toCol, boolean turn) throws GameException {

        basicChecks(fromRow, fromCol, toRow, toCol, turn);

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;
        if (Math.abs(dRow) != 2 || Math.abs(dCol) != 2) throw new GameException(ErrorType.ILLEGAL_MOVE);  // to nie bicie

        int midRow = fromRow + dRow / 2;
        int midCol = fromCol + dCol / 2;
        Field middle = board.getField(midRow, midCol);

        // pośrodku musi stać pionek PRZECIWNIKA
        if (middle.isEmpty() || middle.getPiece().getColor() == turn) throw new GameException(ErrorType.NOTHING_TO_CAPTURE);

        board.capture(midRow, midCol);   // Board usuwa zbitego, dane: row i col przesyla do Board
        return true;
    }



    public synchronized boolean validateMove(int fromRow, int fromCol,
                                    int toRow, int toCol, boolean turn) throws GameException {

    basicChecks(fromRow, fromCol, toRow, toCol, turn);

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;

    Piece piece = board.getField(fromRow, fromCol).getPiece();
    if (!piece.getType()) { //zwykły pionek
        if (Math.abs(dRow) == 1 && Math.abs(dCol) == 1) {
            // ruch zwykły: tylko do przodu (biały +1, czarny -1)
            int direction = (turn == false) ? 1 : -1;
            if (dRow != direction) throw new GameException(ErrorType.WRONG_DIRECTION);
            board.move(fromRow, fromCol, toRow, toCol);
            promoteIfNeeded(toRow, toCol, turn);

        } else if (Math.abs(dRow) == 2 && Math.abs(dCol) == 2) {
            // bicie: validateCapture() sprawdza i usuwa zbitego
            validateCapture(fromRow, fromCol, toRow, toCol, turn);
            board.move(fromRow, fromCol, toRow, toCol);
            promoteIfNeeded(toRow, toCol, turn);

        } else {
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }
    }
    else { // dama
        if (Math.abs(dRow) != Math.abs(dCol)) throw new GameException(ErrorType.ILLEGAL_MOVE);

        int stepRow = Integer.signum(dRow);
        int stepCol = Integer.signum(dCol);

        int enemies = 0;
        int capRow = -1, capCol = -1;

        int r = fromRow + stepRow;
        int c = fromCol + stepCol;
        while (r != toRow || c != toCol) {
            Field f = board.getField(r, c);
            if (!f.isEmpty()) {
                if (f.getPiece().getColor() == turn) {
                    throw new GameException(ErrorType.YOUR_PIECE); // własny pionek na drodze
                }
                enemies++;
                capRow = r;
                capCol = c;
                if (enemies > 1) throw new GameException(ErrorType.TWO_PIECES); // dwa pionki przeciwnika na drodze
            }
            r += stepRow;
            c += stepCol;
        }

        if (enemies == 1) {
            board.capture(capRow, capCol);   // bicie damą
        }
        board.move(fromRow, fromCol, toRow, toCol);
    }

        return true; // ruch się udał
    }

    // Wspólne sprawdzenia dla move i capture
    private void basicChecks(int fromRow, int fromCol,
                                int toRow, int toCol, boolean turn) throws GameException {
                                    
        Field from = board.getField(fromRow, fromCol);
        Field to   = board.getField(toRow, toCol);

        if (from.isEmpty()) 
            throw new GameException(ErrorType.NO_PIECE);                    // na FROM brak pionka
        if (from.getPiece().getColor() != turn) 
            throw new GameException(ErrorType.NOT_YOUR_PIECE);  // pionek nie z tury
        if ((toRow + toCol) % 2 != 0) 
            throw new GameException(ErrorType.LIGHT_SQUARE);           // TO jasne
        if (!to.isEmpty()) 
            throw new GameException(ErrorType.TARGET_OCCUPIED);                       // TO zajęte
    }
}