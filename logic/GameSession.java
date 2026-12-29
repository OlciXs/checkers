package logic;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

// Facede, subject we wzorcu Observer
public class GameSession {
    private static final int QUIET_KING_MOVE_LIMIT = 15;
    private static final int POSITION_REPETITION_LIMIT = 3;

    private final RulesValidator validator = new RulesValidator();
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private boolean turn = false;            // false = białe, true = czarne
    private GameStatus status = GameStatus.ONGOING;
    private int quietKingMoves;

    public synchronized Board getBoard() { return validator.getBoard(); }
    public synchronized boolean getTurn() { return turn; }
    public synchronized String turnName() { return turn ? "Czarne" : "Białe"; }
    public synchronized GameStatus getStatus() { return status; }
    public synchronized boolean isGameOver() { return status != GameStatus.ONGOING; }

    public void endGame(boolean draw) {
        Board board;
        boolean currentTurn;
        synchronized (this) {
            if (status != GameStatus.ONGOING) return;
            status = draw ? GameStatus.DRAW : GameStatus.FINISHED;
            board = validator.getBoard();
            currentTurn = turn;
        }
        notifyListeners(board, currentTurn);
    }

    public void addListener(GameListener listener) { listeners.add(listener); }
    public void removeListener(GameListener listener) { listeners.remove(listener); }

    public void applyMove(int fromRow, int fromColumn, int toRow, int toColumn) throws GameException
    {
        applyMove(new int[] { fromRow, fromColumn, toRow, toColumn });
    }

    public void applyMove(int[] path) throws GameException
    {
        Board board;
        boolean currentTurn;

        synchronized (this) {
            if (status != GameStatus.ONGOING) {
                throw new GameException(ErrorType.GAME_OVER);
            }
            int[] captured = new Moves(validator.getBoard()).validatePath(path, turn); //tablica wspolrzednych zbitych pionkow
            boolean kingMove = validator.getBoard()
                    .getField(path[0], path[1]).getPiece().getType(); //figura na polu startowym jest krolowa true
            validator.validateMove(path, turn);
            boolean quietKingMove = kingMove && captured.length == 0;
            if (quietKingMove) {
                quietKingMoves++;
            } else {
                quietKingMoves = 0;
                positionCounts.clear();
            }
            turn = !turn;                    // zmiana tury
            board = validator.getBoard();
            currentTurn = turn;
            int repetitions = quietKingMove ? recordPosition(board, turn) : 0;
            if (!hasPieces(board, turn) || new Moves(board).legalMoves(turn).isEmpty()) {
                status = GameStatus.FINISHED;
            } else if (quietKingMoves >= QUIET_KING_MOVE_LIMIT
                    || repetitions >= POSITION_REPETITION_LIMIT) {
                status = GameStatus.DRAW;
            }
        }

        notifyListeners(board, currentTurn); // powiadom dopiero po udanym ruchu
    }

    private boolean hasPieces(Board board, boolean player) {
        for (int row = 0; row < 8; row++) {
            for (int col = row % 2; col < 8; col += 2) { //tylko czarne pola
                Field field = board.getField(row, col);
                if (!field.isEmpty() && field.getPiece().getColor() == player) {
                    return true;
                }
            }
        }
        return false;
    }

    private int recordPosition(Board board, boolean nextTurn) {
        String position = board.encode() + (nextTurn ? "|czarne" : "|biale");
        return positionCounts.merge(position, 1, Integer::sum);
    }

    private void notifyListeners(Board board, boolean turn) {
        for (GameListener listener : listeners) {
            listener.onStateChanged(board, turn);
        }
    }
}
