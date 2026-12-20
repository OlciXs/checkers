package logic;

// Walidator reguł gry (nie mylić ze wzorcem Observer — patrz GameListener).
// Korzysta z Moves jako jedynego źródła zasad i wykonuje ruch na planszy.
public class RulesValidator {

    private final Board board;

    public RulesValidator() {
        this.board = new Board();
    }

    // WYJŚCIE: plansza dla main
    public Board getBoard() { return board; }

    // Sprawdza pojedyncze bicie i usuwa zbitego pionka.
    public synchronized boolean validateCapture(int fromRow, int fromCol, int toRow, int toCol, boolean turn) throws GameException {
        int[] path = new int[] { fromRow, fromCol, toRow, toCol };
        int[] captured = new Moves(board).validatePath(path, turn);
        if (captured.length == 0) {
            throw new GameException(ErrorType.ILLEGAL_MOVE);
        }

        for (int i = 0; i < captured.length; i += 2) {
            board.capture(captured[i], captured[i + 1]);
        }
        return true;
    }

    public synchronized boolean validateMove(int fromRow, int fromCol, int toRow, int toCol, boolean turn) throws GameException {
        return validateMove(new int[] { fromRow, fromCol, toRow, toCol }, turn);
    }

    // dla {fromRow, fromCol, toRow1, toCol1, toRow2, toCol2, ...}
    public synchronized boolean validateMove(int[] path, boolean turn) throws GameException {
        int[] captured = new Moves(board).validatePath(path, turn);

        for (int i = 0; i < captured.length; i += 2) {
            board.capture(captured[i], captured[i + 1]);
        }

        int startRow = path[0];
        int startCol = path[1];
        int endRow = path[path.length - 2];
        int endCol = path[path.length - 1];
        board.move(startRow, startCol, endRow, endCol);

        return true;
    }
}
